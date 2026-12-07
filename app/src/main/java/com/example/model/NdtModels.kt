package com.example.model

enum class NdtMethodCode(
    val code: String,
    val nameAr: String,
    val nameEn: String,
    val procedure: String,
    val extraLabel: String,
) {
    VT(
        code = "VT",
        nameAr = "الفحص البصري",
        nameEn = "Visual Testing",
        procedure = "NDT-VT-PR-01 Rev.2",
        extraLabel = "ارتفاع / انحراف (mm)",
    ),
    PT(
        code = "PT",
        nameAr = "الفحص بالسوائل المتغلغلة",
        nameEn = "Liquid Penetrant Testing",
        procedure = "NDT-PT-PR-02 Rev.3",
        extraLabel = "عرض النزف (Bleed-out mm)",
    ),
    MT(
        code = "MT",
        nameAr = "الفحص بالجزيئات المغناطيسية",
        nameEn = "Magnetic Particle Testing",
        procedure = "NDT-MT-PR-03 Rev.2",
        extraLabel = "تيار / شدة المجال (A/m)",
    ),
    UT(
        code = "UT",
        nameAr = "الفحص بالموجات فوق الصوتية",
        nameEn = "Ultrasonic Testing",
        procedure = "NDT-UT-PR-04 Rev.4",
        extraLabel = "نسبة الصدى (% DAC)",
    ),
    RT(
        code = "RT",
        nameAr = "الفحص بالتصوير الإشعاعي",
        nameEn = "Radiographic Testing",
        procedure = "NDT-RT-PR-05 Rev.3",
        extraLabel = "الكثافة الضوئية (Density)",
    );

    fun defectTypes(): List<DefectTypeOption> = when (this) {
        VT -> listOf(
            DefectTypeOption("Crack", "شق سطحي (Surface Crack)"),
            DefectTypeOption("Undercut", "تآكل جانبي (Undercut)"),
            DefectTypeOption("Excess Reinforcement", "زيادة ارتفاع التاج (Excess Reinforcement)"),
            DefectTypeOption("Hi-Lo Misalignment", "عدم محاذاة (Hi-Lo Misalignment)"),
            DefectTypeOption("Surface Porosity", "مسامية سطحية (Surface Porosity)"),
            DefectTypeOption("Incomplete Fill", "نقص ملء (Underfill)"),
        )
        PT -> listOf(
            DefectTypeOption("Crack", "شق سطحي نافذ (Surface Crack)"),
            DefectTypeOption("Linear Indication", "مؤشر خطي (Linear Indication L > 3W)"),
            DefectTypeOption("Rounded Indication", "مؤشر دائري (Rounded Indication)"),
            DefectTypeOption("Cluster Porosity", "مسامية متجمعة (Cluster Porosity)"),
        )
        MT -> listOf(
            DefectTypeOption("Crack", "شق سطحي / تحت السطح (Crack)"),
            DefectTypeOption("Linear Indication", "مؤشر خطي (Linear Indication)"),
            DefectTypeOption("Lack of Fusion", "نقص اندماج سطحي (Surface LOF)"),
            DefectTypeOption("Rounded Indication", "مؤشر دائري (Rounded Indication)"),
        )
        UT -> listOf(
            DefectTypeOption("Crack", "شق داخلي (Internal Crack)"),
            DefectTypeOption("Lack of Fusion", "نقص اندماج (Lack of Fusion - LOF)"),
            DefectTypeOption("Lack of Penetration", "نقص اختراق الجذر (Lack of Penetration - LOP)"),
            DefectTypeOption("Slag Inclusion", "شوائب خبثية (Elongated Slag - ESI)"),
            DefectTypeOption("Porosity", "مسامية داخلية (Internal Porosity)"),
        )
        RT -> listOf(
            DefectTypeOption("Crack", "شق إشعاعي (Crack)"),
            DefectTypeOption("Lack of Penetration", "نقص اختراق (Incomplete Penetration)"),
            DefectTypeOption("Lack of Fusion", "نقص اندماج (Incomplete Fusion)"),
            DefectTypeOption("Slag Inclusion", "شوائب خبثية (Slag Inclusion)"),
            DefectTypeOption("Porosity", "مسامية غازية (Gas Porosity)"),
            DefectTypeOption("Tungsten Inclusion", "شوائب تنغستن (Tungsten Inclusion)"),
        )
    }
}

enum class AcceptanceCode(
    val codeName: String,
    val subtitleAr: String,
) {
    API_1104("API 1104", "خطوط الأنابيب"),
    ASME_B31_3("ASME B31.3", "أنابيب العمليات"),
    ASME_VIII_1("ASME Sec. VIII Div. 1", "أوعية الضغط"),
    AWS_D1_1("AWS D1.1", "المنشآت الفولاذية"),
}

enum class EvaluationStatus {
    ACCEPT,
    REJECT,
}

data class EvaluationResult(
    val status: EvaluationStatus,
    val reason: String,
)

data class DefectTypeOption(
    val value: String,
    val labelAr: String,
)

data class NdtDefect(
    val id: String,
    val type: String,
    val loc: String,
    val len: Double,
    val depth: Double,
    val extra: Double,
)

data class JointTypeOption(
    val value: String,
    val labelAr: String,
)

val JOINT_TYPE_OPTIONS = listOf(
    JointTypeOption("Butt Weld (Single V-Groove)", "وصلة تناكبية (Butt Weld - Single V)"),
    JointTypeOption("Double V Butt Weld", "وصلة تناكبية مزدوجة (Double V Butt)"),
    JointTypeOption("Fillet Weld (T-Joint)", "وصلة زاوية (Fillet Weld - T-Joint)"),
    JointTypeOption("Nozzle / Branch Weld", "وصلة فوهة (Nozzle / Branch Weld)"),
)

val QUALIFICATION_OPTIONS = listOf(
    "ASNT NDT Level II",
    "ASNT NDT Level III",
    "ISO 9712 Level 2",
)

data class ProjectWeldData(
    val client: String = "الشركة الهندسية للصناعات البترولية",
    val project: String = "توسعة محطة الضخ الرئيسية - الخط 24 بوصة",
    val reportNo: String = "NDT-2026-104",
    val weldId: String = "W-108-A",
    val jointType: String = "Butt Weld (Single V-Groove)",
    val material: String = "ST 37 / Carbon Steel (API 5L X52)",
    val thickness: String = "16",
    val inspector: String = "م. علي وردة (Ali Wardeh)",
    val qualification: String = "ASNT NDT Level II",
    val date: String = "2026-12-07",
)

sealed interface MethodParams

data class VtParams(
    val lighting: String = "1250 Lux (إضاءة مباشرة وموضعية)",
    val viewingAngle: String = "≥ 30° عند مسافة ≤ 600 mm",
    val surfaceCond: String = "نظيف ومجلو من الخبث والطرطشة (Wire Brushed)",
    val weldGauge: String = "Bridge Cam & Hi-Lo Weld Gauge",
    val reinforcement: String = "1.5 mm",
    val undercutMax: String = "0.4 mm",
) : MethodParams

data class PtParams(
    val penetrantType: String = "Type II - Visible Solvent Removable (أحمر مرئي)",
    val cleaner: String = "Solvent Cleaner / Remover (SKC-S)",
    val developer: String = "Non-Aqueous Wet Developer (SKD-S2)",
    val dwellTime: String = "15 دقيقة (Dwell Time)",
    val devTime: String = "10 دقائق (Development Time)",
    val surfaceTemp: String = "24 °C (النطاق المسموح 10–50 °C)",
) : MethodParams

data class MtParams(
    val technique: String = "Electromagnetic Yoke (AC / Half-Wave DC)",
    val particleType: String = "Wet Visible Black Ink + White Contrast Paint",
    val liftingPower: String = "4.5 kg (10 lb) AC Verified / 18 kg DC",
    val fieldOrientation: String = "اتجاهان متعامدان (Longitudinal & Transverse)",
    val poleSpacing: String = "100 - 150 mm",
    val surfaceTemp: String = "26 °C",
) : MethodParams

data class UtParams(
    val equipment: String = "Olympus EPOCH 650 Digital Flaw Detector",
    val probeAngle: String = "60",
    val frequency: String = "4.0 MHz (8×9 mm Shear Wave)",
    val calBlock: String = "IIW Type 1 (V1) + DAC Reference Block",
    val refGain: String = "48.5",
    val scanGain: String = "Ref + 6 dB (54.5 dB) | Couplant: Cellulose Gel",
    val probeOffset: Float = 28f,
) : MethodParams

data class RtParams(
    val sourceType: String = "Ir-192 (Iridium-192) / X-Ray 220 kV",
    val filmType: String = "AGFA Structurix D7 (Class II) + Lead Screens",
    val iqiType: String = "ASTM 1B Wire IQI (Sensitivity 2-2T / 1.8%)",
    val sfd: String = "650 mm (Source-to-Film Distance)",
    val opticalDensity: String = "2.65 H&D (النطاق المقبول 2.0 – 4.0)",
    val ugValue: String = "0.18 mm (Geometric Unsharpness Ug ≤ 0.51 mm)",
) : MethodParams

data class MethodState(
    val code: NdtMethodCode,
    val active: Boolean = true,
    val params: MethodParams,
    val defects: List<NdtDefect>,
)

fun createDefaultMethodsMap(): Map<NdtMethodCode, MethodState> = mapOf(
    NdtMethodCode.VT to MethodState(
        code = NdtMethodCode.VT,
        active = true,
        params = VtParams(),
        defects = listOf(
            NdtDefect(id = "VT-01", type = "Undercut", loc = "85 mm من الصفر", len = 10.0, depth = 0.4, extra = 0.4),
        ),
    ),
    NdtMethodCode.PT to MethodState(
        code = NdtMethodCode.PT,
        active = true,
        params = PtParams(),
        defects = listOf(
            NdtDefect(id = "PT-01", type = "Rounded Indication", loc = "210 mm من الصفر", len = 2.0, depth = 0.5, extra = 1.8),
        ),
    ),
    NdtMethodCode.MT to MethodState(
        code = NdtMethodCode.MT,
        active = true,
        params = MtParams(),
        defects = listOf(
            NdtDefect(id = "MT-01", type = "Linear Indication", loc = "340 mm من الصفر", len = 5.5, depth = 1.2, extra = 2400.0),
        ),
    ),
    NdtMethodCode.UT to MethodState(
        code = NdtMethodCode.UT,
        active = true,
        params = UtParams(),
        defects = listOf(
            NdtDefect(id = "UT-01", type = "Slag Inclusion", loc = "190 mm من الصفر", len = 8.0, depth = 9.5, extra = 85.0),
        ),
    ),
    NdtMethodCode.RT to MethodState(
        code = NdtMethodCode.RT,
        active = true,
        params = RtParams(),
        defects = listOf(
            NdtDefect(id = "RT-01", type = "Porosity", loc = "410 mm من الصفر", len = 2.5, depth = 1.5, extra = 2.65),
        ),
    ),
)
