package com.example.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.tan

data class UtGeometry(
    val halfSkipMm: Double,
    val fullSkipMm: Double,
    val soundPathLeg1Mm: Double,
)

object CodeEvaluator {

    private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    fun calculateUtGeometry(thicknessMm: Double, probeAngleDeg: Double): UtGeometry {
        val t = if (thicknessMm > 0.0) thicknessMm else 16.0
        val angle = if (probeAngleDeg > 0.0) probeAngleDeg else 60.0
        val rad = angle * PI / 180.0
        val halfSkip = t * tan(rad)
        val soundPath = t / cos(rad)
        return UtGeometry(
            halfSkipMm = halfSkip,
            fullSkipMm = halfSkip * 2.0,
            soundPathLeg1Mm = soundPath,
        )
    }

    fun evaluateDefectAgainstCode(
        methodCode: NdtMethodCode,
        defect: NdtDefect,
        acceptanceCode: AcceptanceCode,
        thicknessMm: Double,
    ): EvaluationResult {
        val t = if (thicknessMm > 0.0) thicknessMm else 16.0
        val len = defect.len
        val depth = defect.depth
        val extra = defect.extra
        val dtype = defect.type

        if (dtype == "Crack") {
            return EvaluationResult(
                status = EvaluationStatus.REJECT,
                reason = "الشقوق مرفوضة قطعياً في جميع الأكواد",
            )
        }

        if (methodCode == NdtMethodCode.UT) {
            return when (acceptanceCode) {
                AcceptanceCode.API_1104 -> {
                    if ((dtype == "Lack of Fusion" || dtype == "Lack of Penetration") && (extra > 100.0 || len > 25.0)) {
                        EvaluationResult(EvaluationStatus.REJECT, "تجاوز حد API 1104 Sec. 9.6")
                    } else if (extra > 100.0 && len > 25.0) {
                        EvaluationResult(EvaluationStatus.REJECT, "تجاوز 100% DAC بطول > 25mm")
                    } else {
                        EvaluationResult(EvaluationStatus.ACCEPT, "ضمن حدود API 1104 Sec. 9.6")
                    }
                }
                AcceptanceCode.ASME_B31_3 -> {
                    if (dtype == "Lack of Fusion" || dtype == "Lack of Penetration") {
                        EvaluationResult(EvaluationStatus.REJECT, "مرفوض وفق ASME B31.3 Para. 344.6.2")
                    } else {
                        val maxL = max(6.0, round1(t / 3.0))
                        if (extra > 100.0 || len > maxL) {
                            EvaluationResult(EvaluationStatus.REJECT, "تجاوز DAC أو الطول > ${maxL}mm")
                        } else {
                            EvaluationResult(EvaluationStatus.ACCEPT, "مقبول وفق ASME B31.3")
                        }
                    }
                }
                AcceptanceCode.ASME_VIII_1 -> {
                    if (dtype == "Lack of Fusion" || dtype == "Lack of Penetration") {
                        EvaluationResult(EvaluationStatus.REJECT, "مرفوض وفق App. 12-3(a)")
                    } else {
                        val lim = when {
                            t <= 19.0 -> 6.0
                            t <= 57.0 -> round1(t / 3.0)
                            else -> 19.0
                        }
                        if (extra > 100.0 && len > lim) {
                            EvaluationResult(EvaluationStatus.REJECT, "تجاوز App. 12-3(b) (> ${lim}mm)")
                        } else {
                            EvaluationResult(EvaluationStatus.ACCEPT, "مقبول وفق App. 12")
                        }
                    }
                }
                AcceptanceCode.AWS_D1_1 -> {
                    if (extra > 110.0 || len > 19.0) {
                        EvaluationResult(EvaluationStatus.REJECT, "مرفوض وفق AWS D1.1 Table 6.2")
                    } else {
                        EvaluationResult(EvaluationStatus.ACCEPT, "مقبول وفق AWS D1.1 Table 6.2")
                    }
                }
            }
        }

        if (methodCode == NdtMethodCode.VT) {
            if (dtype == "Undercut") {
                val maxUc = when (acceptanceCode) {
                    AcceptanceCode.API_1104 -> 0.8
                    AcceptanceCode.AWS_D1_1 -> 1.0
                    else -> 0.8
                }
                return if (depth > maxUc || (depth > 0.4 && len > 50.0)) {
                    EvaluationResult(EvaluationStatus.REJECT, "عمق Undercut (${depth}mm) يتجاوز ${acceptanceCode.codeName}")
                } else {
                    EvaluationResult(EvaluationStatus.ACCEPT, "ضمن حدود ${acceptanceCode.codeName}")
                }
            }
            if (dtype == "Excess Reinforcement") {
                val maxReinf = if (acceptanceCode == AcceptanceCode.ASME_B31_3) {
                    if (t <= 13.0) 1.5 else 3.0
                } else {
                    3.0
                }
                return if (depth > maxReinf) {
                    EvaluationResult(EvaluationStatus.REJECT, "ارتفاع التاج > ${maxReinf}mm")
                } else {
                    EvaluationResult(EvaluationStatus.ACCEPT, "ارتفاع مقبول ≤ ${maxReinf}mm")
                }
            }
            return if (len > 6.0) {
                EvaluationResult(EvaluationStatus.REJECT, "طول العيب السطحي > 6mm")
            } else {
                EvaluationResult(EvaluationStatus.ACCEPT, "مقبول بصرياً وفق ${acceptanceCode.codeName}")
            }
        }

        if (methodCode == NdtMethodCode.PT || methodCode == NdtMethodCode.MT) {
            if (dtype == "Linear Indication" || dtype == "Lack of Fusion") {
                val maxLin = when (acceptanceCode) {
                    AcceptanceCode.API_1104 -> 25.0
                    AcceptanceCode.ASME_B31_3 -> 1.5
                    AcceptanceCode.ASME_VIII_1 -> 1.5
                    AcceptanceCode.AWS_D1_1 -> 3.0
                }
                return if (len > maxLin) {
                    EvaluationResult(EvaluationStatus.REJECT, "مؤشر خطي (${len}mm > ${maxLin}mm)")
                } else {
                    EvaluationResult(EvaluationStatus.ACCEPT, "ضمن حد المؤشر الخطي")
                }
            }
            val maxRound = if (acceptanceCode == AcceptanceCode.ASME_VIII_1) 5.0 else 3.0
            return if (len > maxRound) {
                EvaluationResult(EvaluationStatus.REJECT, "مؤشر دائري (${len}mm > ${maxRound}mm)")
            } else {
                EvaluationResult(EvaluationStatus.ACCEPT, "مؤشر دائري مقبول ≤ ${maxRound}mm")
            }
        }

        if (methodCode == NdtMethodCode.RT) {
            if (dtype == "Lack of Penetration" || dtype == "Lack of Fusion") {
                if (acceptanceCode != AcceptanceCode.API_1104) {
                    return EvaluationResult(EvaluationStatus.REJECT, "مرفوض كلياً في ${acceptanceCode.codeName}")
                }
                return if (len > 25.0) {
                    EvaluationResult(EvaluationStatus.REJECT, "تجاوز 25mm في API 1104")
                } else {
                    EvaluationResult(EvaluationStatus.ACCEPT, "ضمن API 1104 Sec. 9.3")
                }
            }
            if (dtype == "Slag Inclusion") {
                val maxSlag = if (acceptanceCode == AcceptanceCode.API_1104) 50.0 else round1(t / 3.0)
                return if (len > maxSlag) {
                    EvaluationResult(EvaluationStatus.REJECT, "شوائب > ${maxSlag}mm في ${acceptanceCode.codeName}")
                } else {
                    EvaluationResult(EvaluationStatus.ACCEPT, "ضمن حدود ${acceptanceCode.codeName}")
                }
            }
            return if (len > 3.0) {
                EvaluationResult(EvaluationStatus.REJECT, "حجم المسامية (${len}mm) يتجاوز 3mm")
            } else {
                EvaluationResult(EvaluationStatus.ACCEPT, "مسامية مقبولة وفق ${acceptanceCode.codeName}")
            }
        }

        return EvaluationResult(EvaluationStatus.ACCEPT, "مطابق للمواصفة")
    }

    fun getMethodOverallStatus(
        methodState: MethodState,
        acceptanceCode: AcceptanceCode,
        thicknessMm: Double,
    ): EvaluationStatus {
        if (methodState.defects.isEmpty()) return EvaluationStatus.ACCEPT
        for (defect in methodState.defects) {
            val res = evaluateDefectAgainstCode(methodState.code, defect, acceptanceCode, thicknessMm)
            if (res.status == EvaluationStatus.REJECT) return EvaluationStatus.REJECT
        }
        return EvaluationStatus.ACCEPT
    }
}
