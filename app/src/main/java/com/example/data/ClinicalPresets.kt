package com.example.data

import com.example.data.model.AdherenceStatus
import com.example.data.model.ChronicCareCase
import com.example.data.model.ConditionTag
import com.example.data.model.HuddleBriefing
import com.google.firebase.Timestamp

object ClinicalPresets {

    val counselingQuickTemplates: List<Pair<String, String>> = listOf(
        "أوجمنتين 1 جم + بانادول إكسترا + فيتامين د 5000" to "بالغ بدون حساسية بنسلين",
        "ليفوثيروكسين 50 + كالسيوم + حديد + أوميبرازول" to "مريضة غدة درقية وفقر دم",
        "جلوكوفاج 1000 + كونكور 5 + أسبرين 81" to "مريض سكري وضغط — كبار سن",
        "بخاخ فينتولين + بخاخ سيمبيكورت + مضاد هيستامين" to "مريض ربو وحساسية موسمية"
    )

    val safetyQuickTemplates: List<String> = listOf(
        "مريض يتناول وارفارين للسيولة ويطلب مسكن إيبوبروفين للصداع",
        "مريض ضغط مرتفع يطلب دواء برد يحتوي على سودوإيفيدرين",
        "تناول ليفوثيروكسين مع مكملات الحديد والكالسيوم في نفس التوقيت",
        "مريض سكري على جلوكوفاج يريد إضافة مضاد حيوي سيبروفلوكساسين"
    )

    val huddleTopicChips: List<String> = listOf(
        "شرح الصرف بالاسم العلمي (INN) لمنتفع UHI",
        "فحص High-Alert للأنسولين والوارفارين (GAHAR)",
        "ترشيد المضادات الحيوية ومريض يطلبها بدون روشتة",
        "توقيت الغدة الدرقية والحديد والكالسيوم"
    )

    val initialGuestCareCases: List<ChronicCareCase> = listOf(
        ChronicCareCase(
            id = "demo_case_1",
            userId = "guest",
            patientLabel = "أ. محمود — ملف UHI #104",
            patientPhone = "01000000104",
            conditionTag = ConditionTag.HYPERTENSION.name,
            medicationsSummary = "بيسوبرولول 5 مجم صباحاً + أملوديبين 5 مجم مساءً",
            adherenceStatus = AdherenceStatus.REMINDER_DUE.name,
            daysUntilFollowUp = 2L,
            pharmacistNote = "قياس الضغط مرتين أسبوعياً وتجديد دورة صرف 30 يوماً قبل النفاد.",
            followUpCount = 4L,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ChronicCareCase(
            id = "demo_case_2",
            userId = "guest",
            patientLabel = "م. سارة — ملف UHI #219",
            patientPhone = "01100000219",
            conditionTag = ConditionTag.THYROID.name,
            medicationsSummary = "ليفوثيروكسين 50 مكجم على الريق + كوليكالسيفيرول أسبوعياً",
            adherenceStatus = AdherenceStatus.ON_TRACK.name,
            daysUntilFollowUp = 16L,
            pharmacistNote = "الفصل 4 ساعات عن الحديد والكالسيوم ومتابعة تحليل TSH.",
            followUpCount = 6L,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ChronicCareCase(
            id = "demo_case_3",
            userId = "guest",
            patientLabel = "حاج عبد الله — ملف UHI #088",
            patientPhone = "01200000088",
            conditionTag = ConditionTag.DIABETES.name,
            medicationsSummary = "ميتفورمين XR 1000 مع العشاء + داباجليفلوزين 10 صباحاً",
            adherenceStatus = AdherenceStatus.OVERDUE.name,
            daysUntilFollowUp = -2L,
            pharmacistNote = "التأكد من شرب الماء وتجديد وصفة السكري بالوحدة مع تحليل التراكمي.",
            followUpCount = 5L,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )

    val curatedHuddles: List<HuddleBriefing> = listOf(
        HuddleBriefing(
            id = "huddle_1",
            tag = "شرط صرف UHI",
            title = "إقناع المنتفع بالبديل العلمي (INN) بلباقة!",
            counterScenario = "منتفع بالتأمين الصحي الشامل بالإسماعيلية يعترض لأن شكل علبة دواء الضغط مختلف عن الاسم التجاري الذي اعتاد عليه.",
            commonMistake = "الرد الجاف «هو ده الموجود في التأمين» مما يضعف ثقة المنتفع ويدفعه لعدم الالتزام بالعلاج.",
            goldStandardScript = "«حقك تطمئن يا فندم! العلبة دي فيها نفس المادة الفعالة (بيسوبرولول 5 مجم) وبنفس التركيز بالضبط ومعتمدة من هيئة الدواء المصرية ضمن منظومة التأمين الصحي الشامل، وهبعتلك دلوقتي جدول الجرعة على الواتساب عشان متتلخبطش».",
            keyClinicalPearl = "تطبيق قاعدة الصرف بالاسم العلمي (INN) مع أسلوب الطمأنة وإرسال بطاقة «نبض» على واتساب يرفع رضا المنتفعين ويمنع التكرار الدوائي."
        ),
        HuddleBriefing(
            id = "huddle_2",
            tag = "GAHAR • NSR 03",
            title = "التأكد المزدوج (Double-Check) للوارفارين والميثوتريكسات",
            counterScenario = "مريض مزمن يصرف وارفارين 3 مجم (أو ميثوتريكسات أسبوعي) ويطلب مسكناً إضافياً لآلام الركبة.",
            commonMistake = "تسليم الدواء دون تطبيق التحقق المزدوج للأدوية عالية الخطورة أو دون تحذيره من المسكنات (NSAIDs).",
            goldStandardScript = "«دوا السيولة ده من الأدوية الدقيقة جداً؛ مهم نراجع مع بعض الجرعة اليومية وميعاد تحليل INR، وممنوع تماماً ناخد معاه بروفين أو كتافلام عشان ميحصلش نزيف — لو في ألم نستخدم باراسيتامول ونراجع الطبيب».",
            keyClinicalPearl = "معيار GAHAR للأدوية عالية الخطورة (High-Alert) يتطلب مراجعة مستقلة وتوثيق فهم المريض بأسلوب Teach-Back."
        ),
        HuddleBriefing(
            id = "huddle_3",
            tag = "ترشيد المضادات",
            title = "مريض ضغط يطلب دواء برد أو مضاد حيوي بدون روشتة",
            counterScenario = "مريض يعاني من رشح واحتقان منذ يومين ويطلب شريط برد يحتوي على سودوإيفيدرين مع مضاد حيوي سريع.",
            commonMistake = "صرف دواء برد يرفع الضغط أو مضاد حيوي لعدوى فيروسية بالمخالفة لسياسة Antimicrobial Stewardship.",
            goldStandardScript = "«ألف سلامة عليك! الأعراض دي فيروسية ومش بتحتاج مضاد حيوي عشان منضعفش مناعتك، ولأن عندك ضغط هنبعد عن أدوية الاحتقان اللي بترفع الضغط وهنستخدم بخاخ محلول ملحي وباراسيتامول آمن تماماً».",
            keyClinicalPearl = "حماية المريض من ارتفاع الضغط ومن مقاومة المضادات الحيوية يضع فرعك في صدارة مؤشرات الجودة الإكلينيكية."
        )
    )
}
