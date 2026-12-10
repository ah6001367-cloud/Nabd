package com.example.data

data class UhiChecklistItem(
    val id: String,
    val code: String,
    val title: String,
    val detail: String,
    val standardRef: String
)

data class UhiPolicyRule(
    val id: String,
    val badge: String,
    val title: String,
    val summary: String,
    val bullets: List<String>
)

object UhiGaharStandards {

    val dispensingChecklist: List<UhiChecklistItem> = listOf(
        UhiChecklistItem(
            id = "chk_patient_id",
            code = "NSR 01",
            title = "التحقق الثنائي من هوية المنتفع",
            detail = "مطابقة الاسم الرباعي مع الرقم القومي أو كود ملف التأمين الصحي الشامل قبل الصرف.",
            standardRef = "GAHAR • سلامة المرضى"
        ),
        UhiChecklistItem(
            id = "chk_prescription_valid",
            code = "UHI-RX",
            title = "مراجعة صلاحية الروشتة والإحالة الإلكترونية",
            detail = "التأكد من تاريخ الوصفة، توقيع/كود الطبيب، وموافقة الإحالة أو لجنة الدواء إن لزم.",
            standardRef = "شروط صرف UHI"
        ),
        UhiChecklistItem(
            id = "chk_generic_inn",
            code = "UHI-INN",
            title = "الصرف بالاسم العلمي (المادة الفعالة INN)",
            detail = "التأكد من مطابقة المادة الفعالة والتركيز والشكل الصيدلي لقائمة الأدوية الأساسية UHI.",
            standardRef = "لائحة UHI المعتمدة"
        ),
        UhiChecklistItem(
            id = "chk_allergy_interactions",
            code = "MM-REV",
            title = "فحص الحساسية والتداخلات والتكرار العلاجي",
            detail = "سؤال المنتفع عن حساسية البنسلين أو أي أدوية ومراجعة التداخلات وتكرار المادة الفعالة.",
            standardRef = "GAHAR • MM"
        ),
        UhiChecklistItem(
            id = "chk_high_alert_lasa",
            code = "NSR 03",
            title = "فحص الأدوية عالية الخطورة والمتشابهة (High-Alert / LASA)",
            detail = "تطبيق التأكد المزدوج (Independent Double-Check) للأنسولين والوارفارين والديجوكسين والميثوتريكسات.",
            standardRef = "GAHAR • سلامة الدواء"
        ),
        UhiChecklistItem(
            id = "chk_chronic_cycle",
            code = "UHI-CHR",
            title = "التحقق من دورة صرف الأمراض المزمنة",
            detail = "مراجعة كفاية الجرعة الشهرية (حتى 30 يوماً) وتاريخ آخر صرف وتحديد موعد المتابعة القادم.",
            standardRef = "بروتوكول المزمن UHI"
        ),
        UhiChecklistItem(
            id = "chk_antimicrobial",
            code = "ASP",
            title = "ضوابط ترشيد المضادات الحيوية",
            detail = "التأكد من وجود تشخيص واضح، مدة كورس مناسبة، وشرح أهمية إكمال المضاد كاملاً للمريض.",
            standardRef = "GAHAR • ترشيد المضادات"
        ),
        UhiChecklistItem(
            id = "chk_counseling_whatsapp",
            code = "PCC",
            title = "تثقيف المريض وتوثيق الإرشاد (5 نقاط + واتساب)",
            detail = "شرح الجرعة والتوقيت وعلاقتها بالطعام وأهم عرض جانبي وطريقة الحفظ، وإرسال بطاقة «نبض» على واتساب.",
            standardRef = "GAHAR • حقوق المنتفع"
        )
    )

    val policyRules: List<UhiPolicyRule> = listOf(
        UhiPolicyRule(
            id = "rule_inn",
            badge = "شرط صرف UHI",
            title = "قاعدة الصرف بالاسم العلمي (Generic INN)",
            summary = "تعتمد منظومة التأمين الصحي الشامل بالهيئة العامة للرعاية الصحية بالإسماعيلية الصرف بالمادة الفعالة وفق القائمة الأساسية.",
            bullets = listOf(
                "شرح للمنتفع بلطف أن البديل يحمل نفس المادة الفعالة والتركيز ومجاز من هيئة الدواء المصرية.",
                "تجنب تبديل الأدوية ذات النافذة العلاجية الضيقة (مثل الليفوثيروكسين، الوارفارين، مضادات الصرع) دون متابعة الطبيب.",
                "كتابة الاسم العلمي واضحاً على بطاقة إرشاد المريض لمنع التكرار الدوائي."
            )
        ),
        UhiPolicyRule(
            id = "rule_chronic",
            badge = "الأمراض المزمنة UHI",
            title = "ضوابط صرف ومتابعة الأمراض المزمنة (30 يوماً)",
            summary = "تُصرف أدوية الضغط والسكري والقلب والغدة بانتظام شهري لضمان الاستمرارية العلاجية ومنع انقطاع الجرعات.",
            bullets = listOf(
                "التأكد من عدم التداخل الزمني مع صرف سابق (Refill Window) وتحديث جدول المتابعة الدورية.",
                "تذكير المنتفع عبر رسالة واتساب مهذبة قبل نفاد الجرعة بـ 3 أيام لتجديد الوصفة بسلاسة.",
                "تقييم الالتزام العلاجي (Adherence) والسؤال عن أي أعراض جانبية عند كل زيارة."
            )
        ),
        UhiPolicyRule(
            id = "rule_high_alert",
            badge = "معيار GAHAR • NSR",
            title = "سلامة الأدوية عالية الخطورة والمتشابهة (High-Alert & LASA)",
            summary = "أحد المتطلبات الجوهرية لاعتماد منشآت الهيئة العامة للرعاية الصحية بالإسماعيلية.",
            bullets = listOf(
                "الأنسولينات، مضادات التجلط (وارفارين)، الديجوكسين، والميثوتريكسات الفموي تتطلب مراجعة مزدوجة قبل التسليم.",
                "الانتباه لتمييز التركيزات المتشابهة (LASA) مثل كونكور 2.5 و 5 و 10 مجم، وإلتروكسين 50 و 100 مكجم.",
                "التأكد من فهم المريض لطريقة حقن الأنسولين أو الجرعة الأسبوعية للميثوتريكسات عبر أسلوب «أعد الشرح Teach-Back»."
            )
        ),
        UhiPolicyRule(
            id = "rule_pv_asp",
            badge = "الجودة واليقظة الدوائية",
            title = "ترشيد المضادات الحيوية واليقظة الدوائية (ASP & PV)",
            summary = "دور الصيدلي الإكلينيكي في حماية المجتمع وتقليل مقاومة المضادات والأخطاء الدوائية.",
            bullets = listOf(
                "عدم صرف مضاد حيوي بدون وصفة طبية معتمدة، وتثقيف المنتفع بعدم جدوى المضاد لنزلات البرد الفيروسية.",
                "توثيق أي تداخل دوائي أو تدخل صيدلاني تم مع الطبيب لرفع مؤشر الجودة الإكلينيكية للفرع.",
                "التبليغ عن أي عرض جانبي غير متوقع (ADR) وفق مسار اليقظة الدوائية بالهيئة."
            )
        )
    )
}
