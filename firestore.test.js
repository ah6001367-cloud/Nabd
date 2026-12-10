const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const PHARMA_A = "pharmacist_alice_01";
const PHARMA_B = "pharmacist_bob_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(ms = 2000) {
  return new Date(Date.now() - ms);
}

function validCareCase(uid, overrides = {}) {
  const now = pastDate();
  return {
    userId: uid,
    patientLabel: "أ. محمود — ملف #104",
    patientPhone: "01012345678",
    conditionTag: "HYPERTENSION",
    medicationsSummary: "كونكور 5 مجم صباحاً + أملور 5 مجم مساءً",
    adherenceStatus: "REMINDER_DUE",
    daysUntilFollowUp: 2,
    pharmacistNote: "التأكيد على قياس الضغط مرتين أسبوعياً",
    followUpCount: 3,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validCounselingCard(uid, overrides = {}) {
  return {
    userId: uid,
    title: "خطة جرعات المضاد الحيوي وفيتامين د",
    medicationsInput: "أوجمنتين 1 جم + فيتامين د 5000",
    patientContext: "مريض بالغ بدون حساسية",
    goldenTip: "أكمل كورس المضاد الحيوي كاملاً حتى بعد تحسن الأعراض.",
    redFlagWarning: "راجع الطبيب فوراً عند ظهور طفح جلدي أو ضيق تنفس.",
    scheduleItems: [
      {
        timeSlot: "الصباح (مع الإفطار)",
        medicineName: "أوجمنتين 1 جم",
        instruction: "قرص واحد مع بداية وجبة الإفطار لتقليل اضطراب المعدة.",
      },
    ],
    warnings: ["يُفضّل تناول فيتامين د مع وجبة تحتوي على دهون صحية."],
    createdAt: pastDate(),
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated requests are denied across all clinical collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(PHARMA_A).collection("careCases").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(PHARMA_A)
      .collection("careCases")
      .doc("case_1")
      .set(validCareCase(PHARMA_A))
  );
  await assertFails(
    unauthDb.collection("users").doc(PHARMA_A).collection("counselingCards").get()
  );
});

test("Chronic care cases: owner CRUD, partial check-in update, and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(PHARMA_A).firestore();

  // Empty subcollection list must succeed for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(PHARMA_A).collection("careCases").get()
  );

  const created = pastDate(10000);
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(PHARMA_A)
      .collection("careCases")
      .doc("case_104")
      .set(validCareCase(PHARMA_A, { createdAt: created, updatedAt: created }))
  );

  // Action 1: Follow-up check-in partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(PHARMA_A).collection("careCases").doc("case_104").update({
      adherenceStatus: "ON_TRACK",
      daysUntilFollowUp: 28,
      followUpCount: 4,
      pharmacistNote: "تم التواصل والتأكد من الالتزام التام",
      updatedAt: pastDate(1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(PHARMA_A).collection("careCases").doc("case_104").update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(PHARMA_A).collection("careCases").doc("case_104").update({
      isVerified: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(PHARMA_A).collection("careCases").doc("case_104").update({
      adherenceStatus: "ON_TRACK",
      daysUntilFollowUp: 28,
      followUpCount: 5,
      pharmacistNote: "future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid conditionTag enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(PHARMA_A)
      .collection("careCases")
      .doc("case_bad")
      .set(validCareCase(PHARMA_A, { conditionTag: "INVALID_TAG" }))
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(PHARMA_A).collection("careCases").doc("case_104").delete()
  );
});

test("Counseling cards: owner create/list/delete and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(PHARMA_A).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(PHARMA_A).collection("counselingCards").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(PHARMA_A)
      .collection("counselingCards")
      .doc("card_1")
      .set(validCounselingCard(PHARMA_A))
  );

  // Updates are forbidden on immutable counseling cards
  await assertFails(
    aliceDb
      .collection("users")
      .doc(PHARMA_A)
      .collection("counselingCards")
      .doc("card_1")
      .update({ title: "Modified" })
  );

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(PHARMA_A)
      .collection("counselingCards")
      .doc("card_2")
      .set(validCounselingCard(PHARMA_A, { id: "card_2" }))
  );
});

test("Cross-user isolation blocks other pharmacists from reading or modifying records", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb
      .collection("users")
      .doc(PHARMA_B)
      .collection("careCases")
      .doc("bob_case")
      .set(validCareCase(PHARMA_B));
    await adminDb
      .collection("users")
      .doc(PHARMA_B)
      .collection("counselingCards")
      .doc("bob_card")
      .set(validCounselingCard(PHARMA_B));
  });

  const aliceDb = testEnv.authenticatedContext(PHARMA_A).firestore();
  await assertFails(aliceDb.collection("users").doc(PHARMA_B).collection("careCases").get());
  await assertFails(
    aliceDb.collection("users").doc(PHARMA_B).collection("careCases").doc("bob_case").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(PHARMA_B).collection("counselingCards").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(PHARMA_B).collection("careCases").doc("bob_case").delete()
  );
});
