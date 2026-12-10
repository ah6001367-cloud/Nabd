package com.example.data

data class DrugIndexEntry(
    val id: String,
    val genericEn: String,
    val genericAr: String,
    val egyptianBrandsAr: List<String>,
    val egyptianBrandsEn: List<String>,
    val therapeuticClass: String,
    val bnfKeyNote: String,
    val isHighAlert: Boolean = false,
    val isLasa: Boolean = false,
    val aliases: List<String> = emptyList()
) {
    fun displayTitle(): String {
        val mainBrand = egyptianBrandsAr.firstOrNull()
        return if (mainBrand != null) "$genericAr ($mainBrand)" else genericAr
    }

    fun counselingInsertText(): String {
        val mainBrand = egyptianBrandsAr.firstOrNull()
        return if (mainBrand != null) "$genericAr ($mainBrand)" else genericAr
    }
}

/**
 * Comprehensive Egyptian Generic-Brand Index (INN <-> Egyptian Market Brands)
 * aligned with Egypt UHI Essential Medicines List & BNF clinical notes.
 */
object EgyptianDrugIndex {

    val drugs: List<DrugIndexEntry> = listOf(
        // --- CARDIOLOGY & ANTICOAGULANTS ---
        DrugIndexEntry(
            id = "warfarin",
            genericEn = "Warfarin",
            genericAr = "وارفارين",
            egyptianBrandsAr = listOf("ماريفان", "وارفارين"),
            egyptianBrandsEn = listOf("Marevan", "Marivan"),
            therapeuticClass = "مضاد تجلط فموي",
            bnfKeyNote = "BNF: دواء عالي الخطورة — يتطلب متابعة INR دورياً وتجنب NSAIDs وتثبيت الخضراوات الورقية.",
            isHighAlert = true,
            aliases = listOf("مريفان", "مارفان", "ورفارين", "ورفرين", "سيوله", "marfan", "warfrin")
        ),
        DrugIndexEntry(
            id = "clopidogrel",
            genericEn = "Clopidogrel",
            genericAr = "كلوبيدوجريل",
            egyptianBrandsAr = listOf("بلافيكس", "مايوجريل", "بلافيجريل", "ثرمبوكس"),
            egyptianBrandsEn = listOf("Plavix", "Myogrel", "Plavigrel", "Thrombox"),
            therapeuticClass = "مضاد صفائح دموية",
            bnfKeyNote = "BNF: تجنّب أوميبرازول وإيزوميبرازول معه (تثبيط CYP2C19) — البديل الآمن بانتوبرازول.",
            aliases = listOf("بلافكس", "كلوبيدجرل", "كلوبيدو", "blavix", "plaviks", "clopidogril")
        ),
        DrugIndexEntry(
            id = "rivaroxaban",
            genericEn = "Rivaroxaban",
            genericAr = "ريفاروكسابان",
            egyptianBrandsAr = listOf("زارلتو", "ريفاروسباير", "رينوكسابان"),
            egyptianBrandsEn = listOf("Xarelto", "Rivarospire", "Rinoxaban"),
            therapeuticClass = "مضاد تجلط مباشر (DOAC)",
            bnfKeyNote = "BNF: جرعات 15 و 20 مجم يجب تناولها مع الطعام لضمان الامتصاص الكامل.",
            isHighAlert = true,
            aliases = listOf("زالتو", "زاريلتو", "ريفاروكسبان", "zarelto", "xarilto")
        ),
        DrugIndexEntry(
            id = "apixaban",
            genericEn = "Apixaban",
            genericAr = "أبيكسابان",
            egyptianBrandsAr = listOf("إليكويس", "أبيكساتراكس", "أرتيكسبان"),
            egyptianBrandsEn = listOf("Eliquis", "Apixatrax"),
            therapeuticClass = "مضاد تجلط مباشر (DOAC)",
            bnfKeyNote = "BNF: دواء عالي الخطورة — يراجع مع وظائف الكلى ويُتجنب مع مضادات الفطريات القوية وNSAIDs.",
            isHighAlert = true,
            aliases = listOf("الكويس", "اليكوس", "ابكسبان", "elikuis", "eliqus")
        ),
        DrugIndexEntry(
            id = "aspirin_low",
            genericEn = "Aspirin (Low-dose 75-81mg)",
            genericAr = "أسبرين حماية القلب",
            egyptianBrandsAr = listOf("جوسبرين", "أسبوسيد أطفال", "أجريكس", "إيزاكارد"),
            egyptianBrandsEn = listOf("Jusprin", "Aspocid", "Aggrex", "Ezacard"),
            therapeuticClass = "مضاد صفائح دموية",
            bnfKeyNote = "BNF: يُؤخذ بعد الطعام؛ وتجنب إيبوبروفين قبله أو معه لتفادي إبطال حماية الصفائح.",
            aliases = listOf("اسبرين", "اسبرن", "جوسبرن", "اسبوسد", "asprin", "jusprn")
        ),
        DrugIndexEntry(
            id = "bisoprolol",
            genericEn = "Bisoprolol",
            genericAr = "بيسوبرولول",
            egyptianBrandsAr = listOf("كونكور", "بيسوكارد", "كونكور بلس"),
            egyptianBrandsEn = listOf("Concor", "Bisocard", "Concor Plus"),
            therapeuticClass = "حاصر بيتا انتقائي للضغط والقلب",
            bnfKeyNote = "BNF: يُؤخذ صباحاً ولا يُوقف فجأة؛ راجع التركيز بدقة (LASA: 2.5 / 5 / 10 مجم).",
            isLasa = true,
            aliases = listOf("كنكور", "كونكورد", "كونكر", "بيسوبرلول", "conkor", "konkor", "bisoprol")
        ),
        DrugIndexEntry(
            id = "propranolol",
            genericEn = "Propranolol",
            genericAr = "بروبرانولول",
            egyptianBrandsAr = listOf("إنديرال"),
            egyptianBrandsEn = listOf("Inderal"),
            therapeuticClass = "حاصر بيتا غير انتقائي",
            bnfKeyNote = "BNF: ممنوع لمرضى الربو الشعبي (يسبب تشنجاً شعبياً) ويُخفي أعراض هبوط السكر.",
            aliases = listOf("اندرال", "انديرال", "بروبرنولول", "indral", "propranol")
        ),
        DrugIndexEntry(
            id = "amlodipine",
            genericEn = "Amlodipine",
            genericAr = "أملوديبين",
            egyptianBrandsAr = listOf("أملور", "نورفاسك", "ألكابريس", "ريجوكور"),
            egyptianBrandsEn = listOf("Amlor", "Norvasc", "Alkapress"),
            therapeuticClass = "حاصر قنوات كالسيوم للضغط",
            bnfKeyNote = "BNF: قد يسبب تورماً خفيفاً بالكاحل؛ لا تتجاوز جرعة سيمفاستاتين 20 مجم معه.",
            aliases = listOf("املور", "نورفسك", "املودبين", "املوديبن", "norvask", "amlodipin")
        ),
        DrugIndexEntry(
            id = "captopril",
            genericEn = "Captopril",
            genericAr = "كابتوبريل",
            egyptianBrandsAr = listOf("كابوتين", "كابوزايد"),
            egyptianBrandsEn = listOf("Capoten", "Capozide"),
            therapeuticClass = "مثبط ACE للضغط والقلب",
            bnfKeyNote = "BNF: قد يسبب سعالاً جافاً وارتفاع بوتاسيوم؛ تجنب NSAIDs ومكملات البوتاسيوم معه.",
            aliases = listOf("كابوتن", "كبتوبريل", "كبتن", "capotin", "kaboten")
        ),
        DrugIndexEntry(
            id = "ramipril",
            genericEn = "Ramipril",
            genericAr = "راميبريل",
            egyptianBrandsAr = listOf("تريتاس", "راميتاك"),
            egyptianBrandsEn = listOf("Tritace", "Ramitac"),
            therapeuticClass = "مثبط ACE للضغط والقلب",
            bnfKeyNote = "BNF: ممنوع في الحمل؛ تجنب الضربة الثلاثية مع مدرات البول والمسكنات NSAIDs.",
            aliases = listOf("تريتس", "رامبريل", "tritas", "tritac")
        ),
        DrugIndexEntry(
            id = "valsartan",
            genericEn = "Valsartan",
            genericAr = "فالسارتان",
            egyptianBrandsAr = listOf("تارج", "كو-تارج", "إكسفورج"),
            egyptianBrandsEn = listOf("Tareg", "Co-Tareg", "Exforge"),
            therapeuticClass = "حاصر مستقبلات الأنجيوتنسين (ARB)",
            bnfKeyNote = "BNF: ممنوع في الحمل؛ راقب البوتاسيوم ووظائف الكلى وتجنب NSAIDs.",
            aliases = listOf("تارك", "اكسفورج", "فالسرتان", "tarig", "exforj", "valsartn")
        ),
        DrugIndexEntry(
            id = "losartan",
            genericEn = "Losartan",
            genericAr = "لوسارتان",
            egyptianBrandsAr = listOf("كوزار", "لوسار", "هيزر"),
            egyptianBrandsEn = listOf("Cozaar", "Losar", "Hyzaar"),
            therapeuticClass = "حاصر مستقبلات الأنجيوتنسين (ARB)",
            bnfKeyNote = "BNF: يخفض حمض اليوريك قليلاً؛ ممنوع في الحمل وتُتجنب معه المسكنات NSAIDs.",
            aliases = listOf("لوزارتان", "كوزر", "cozar", "losartn")
        ),
        DrugIndexEntry(
            id = "furosemide",
            genericEn = "Furosemide",
            genericAr = "فيوروسيميد",
            egyptianBrandsAr = listOf("لازيكس", "لازيلاكتون"),
            egyptianBrandsEn = listOf("Lasix", "Lasilactone"),
            therapeuticClass = "مدر بول قوي (Loop Diuretic)",
            bnfKeyNote = "BNF: يُؤخذ صباحاً لتجنب الأرق الليلي؛ يخفض البوتاسيوم مما يرفع سمية الديجوكسين.",
            aliases = listOf("لازكس", "فيورسميد", "لازيلكتون", "lasiks", "furosmide")
        ),
        DrugIndexEntry(
            id = "spironolactone",
            genericEn = "Spironolactone",
            genericAr = "سبيرونولاكتون",
            egyptianBrandsAr = listOf("ألداكتون", "سبكتون"),
            egyptianBrandsEn = listOf("Aldactone", "Spectone"),
            therapeuticClass = "مدر بول حافظ للبوتاسيوم",
            bnfKeyNote = "BNF: يرفع البوتاسيوم بقوة مع ACEi/ARB — راقب البوتاسيوم وتجنب بدائل الملح البوتاسية.",
            aliases = listOf("الدكتون", "سبيرنولاكتون", "aldacton", "spironolacton")
        ),
        DrugIndexEntry(
            id = "digoxin",
            genericEn = "Digoxin",
            genericAr = "ديجوكسين",
            egyptianBrandsAr = listOf("لانوكسين", "كارديكسين"),
            egyptianBrandsEn = listOf("Lanoxin", "Cardixin"),
            therapeuticClass = "مقوي عضلة القلب ومنظم النبض",
            bnfKeyNote = "BNF: دواء عالي الخطورة ذو نافذة علاجية ضيقة؛ نقص البوتاسيوم وكلاريثروميسين وأميودارون يرفعون سميته.",
            isHighAlert = true,
            aliases = listOf("لانوكسن", "ديجوكسن", "lanoksin", "digoksin")
        ),
        DrugIndexEntry(
            id = "amiodarone",
            genericEn = "Amiodarone",
            genericAr = "أميودارون",
            egyptianBrandsAr = listOf("كوردارون", "سيدارون"),
            egyptianBrandsEn = listOf("Cordarone", "Sedarone"),
            therapeuticClass = "منظم ضربات القلب",
            bnfKeyNote = "BNF: يطيل QT ويتداخل بشدة مع الوارفارين والديجوكسين والستاتينات والماكرولايدز.",
            isHighAlert = true,
            aliases = listOf("كردارون", "اميدارون", "cordaron")
        ),
        DrugIndexEntry(
            id = "isosorbide",
            genericEn = "Isosorbide Dinitrate / Mononitrate",
            genericAr = "إيزوسوربيد (النيترات)",
            egyptianBrandsAr = listOf("دينيترا", "إيزوماك", "مونوماك", "نيتروماك"),
            egyptianBrandsEn = listOf("Dinitra", "Isomack", "Monomack", "Nitromak"),
            therapeuticClass = "موسع شرايين تاجية",
            bnfKeyNote = "BNF: ممنوع تماماً مع سيلدينافيل/تادالافيل (خطر هبوط ضغط قاتل)؛ حافظ على فترة راحة ليلية لمنع التحمل.",
            isHighAlert = true,
            aliases = listOf("دنيترا", "نتروماك", "نترات", "نيترات", "dinitra", "nitromac")
        ),
        DrugIndexEntry(
            id = "atorvastatin",
            genericEn = "Atorvastatin",
            genericAr = "أتورفاستاتين",
            egyptianBrandsAr = listOf("ليبيتور", "أتور", "أتورا", "ليبيجيت"),
            egyptianBrandsEn = listOf("Lipitor", "Ator", "Atora", "Lipiget"),
            therapeuticClass = "خافض كوليسترول (Statin)",
            bnfKeyNote = "BNF: يُؤخذ في أي وقت ثابت؛ نبّه المريض للإبلاغ عن ألم عضلات غير مبرر وتجنب كلاريثروميسين.",
            aliases = listOf("لبيتور", "ليبتور", "اتورفستاتين", "libitor", "lipitr", "atorvastatn")
        ),
        DrugIndexEntry(
            id = "rosuvastatin",
            genericEn = "Rosuvastatin",
            genericAr = "روزوفاستاتين",
            egyptianBrandsAr = listOf("كريستور", "كوليروز", "سوفاستار", "أستاروز"),
            egyptianBrandsEn = listOf("Crestor", "Cholerose", "Estorose"),
            therapeuticClass = "خافض كوليسترول (Statin)",
            bnfKeyNote = "BNF: أقل تداخلاً مع CYP3A4 من سيمفاستاتين؛ افصل مضادات الحموضة بساعتين عنه.",
            aliases = listOf("كرستور", "روزفستاتين", "krestor", "crestor")
        ),
        DrugIndexEntry(
            id = "simvastatin",
            genericEn = "Simvastatin",
            genericAr = "سيمفاستاتين",
            egyptianBrandsAr = listOf("زوكور", "ألفاستات"),
            egyptianBrandsEn = listOf("Zocor", "Alvastat"),
            therapeuticClass = "خافض كوليسترول (Statin)",
            bnfKeyNote = "BNF: يُؤخذ مساءً؛ ممنوع مع كلاريثروميسين وكيتوكونازول والجريب فروت (خطر تكسير العضلات).",
            aliases = listOf("زكر", "سمفاستاتين", "zokor", "simvastatn")
        ),

        // --- DIABETES ---
        DrugIndexEntry(
            id = "metformin",
            genericEn = "Metformin",
            genericAr = "ميتفورمين",
            egyptianBrandsAr = listOf("جلوكوفاج", "سيدوفاج", "أمولوكس"),
            egyptianBrandsEn = listOf("Glucophage", "Cidophage"),
            therapeuticClass = "منظم سكر الدم (الخط الأول)",
            bnfKeyNote = "BNF: يُؤخذ مع أو بعد الطعام لتقليل اضطراب المعدة؛ راجع وظائف الكلى ووقّفه قبل صبغة الأشعة.",
            aliases = listOf("جلكوفاج", "جلوكفاج", "سيدفاج", "متفورمين", "متفرمين", "glukofage", "glocophage", "sidophage")
        ),
        DrugIndexEntry(
            id = "glimepiride",
            genericEn = "Glimepiride",
            genericAr = "جليمبيريد",
            egyptianBrandsAr = listOf("أماريل", "دولسيل", "جليماديل"),
            egyptianBrandsEn = listOf("Amaryl", "Dolcyl"),
            therapeuticClass = "خافض سكر (Sulfonylurea)",
            bnfKeyNote = "BNF: دواء عالي الخطورة (هبوط سكر) — يُؤخذ قبل أول وجبة مباشرة؛ احذر مع سيبروفلوكساسين.",
            isHighAlert = true,
            isLasa = true,
            aliases = listOf("امارل", "امريل", "جلمبريد", "amaril", "amryl")
        ),
        DrugIndexEntry(
            id = "gliclazide",
            genericEn = "Gliclazide",
            genericAr = "جليكلازيد",
            egyptianBrandsAr = listOf("دياميكرون MR"),
            egyptianBrandsEn = listOf("Diamicron MR"),
            therapeuticClass = "خافض سكر (Sulfonylurea)",
            bnfKeyNote = "BNF: يُؤخذ مع الإفطار ولا يُكسر قرص MR؛ نبّه لخطر هبوط السكر عند تأخير الوجبات.",
            isHighAlert = true,
            aliases = listOf("ديمكرون", "ديامكرون", "جلكلازيد", "diamikron", "diamicrn")
        ),
        DrugIndexEntry(
            id = "dapagliflozin",
            genericEn = "Dapagliflozin",
            genericAr = "داباجليفلوزين",
            egyptianBrandsAr = listOf("فورسيجا", "جليفوزين", "ميلاروز"),
            egyptianBrandsEn = listOf("Forxiga", "Mellitofix"),
            therapeuticClass = "مثبط SGLT2 للسكري والقلب والكلى",
            bnfKeyNote = "BNF: يُشرب ماء كافٍ؛ أوقفه مؤقتاً عند القيء أو الإسهال الشديد أو الجراحة (Sick-Day Rules).",
            aliases = listOf("فورزيجا", "فرسيجا", "داباجلفوزين", "forziga", "forsiga")
        ),
        DrugIndexEntry(
            id = "empagliflozin",
            genericEn = "Empagliflozin",
            genericAr = "إمباجليفلوزين",
            egyptianBrandsAr = listOf("جاردينس", "مليتوفكس", "إمباكوزا"),
            egyptianBrandsEn = listOf("Jardiance", "Empacoza"),
            therapeuticClass = "مثبط SGLT2 للسكري والقلب والكلى",
            bnfKeyNote = "BNF: راقب علامات الجفاف وهبوط الضغط خاصة مع مدرات البول القوية مثل لازيكس.",
            aliases = listOf("جاردنس", "امباجلفوزين", "jardians", "gardiance")
        ),
        DrugIndexEntry(
            id = "sitagliptin",
            genericEn = "Sitagliptin",
            genericAr = "سيتاجليبتين",
            egyptianBrandsAr = listOf("جانوفيا", "جانوميت", "جليبتمت"),
            egyptianBrandsEn = listOf("Januvia", "Janumet"),
            therapeuticClass = "مثبط DPP-4 للسكري",
            bnfKeyNote = "BNF: منخفض خطر هبوط السكر؛ راجع الطبيب فوراً عند ألم شديد ومستمر بأعلى البطن.",
            aliases = listOf("جنوفيا", "جنوميت", "سيتاجلبتين", "janovia", "ganuvia")
        ),
        DrugIndexEntry(
            id = "insulin",
            genericEn = "Insulin (Glargine / Aspart / Mixtard)",
            genericAr = "أنسولين",
            egyptianBrandsAr = listOf("لانتوس", "توجيو", "نوفورابيد", "ميكستارد", "أنسوليناجيبت"),
            egyptianBrandsEn = listOf("Lantus", "Toujeo", "NovoRapid", "Mixtard"),
            therapeuticClass = "هرمون الأنسولين",
            bnfKeyNote = "BNF & GAHAR High-Alert: تأكد مزدوج من النوع والتركيز والوحدات؛ يُحفظ غير المفتوح بالثلاجة وتُبدَّل أماكن الحقن.",
            isHighAlert = true,
            isLasa = true,
            aliases = listOf("انسولين", "انسولن", "لانتس", "مكستارد", "نوفورابد", "lantos", "insolin")
        ),

        // --- ANTIBIOTICS ---
        DrugIndexEntry(
            id = "co_amoxiclav",
            genericEn = "Co-amoxiclav (Amoxicillin / Clavulanate)",
            genericAr = "أموكسيسيلين / كلافولانيك",
            egyptianBrandsAr = listOf("أوجمنتين", "هايبوتك", "كيورام", "إيموكسكلاف", "ميجاموكس"),
            egyptianBrandsEn = listOf("Augmentin", "Hibiotic", "Curam", "Megamox"),
            therapeuticClass = "مضاد حيوي (بنسلين واسع المجال)",
            bnfKeyNote = "BNF: اسأل عن حساسية البنسلين أولاً! يُؤخذ مع بداية الوجبة لتقليل الإسهال واضطراب المعدة.",
            aliases = listOf("اوجمنتن", "اجمنتين", "هايبوتيك", "هيبوتك", "كيورام", "اموكسيسلين", "ogmantin", "augmentn", "hibiotik")
        ),
        DrugIndexEntry(
            id = "azithromycin",
            genericEn = "Azithromycin",
            genericAr = "أزيثروميسين",
            egyptianBrandsAr = listOf("زيثروماكس", "زيثروكان", "زيسروسين", "أزيروليد"),
            egyptianBrandsEn = listOf("Zithromax", "Zithrokan", "Xithrone"),
            therapeuticClass = "مضاد حيوي (ماكرولايد)",
            bnfKeyNote = "BNF: جرعة واحدة يومياً لـ 3-5 أيام؛ احذر إطالة QT مع أميودارون وكبار السن.",
            aliases = listOf("زثروماكس", "زيثرو", "زيسروماكس", "ازيثرو", "zithromaks", "azithro")
        ),
        DrugIndexEntry(
            id = "clarithromycin",
            genericEn = "Clarithromycin",
            genericAr = "كلاريثروميسين",
            egyptianBrandsAr = listOf("كلاسيد", "كلاريكان", "كلاريميكس"),
            egyptianBrandsEn = listOf("Klacid", "Clarikan"),
            therapeuticClass = "مضاد حيوي (ماكرولايد)",
            bnfKeyNote = "BNF: مثبط قوي لـ CYP3A4 — تداخلات خطيرة مع سيمفاستاتين، أتورفاستاتين، وارفارين، ديجوكسين، ودومبيريدون!",
            aliases = listOf("كلسيد", "كلارثرو", "كلاريثرو", "klasid", "clacid", "clarithro")
        ),
        DrugIndexEntry(
            id = "ciprofloxacin",
            genericEn = "Ciprofloxacin",
            genericAr = "سيبروفلوكساسين",
            egyptianBrandsAr = listOf("سيبروباي", "سيبروفار", "سيبرودار", "رانسيب"),
            egyptianBrandsEn = listOf("Ciprobay", "Ciprofar", "Ciprodar"),
            therapeuticClass = "مضاد حيوي (فلوروكينولون)",
            bnfKeyNote = "BNF: افصله عن الألبان والكالسيوم والحديد؛ احذر تداخل الوارفارين وهبوط السكر والتهاب الأوتار.",
            aliases = listOf("سبروباي", "سيبرو", "سبروفلوكساسين", "siprobay", "cipro", "ciprofloksasin")
        ),
        DrugIndexEntry(
            id = "levofloxacin",
            genericEn = "Levofloxacin",
            genericAr = "ليفوفلوكساسين",
            egyptianBrandsAr = listOf("تافانيك", "ليفانيك", "يونيبيروتك", "تافاسين"),
            egyptianBrandsEn = listOf("Tavanic", "Levanic", "Tavacin"),
            therapeuticClass = "مضاد حيوي (فلوروكينولون)",
            bnfKeyNote = "BNF: افصله ساعتين عن الحديد/الكالسيوم/الزنك؛ احذر اضطراب السكر وإطالة QT والتهاب الأوتار.",
            aliases = listOf("تافنك", "تفانيك", "ليفو", "tavanik", "tavank", "levo")
        ),
        DrugIndexEntry(
            id = "metronidazole",
            genericEn = "Metronidazole",
            genericAr = "ميترونيدازول",
            egyptianBrandsAr = listOf("فلاجيل", "أمريزول", "إليزول"),
            egyptianBrandsEn = listOf("Flagyl", "Amrizole"),
            therapeuticClass = "مضاد للبكتيريا اللاهوائية والطفيليات",
            bnfKeyNote = "BNF: يرفع INR بشدة مع الوارفارين؛ يُؤخذ بعد الطعام وتُتجنب المستحضرات الكحولية.",
            aliases = listOf("فلجيل", "امريزل", "مترونيدازول", "flagil", "flajil", "amrizol")
        ),
        DrugIndexEntry(
            id = "doxycycline",
            genericEn = "Doxycycline",
            genericAr = "دوكسيسيكلين",
            egyptianBrandsAr = listOf("فيبراميسين", "دوكسيدار", "دوكسيمايسين"),
            egyptianBrandsEn = listOf("Vibramycin", "Doxydar"),
            therapeuticClass = "مضاد حيوي (تتراسيكلين)",
            bnfKeyNote = "BNF: يُبلع بكوب ماء كامل بوضعية جلوس 30 دقيقة، ويُفصل عن الألبان والحديد والكالسيوم؛ ممنوع للحوامل والأطفال <12 سنة.",
            aliases = listOf("فيبرميسين", "دوكسي", "doxicycline", "vibramisin")
        ),
        DrugIndexEntry(
            id = "ceftriaxone",
            genericEn = "Ceftriaxone",
            genericAr = "سيفترياكسون",
            egyptianBrandsAr = listOf("روسيفين", "سيفترياكسون", "وينترياكسون", "زوراكسون"),
            egyptianBrandsEn = listOf("Rocephin", "Wintriaxone", "Xon"),
            therapeuticClass = "مضاد حيوي حقن (سيفالوسبورين الجيل 3)",
            bnfKeyNote = "BNF: ممنوع خلطه مع محاليل الكالسيوم (مثل رينجر)؛ اختبر التحسس وراجع الوصفة.",
            aliases = listOf("روسفين", "سفترياكسون", "زوركسون", "rocefin", "ceftriakson")
        ),
        DrugIndexEntry(
            id = "cefuroxime",
            genericEn = "Cefuroxime",
            genericAr = "سيفوروكسيم",
            egyptianBrandsAr = listOf("زينات", "زيفو", "سيفوركس"),
            egyptianBrandsEn = listOf("Zinnat", "Zefu"),
            therapeuticClass = "مضاد حيوي (سيفالوسبورين الجيل 2)",
            bnfKeyNote = "BNF: يُؤخذ بعد الطعام مباشرة لزيادة الامتصاص؛ خيار آمن قليل التداخلات الدوائية.",
            aliases = listOf("زنت", "زيناك", "سيفوركسيم", "zinat", "zinnat")
        ),
        DrugIndexEntry(
            id = "linezolid",
            genericEn = "Linezolid",
            genericAr = "لينيزوليد",
            egyptianBrandsAr = listOf("أفيروزوليد", "زيفوكس"),
            egyptianBrandsEn = listOf("Averozolid", "Zyvox"),
            therapeuticClass = "مضاد حيوي مقيد (Oxazolidinone)",
            bnfKeyNote = "BNF: مثبط MAO — ممنوع مع مضادات الاكتئاب SSRIs وترامادول وسودوإيفيدرين (متلازمة السيروتونين).",
            isHighAlert = true,
            aliases = listOf("افيرزوليد", "لينزوليد", "averozolid", "linzolid")
        ),
        DrugIndexEntry(
            id = "fluconazole",
            genericEn = "Fluconazole",
            genericAr = "فلوكونازول",
            egyptianBrandsAr = listOf("ديفلوكان", "فلوكورال", "فانجيكان"),
            egyptianBrandsEn = listOf("Diflucan", "Flucoral", "Fungican"),
            therapeuticClass = "مضاد فطريات",
            bnfKeyNote = "BNF: يثبط CYP2C9 وCYP3A4 — يرفع الوارفارين وأدوية السكري ويطيل QT مع دومبيريدون.",
            aliases = listOf("ديفلكان", "فلوكنزول", "diflukan", "flukonazole")
        ),

        // --- ANALGESICS & NSAIDS ---
        DrugIndexEntry(
            id = "paracetamol",
            genericEn = "Paracetamol (Acetaminophen)",
            genericAr = "باراسيتامول",
            egyptianBrandsAr = listOf("بانادول", "أبيمول", "سيتال", "بارامول"),
            egyptianBrandsEn = listOf("Panadol", "Abimol", "Cetal", "Paramol"),
            therapeuticClass = "مسكن وخافض حرارة",
            bnfKeyNote = "BNF: الأكثر أماناً لمرضى الضغط والقلب والكلى والحمل؛ الحد الأقصى 4 جم/يوم واحذر التكرار مع أدوية البرد.",
            aliases = listOf("بنادول", "بنادل", "ابمول", "ستال", "برستامول", "panadoll", "banadol", "abmol", "cital")
        ),
        DrugIndexEntry(
            id = "ibuprofen",
            genericEn = "Ibuprofen",
            genericAr = "إيبوبروفين",
            egyptianBrandsAr = listOf("بروفين", "ماركوفين", "ألترافين"),
            egyptianBrandsEn = listOf("Brufen", "Marcofen"),
            therapeuticClass = "مسكن ومضاد التهاب (NSAID)",
            bnfKeyNote = "BNF: يُؤخذ بعد الطعام؛ ممنوع مع الوارفارين وقرحة المعدة والضربة الثلاثية للكلى، ويُضعف أسبرين القلب.",
            aliases = listOf("بروفن", "ايبوبروفن", "بروفيين", "brofen", "brfen", "ibuprofn")
        ),
        DrugIndexEntry(
            id = "diclofenac",
            genericEn = "Diclofenac",
            genericAr = "ديكلوفيناك",
            egyptianBrandsAr = listOf("كتافلام", "فولتارين", "كتافاست", "ديكلوفين", "أولفين"),
            egyptianBrandsEn = listOf("Cataflam", "Voltaren", "Catafast", "Olfen"),
            therapeuticClass = "مسكن ومضاد التهاب (NSAID)",
            bnfKeyNote = "BNF: أعلى خطراً على القلب والشرايين والضغط مقارنة بنابروكسين — تجنبه لمرضى القلب والضغط والوارفارين.",
            aliases = listOf("كيتافلام", "كتفلام", "فولترين", "كتافست", "دكلوفيناك", "kataflam", "voltarin", "diclofnak")
        ),
        DrugIndexEntry(
            id = "ketoprofen",
            genericEn = "Ketoprofen",
            genericAr = "كيتوبروفين",
            egyptianBrandsAr = listOf("كيتوفان", "باي-ألكوفان", "ألكوفان"),
            egyptianBrandsEn = listOf("Ketofan", "Bi-Alcofan", "Alcofan"),
            therapeuticClass = "مسكن ومضاد التهاب (NSAID)",
            bnfKeyNote = "BNF: يُؤخذ بعد الطعام؛ نفس محاذير NSAIDs مع المعدة والضغط والسيولة والكلى.",
            aliases = listOf("كتوفان", "باي الكوفان", "الكوفان", "ketofan", "alcofan")
        ),
        DrugIndexEntry(
            id = "celecoxib_etoricoxib",
            genericEn = "Celecoxib / Etoricoxib",
            genericAr = "سيليكوكسيب / إيتوريكوكسيب",
            egyptianBrandsAr = listOf("سيليبركس", "أركوكسيا", "أنسيكوكس"),
            egyptianBrandsEn = listOf("Celebrex", "Arcoxia", "Ansicox"),
            therapeuticClass = "مضاد التهاب انتقائي (COX-2)",
            bnfKeyNote = "BNF: أخف على المعدة لكنه يرفع ضغط الدم وممنوع لمرضى قصور الشرايين والقلب والضغط غير المنضبط.",
            aliases = listOf("سليبركس", "اركوكسيا", "سيليكوكسب", "selebrex", "arkoxia")
        ),
        DrugIndexEntry(
            id = "methotrexate",
            genericEn = "Methotrexate",
            genericAr = "ميثوتريكسات",
            egyptianBrandsAr = listOf("ميثوتريكسات", "يونيتريكسات"),
            egyptianBrandsEn = listOf("Methotrexate", "Unitrexate"),
            therapeuticClass = "معدل مناعة للروماتويد والصدفية",
            bnfKeyNote = "BNF & GAHAR High-Alert: جرعة أسبوعية واحدة فقط (وليس يومياً!) مع حمض الفوليك؛ ممنوع NSAIDs وكوتريموكسازول معه.",
            isHighAlert = true,
            aliases = listOf("مثوتريكسات", "متوتريكسات", "روماتويد", "methotreksate")
        ),

        // --- THYROID & SUPPLEMENTS ---
        DrugIndexEntry(
            id = "levothyroxine",
            genericEn = "Levothyroxine",
            genericAr = "ليفوثيروكسين",
            egyptianBrandsAr = listOf("إلتروكسين", "يوثيروكس"),
            egyptianBrandsEn = listOf("Eltroxin", "Euthyrox"),
            therapeuticClass = "هرمون الغدة الدرقية",
            bnfKeyNote = "BNF: على الريق قبل الإفطار بـ 45-60 دقيقة؛ افصله 4 ساعات عن الحديد والكالسيوم ومضادات الحموضة والقهوة.",
            isLasa = true,
            aliases = listOf("التروكسين", "التروكسن", "يوثروكس", "غده", "غدة", "eltroksn", "euthyroks", "levothiroxin")
        ),
        DrugIndexEntry(
            id = "iron_supplements",
            genericEn = "Ferrous Sulfate / Iron Complex",
            genericAr = "مكملات الحديد",
            egyptianBrandsAr = listOf("فيروترون", "فيروجلوبين", "هيموجيت", "فرافيرو"),
            egyptianBrandsEn = listOf("Ferrotron", "Feroglobin", "Haemoget"),
            therapeuticClass = "علاج الأنيميا ونقص الحديد",
            bnfKeyNote = "BNF: افصله ساعتين عن الكالسيوم والشاي واللبن و4 ساعات عن الغدة والمضادات الكينولونية؛ فيتامين C يحسّن امتصاصه.",
            aliases = listOf("حديد", "فيرترون", "فرجلوبين", "ferotron", "feroglobn", "iron")
        ),
        DrugIndexEntry(
            id = "calcium_vitd",
            genericEn = "Calcium Carbonate / Citrate + Vitamin D",
            genericAr = "كالسيوم وفيتامين د",
            egyptianBrandsAr = listOf("أوستيوكير", "كالسيترون", "كالمات", "أوسوفورتين", "فيدروب"),
            egyptianBrandsEn = listOf("Osteocare", "Calcitron", "Ossofortin", "Vidrop"),
            therapeuticClass = "مكملات العظام",
            bnfKeyNote = "BNF: كربونات الكالسيوم وفيتامين د يُفضلان مع الطعام؛ افصل الكالسيوم ساعتين عن الحديد والمضادات و4 ساعات عن الغدة.",
            aliases = listOf("كالسيوم", "كلسيوم", "اوستيوكير", "فيتامين د", "فيتامن د", "ostocare", "vit d", "calcium")
        ),
        DrugIndexEntry(
            id = "alendronate",
            genericEn = "Alendronic Acid (Alendronate)",
            genericAr = "أليندرونات",
            egyptianBrandsAr = listOf("فوساماكس", "أليندرو", "بونابيكس"),
            egyptianBrandsEn = listOf("Fosamax", "Alendro", "Bonapex"),
            therapeuticClass = "علاج هشاشة العظام",
            bnfKeyNote = "BNF: قرص أسبوعي على الريق بماء عادي فقط مع البقاء جالساً أو واقفاً 30 دقيقة وفصل الكالسيوم والطعام.",
            aliases = listOf("فوسامكس", "فوزامكس", "هشاشه", "fosamaks", "alendronat")
        ),

        // --- GI & RESPIRATORY ---
        DrugIndexEntry(
            id = "omeprazole",
            genericEn = "Omeprazole / Esomeprazole",
            genericAr = "أوميبرازول / إيزوميبرازول",
            egyptianBrandsAr = listOf("نيكسيوم", "جاسترازول", "أوميز", "بيبزول", "نابيزول", "إيزوميلودان"),
            egyptianBrandsEn = listOf("Nexium", "Gastrazole", "Omez", "Pepzol", "Napizole"),
            therapeuticClass = "مثبط مضخة البروتون (PPI)",
            bnfKeyNote = "BNF: قبل الإفطار بـ 30 دقيقة؛ تجنبه مع كلوبيدوجريل (بلافيكس) — استبدله ببانتوبرازول.",
            aliases = listOf("نكسيوم", "نيكسيم", "اوميبرازول", "اوميز", "نابزول", "neksium", "omeprazol")
        ),
        DrugIndexEntry(
            id = "pantoprazole",
            genericEn = "Pantoprazole",
            genericAr = "بانتوبرازول",
            egyptianBrandsAr = listOf("كونترولوك", "زوركال", "بانتولوك", "أنتوبرال"),
            egyptianBrandsEn = listOf("Controloc", "Zurcal", "Pantoloc", "Antopral"),
            therapeuticClass = "مثبط مضخة البروتون (PPI)",
            bnfKeyNote = "BNF: قبل الإفطار بـ 30 دقيقة؛ الخيار المفضل والآمن لمرضى كلوبيدوجريل (بلافيكس).",
            aliases = listOf("كنترولوك", "بانتولك", "بنتوبرازول", "kontroloc", "zorkal")
        ),
        DrugIndexEntry(
            id = "famotidine",
            genericEn = "Famotidine",
            genericAr = "فاموتيدين",
            egyptianBrandsAr = listOf("أنتودين", "فاموتاك"),
            egyptianBrandsEn = listOf("Antodine", "Famotak"),
            therapeuticClass = "حاصر H2 لحموضة المعدة",
            bnfKeyNote = "BNF: لا يثبط CYP2C19 وآمن مع كلوبيدوجريل؛ مناسب للحموضة الخفيفة والمسائية.",
            aliases = listOf("انتودين", "انتودن", "فموتيدين", "antodin")
        ),
        DrugIndexEntry(
            id = "domperidone",
            genericEn = "Domperidone",
            genericAr = "دومبيريدون",
            egyptianBrandsAr = listOf("موتيليوم", "موتينورم", "فاركوتيليوم"),
            egyptianBrandsEn = listOf("Motilium", "Motinorm"),
            therapeuticClass = "منظم حركة المعدة ومضاد قيء",
            bnfKeyNote = "BNF: قبل الطعام بـ 15-30 دقيقة؛ الحد الأقصى 30 مجم/يوم وممنوع مع كلاريثروميسين وفلوكونازول (إطالة QT).",
            aliases = listOf("موتيليم", "موتليوم", "دومبريدون", "motilum", "motinorm")
        ),
        DrugIndexEntry(
            id = "antacids",
            genericEn = "Aluminium / Magnesium Hydroxide + Alginate",
            genericAr = "مضادات الحموضة",
            egyptianBrandsAr = listOf("جافيسكون", "مالوكس", "موكسال", "إبيكوجيل"),
            egyptianBrandsEn = listOf("Gaviscon", "Maalox", "Moxal", "Epicogel"),
            therapeuticClass = "مضاد حموضة وارتجاع",
            bnfKeyNote = "BNF: يُؤخذ بعد الأكل وعند النوم؛ افصله ساعتين على الأقل عن المضادات والغدة والحديد.",
            aliases = listOf("جافسكون", "جفسكون", "ملوكس", "حموضه", "gafiscon", "malox")
        ),
        DrugIndexEntry(
            id = "pseudoephedrine_cold",
            genericEn = "Pseudoephedrine / Cold Combinations",
            genericAr = "أدوية البرد ومضادات الاحتقان",
            egyptianBrandsAr = listOf("كونجستال", "وان تو ثري 123", "كومتركس", "كلارينيز", "باور كابس"),
            egyptianBrandsEn = listOf("Congestal", "123", "Comtrex", "Clarinase", "Power Caps"),
            therapeuticClass = "مزيل احتقان ومسكّن برد مركب",
            bnfKeyNote = "BNF: يرفع ضغط الدم ويحتوي باراسيتامول مخفي! ممنوع لمرضى الضغط المرتفع والقلب ومثبطات MAO.",
            aliases = listOf("كونجستل", "كونغستال", "كمتركس", "كلارنيز", "برد", "kongestal", "komtrex")
        ),
        DrugIndexEntry(
            id = "salbutamol_ics",
            genericEn = "Salbutamol / Budesonide-Formoterol",
            genericAr = "بخاخات الربو (سالبيوتامول / بوديسونيد)",
            egyptianBrandsAr = listOf("فينتولين", "فاركولين", "سيمبيكورت", "سيريتايد", "بلميكورت"),
            egyptianBrandsEn = listOf("Ventolin", "Farcolin", "Symbicort", "Seretide", "Pulmicort"),
            therapeuticClass = "موسع شعب وكورتيزون مستنشق",
            bnfKeyNote = "BNF: المضمضة بالماء وبصقها بعد بخاخات الكورتيزون تمنع فطريات الفم؛ تجنب بروبرانولول معها.",
            aliases = listOf("فنتولين", "سمبيكورت", "سرتايد", "بخاخ", "ربو", "ventoln", "symbikort")
        ),
        DrugIndexEntry(
            id = "antihistamines",
            genericEn = "Cetirizine / Loratadine / Fexofenadine",
            genericAr = "مضادات الهيستامين الجيل الثاني",
            egyptianBrandsAr = listOf("زيرتك", "كلاريتين", "تلفاست", "أليرجيكس", "ليفوست"),
            egyptianBrandsEn = listOf("Zyrtec", "Claritin", "Telfast", "Levohist"),
            therapeuticClass = "مضاد حساسية",
            bnfKeyNote = "BNF: خيار آمن لمرضى الضغط؛ فيكسوفينادين (تلفاست) يُتجنب تناوله مع عصير التفاح والبرتقال والجريب فروت.",
            aliases = listOf("زرتك", "كلارتين", "تيلفاست", "حساسيه", "zyrtek", "telfst", "klartin")
        ),

        // --- CNS, GOUT & STEROIDS ---
        DrugIndexEntry(
            id = "ssris",
            genericEn = "Sertraline / Escitalopram / Fluoxetine",
            genericAr = "مضادات الاكتئاب (SSRIs)",
            egyptianBrandsAr = listOf("لوسترال", "مودابكس", "سيبراليكس", "إستيكان", "بروزاك", "فيلوزاك"),
            egyptianBrandsEn = listOf("Lustral", "Moodapex", "Cipralex", "Prozac"),
            therapeuticClass = "مضاد اكتئاب وقلق (SSRI)",
            bnfKeyNote = "BNF: ممنوع مع لينيزوليد وترامادول (متلازمة السيروتونين)؛ ويزيد خطر نزيف المعدة مع NSAIDs.",
            aliases = listOf("لسترال", "سبراليكس", "سيبرلكس", "اكتئاب", "lustrall", "sipralex")
        ),
        DrugIndexEntry(
            id = "carbamazepine",
            genericEn = "Carbamazepine",
            genericAr = "كاربامازيبين",
            egyptianBrandsAr = listOf("تيجريتول", "كارباتول"),
            egyptianBrandsEn = listOf("Tegretol", "Carbatol"),
            therapeuticClass = "مضاد صرع وآلام أعصاب",
            bnfKeyNote = "BNF: محفّز قوي لإنزيمات الكبد — يُبطل مفعول حبوب منع الحمل ويخفض الوارفارين وأدوية القلب بشدة.",
            isHighAlert = true,
            aliases = listOf("تجريتول", "تغريتول", "كربامازيبين", "tegritol", "tigretol")
        ),
        DrugIndexEntry(
            id = "sildenafil",
            genericEn = "Sildenafil / Tadalafil",
            genericAr = "سيلدينافيل / تادالافيل",
            egyptianBrandsAr = listOf("فياجرا", "سيلدين", "إيريك", "سياليس", "ديامونريكتا"),
            egyptianBrandsEn = listOf("Viagra", "Silden", "Erec", "Cialis", "Diamonrecta"),
            therapeuticClass = "مثبط PDE-5",
            bnfKeyNote = "BNF: ممنوع تماماً مع النيترات (دينيترا/نيتروماك) وحذر مع حاصرات ألفا للبروستاتا (تامسولوسين) لهبوط الضغط.",
            aliases = listOf("فياغرا", "سيلدن", "ايريك", "سيالس", "viagra", "sialis")
        ),
        DrugIndexEntry(
            id = "allopurinol",
            genericEn = "Allopurinol",
            genericAr = "ألوبيورينول",
            egyptianBrandsAr = listOf("زيلوريك", "نو-يوريك"),
            egyptianBrandsEn = listOf("Zyloric", "No-Uric"),
            therapeuticClass = "علاج النقرس وخافض اليوريك",
            bnfKeyNote = "BNF: يُؤخذ بعد الطعام مع شرب ماء كثير؛ يرفع الطفح الجلدي مع أموكسيسيلين وممنوع مع أزاثيوبرين بجرعته الكاملة.",
            aliases = listOf("زيلورك", "نويوريك", "نقرس", "ziloric", "nouric")
        ),
        DrugIndexEntry(
            id = "corticosteroids",
            genericEn = "Prednisolone / Dexamethasone",
            genericAr = "الكورتيزون الفموي (بريدنيزولون / ديكساميثازون)",
            egyptianBrandsAr = listOf("سولوبريد", "بريدسول", "أبيدون", "ديكسازون", "فورتيكورتين"),
            egyptianBrandsEn = listOf("Solupred", "Predsol", "Apidone", "Dexazone"),
            therapeuticClass = "كورتيكوستيرويد مضاد التهاب",
            bnfKeyNote = "BNF: يُؤخذ صباحاً بعد الإفطار؛ يرفع السكر والضغط ويضاعف قرحة المعدة مع NSAIDs؛ لا يُوقف فجأة بعد الكورس الطويل.",
            aliases = listOf("كورتزون", "سولبريد", "بريدسول", "ديكسا", "ابيدون", "solubred", "dexamethason")
        ),
        DrugIndexEntry(
            id = "tamsulosin",
            genericEn = "Tamsulosin",
            genericAr = "تامسولوسين",
            egyptianBrandsAr = listOf("أومنيك أوكاس", "تامسولين", "بروستيتريلين"),
            egyptianBrandsEn = listOf("Omnic Ocas", "Tamsulin"),
            therapeuticClass = "علاج تضخم البروستاتا (Alpha-blocker)",
            bnfKeyNote = "BNF: يُؤخذ بعد نفس الوجبة يومياً ولا يُمضغ؛ قد يسبب دوخة عند الوقوف خاصة مع أدوية الضغط وسيلدينافيل.",
            aliases = listOf("اومنك", "امنيك", "تمسولوسين", "بروستاتا", "omnik")
        )
    )
}
