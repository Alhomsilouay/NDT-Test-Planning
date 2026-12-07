package com.example.pdf

import com.example.model.AcceptanceCode
import com.example.model.CodeEvaluator
import com.example.model.EvaluationStatus
import com.example.model.MethodState
import com.example.model.MtParams
import com.example.model.NdtMethodCode
import com.example.model.PtParams
import com.example.model.RtParams
import com.example.model.UtParams
import com.example.model.VtParams
import com.example.viewmodel.NdtUiState
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.tan

object NdtReportHtmlGenerator {

    private fun esc(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)

    private fun buildMethodSvg(methodState: MethodState, thicknessMm: Double): String {
        return when (methodState.code) {
            NdtMethodCode.VT -> {
                val p = methodState.params as VtParams
                """
                <svg viewBox="0 0 520 175" width="100%" height="150" style="display:block;">
                    <rect x="20" y="65" width="480" height="65" fill="#1e293b" stroke="#64748b" stroke-width="1.5"/>
                    <polygon points="215,65 305,65 272,130 248,130" fill="#334155" stroke="#94a3b8" stroke-width="1.5"/>
                    <path d="M 215 65 Q 260 44 305 65" fill="#475569" stroke="#38bdf8" stroke-width="2"/>
                    <path d="M 205 65 Q 210 73 215 65" fill="none" stroke="#ef4444" stroke-width="2.5"/>
                    <line x1="260" y1="53" x2="345" y2="53" stroke="#f59e0b" stroke-dasharray="4,3"/>
                    <text x="350" y="56" fill="#fbbf24" font-size="11">ارتفاع التاج (Reinforcement: ${esc(p.reinforcement)})</text>
                    <text x="195" y="48" fill="#fca5a5" font-size="11" text-anchor="end">فحص التآكل الجانبي (Undercut)</text>
                    <text x="260" y="155" fill="#93c5fd" font-size="11" text-anchor="middle">مقطع الفحص البصري المباشر (VT Weld Profile &amp; Gauge Check)</text>
                </svg>
                """.trimIndent()
            }
            NdtMethodCode.PT -> {
                """
                <svg viewBox="0 0 520 175" width="100%" height="150" style="display:block;">
                    <rect x="30" y="75" width="460" height="65" fill="#1e293b" stroke="#64748b" stroke-width="1.5"/>
                    <rect x="30" y="69" width="460" height="6" fill="#f8fafc"/>
                    <polygon points="260,75 253,108 265,108" fill="#dc2626"/>
                    <ellipse cx="260" cy="69" rx="22" ry="7" fill="#ef4444" opacity="0.85"/>
                    <text x="260" y="42" fill="#fca5a5" font-size="12" font-weight="bold" text-anchor="middle">نزف السائل المتغلغل الأحمر فوق طبقة المظهر البيضاء (Bleed-out)</text>
                    <text x="260" y="160" fill="#cbd5e1" font-size="11" text-anchor="middle">آلية الكشف الشعري للعيوب المفتوحة على السطح (PT Capillary Action)</text>
                </svg>
                """.trimIndent()
            }
            NdtMethodCode.MT -> {
                """
                <svg viewBox="0 0 520 175" width="100%" height="150" style="display:block;">
                    <rect x="30" y="85" width="460" height="55" fill="#1e293b" stroke="#64748b" stroke-width="1.5"/>
                    <rect x="115" y="30" width="26" height="55" fill="#2563eb" stroke="#93c5fd"/>
                    <rect x="379" y="30" width="26" height="55" fill="#2563eb" stroke="#93c5fd"/>
                    <rect x="115" y="20" width="290" height="14" rx="4" fill="#1d4ed8"/>
                    <text x="128" y="62" fill="#fff" font-size="11" font-weight="bold" text-anchor="middle">N</text>
                    <text x="392" y="62" fill="#fff" font-size="11" font-weight="bold" text-anchor="middle">S</text>
                    <line x1="141" y1="105" x2="252" y2="105" stroke="#38bdf8" stroke-width="2" stroke-dasharray="6,3"/>
                    <line x1="268" y1="105" x2="379" y2="105" stroke="#38bdf8" stroke-width="2" stroke-dasharray="6,3"/>
                    <line x1="260" y1="85" x2="260" y2="115" stroke="#ef4444" stroke-width="3"/>
                    <path d="M 248 85 Q 260 64 272 85" fill="none" stroke="#f59e0b" stroke-width="2.5"/>
                    <text x="260" y="54" fill="#fbbf24" font-size="11" font-weight="bold" text-anchor="middle">تسرب الفيض المغناطيسي وتجمع الجزيئات (Flux Leakage)</text>
                    <text x="260" y="160" fill="#cbd5e1" font-size="11" text-anchor="middle">المغنطة العرضية والطولية باستخدام Yoke للكشف عن العيوب السطحية وتحت السطحية</text>
                </svg>
                """.trimIndent()
            }
            NdtMethodCode.UT -> {
                val p = methodState.params as UtParams
                val angle = p.probeAngle.toDoubleOrNull() ?: 60.0
                val offset = p.probeOffset.toDouble()
                val rad = angle * PI / 180.0
                val halfSkip = thicknessMm * tan(rad)
                val soundPath = thicknessMm / cos(rad)
                val scale = 2.6
                val weldCL = 290.0
                val probeX = max(55.0, weldCL - offset * scale)
                val leg1X = probeX + halfSkip * scale
                val leg2X = leg1X + halfSkip * scale

                """
                <svg viewBox="0 0 520 175" width="100%" height="150" style="display:block;">
                    <rect x="30" y="55" width="460" height="75" fill="#1e293b" stroke="#64748b" stroke-width="1.5"/>
                    <line x1="$weldCL" y1="30" x2="$weldCL" y2="148" stroke="#38bdf8" stroke-dasharray="5,3"/>
                    <polygon points="${weldCL - 26},55 ${weldCL + 26},55 ${weldCL + 10},130 ${weldCL - 10},130" fill="#334155" stroke="#94a3b8"/>
                    <polyline points="$probeX,55 $leg1X,130 $leg2X,55" fill="none" stroke="#f59e0b" stroke-width="2.6"/>
                    <rect x="${probeX - 16}" y="37" width="32" height="18" rx="3" fill="#2563eb" stroke="#93c5fd"/>
                    <text x="$probeX" y="49" fill="#fff" font-size="10" font-weight="bold" text-anchor="middle">${angle.toInt()}°</text>
                    <text x="260" y="163" fill="#fde68a" font-size="11" text-anchor="middle">
                        Half Skip = ${fmt1(halfSkip)} mm | Full Skip = ${fmt1(halfSkip * 2)} mm | Sound Path (1 Leg) = ${fmt1(soundPath)} mm
                    </text>
                </svg>
                """.trimIndent()
            }
            NdtMethodCode.RT -> {
                val p = methodState.params as RtParams
                val srcShort = p.sourceType.split(" ").firstOrNull() ?: "Ir-192"
                val filmShort = p.filmType.split("(").firstOrNull()?.trim() ?: p.filmType
                """
                <svg viewBox="0 0 520 175" width="100%" height="150" style="display:block;">
                    <circle cx="260" cy="24" r="9" fill="#f59e0b" stroke="#fef3c7" stroke-width="2"/>
                    <text x="276" y="28" fill="#fbbf24" font-size="11" font-weight="bold">مصدر الإشعاع (${esc(srcShort)})</text>
                    <polygon points="260,33 175,125 345,125" fill="#f59e0b" fill-opacity="0.14" stroke="#f59e0b" stroke-dasharray="4,3"/>
                    <rect x="130" y="92" width="260" height="24" fill="#334155" stroke="#94a3b8" stroke-width="1.5"/>
                    <polygon points="242,92 278,92 270,116 250,116" fill="#475569" stroke="#cbd5e1"/>
                    <rect x="210" y="86" width="22" height="6" fill="#38bdf8"/>
                    <text x="204" y="88" fill="#7dd3fc" font-size="10" text-anchor="end">IQI مؤشر الحساسية</text>
                    <rect x="155" y="123" width="210" height="7" fill="#10b981"/>
                    <text x="260" y="155" fill="#a7f3d0" font-size="11" text-anchor="middle">
                        فيلم التصوير الإشعاعي (${esc(filmShort)}) — SFD: ${esc(p.sfd)}
                    </text>
                </svg>
                """.trimIndent()
            }
        }
    }

    private fun buildSingleSheetHtml(
        uiState: NdtUiState,
        methodState: MethodState,
        isBatchItem: Boolean,
    ): String {
        val m = methodState.code
        val pd = uiState.projectData
        val thickness = uiState.thicknessMm
        val overallStatus = uiState.methodStatus(m)

        val techRowsHtml = when (m) {
            NdtMethodCode.VT -> {
                val p = methodState.params as VtParams
                """
                <tr><td class="lbl">شدة الإضاءة (Lighting)</td><td>${esc(p.lighting)}</td><td class="lbl">زاوية ومسافة الرؤية</td><td>${esc(p.viewingAngle)}</td></tr>
                <tr><td class="lbl">حالة السطح (Surface)</td><td>${esc(p.surfaceCond)}</td><td class="lbl">أدوات القياس (Gauges)</td><td>${esc(p.weldGauge)}</td></tr>
                <tr><td class="lbl">ارتفاع التاج (Reinforcement)</td><td class="ltr">${esc(p.reinforcement)}</td><td class="lbl">أقصى تآكل (Undercut)</td><td class="ltr">${esc(p.undercutMax)}</td></tr>
                """.trimIndent()
            }
            NdtMethodCode.PT -> {
                val p = methodState.params as PtParams
                """
                <tr><td class="lbl">نوع المتغلغل (Penetrant)</td><td>${esc(p.penetrantType)}</td><td class="lbl">المزيل (Cleaner)</td><td>${esc(p.cleaner)}</td></tr>
                <tr><td class="lbl">المظهر (Developer)</td><td>${esc(p.developer)}</td><td class="lbl">درجة حرارة السطح</td><td class="ltr">${esc(p.surfaceTemp)}</td></tr>
                <tr><td class="lbl">زمن التغلغل (Dwell Time)</td><td>${esc(p.dwellTime)}</td><td class="lbl">زمن التظهير (Dev. Time)</td><td>${esc(p.devTime)}</td></tr>
                """.trimIndent()
            }
            NdtMethodCode.MT -> {
                val p = methodState.params as MtParams
                """
                <tr><td class="lbl">تقنية المغنطة (Technique)</td><td>${esc(p.technique)}</td><td class="lbl">نوع الجزيئات (Particles)</td><td>${esc(p.particleType)}</td></tr>
                <tr><td class="lbl">قوة الرفع (Lifting Power)</td><td>${esc(p.liftingPower)}</td><td class="lbl">اتجاه المجال (Orientation)</td><td>${esc(p.fieldOrientation)}</td></tr>
                <tr><td class="lbl">المسافة بين القطبين</td><td class="ltr">${esc(p.poleSpacing)}</td><td class="lbl">درجة حرارة السطح</td><td class="ltr">${esc(p.surfaceTemp)}</td></tr>
                """.trimIndent()
            }
            NdtMethodCode.UT -> {
                val p = methodState.params as UtParams
                """
                <tr><td class="lbl">جهاز الفحص (Equipment)</td><td class="ltr">${esc(p.equipment)}</td><td class="lbl">زاوية المجس (Probe Angle)</td><td class="ltr">${esc(p.probeAngle)}° Shear Wave</td></tr>
                <tr><td class="lbl">التردد والمقاس (Probe)</td><td class="ltr">${esc(p.frequency)}</td><td class="lbl">كتلة المعايرة (Cal. Block)</td><td class="ltr">${esc(p.calBlock)}</td></tr>
                <tr><td class="lbl">حساسية المرجع (Ref. Gain)</td><td class="ltr">${esc(p.refGain)} dB</td><td class="lbl">حساسية المسح ومادة التوصيل</td><td class="ltr">${esc(p.scanGain)}</td></tr>
                """.trimIndent()
            }
            NdtMethodCode.RT -> {
                val p = methodState.params as RtParams
                """
                <tr><td class="lbl">مصدر الإشعاع (Source)</td><td class="ltr">${esc(p.sourceType)}</td><td class="lbl">نوع الفيلم (Film Class)</td><td class="ltr">${esc(p.filmType)}</td></tr>
                <tr><td class="lbl">مؤشر الجودة (IQI)</td><td class="ltr">${esc(p.iqiType)}</td><td class="lbl">مسافة المصدر للفيلم (SFD)</td><td class="ltr">${esc(p.sfd)}</td></tr>
                <tr><td class="lbl">الكثافة الضوئية (Density)</td><td class="ltr">${esc(p.opticalDensity)}</td><td class="lbl">عدم الوضوح الهندسي (Ug)</td><td class="ltr">${esc(p.ugValue)}</td></tr>
                """.trimIndent()
            }
        }

        val resultsRowsHtml = if (methodState.defects.isEmpty()) {
            """
            <tr>
                <td colspan="9" style="text-align:center; font-weight:800; color:#047857; padding:10px; background:#ecfdf5;">
                    لم يتم رصد أي عيوب تتجاوز حدود التسجيل — الوصلة مطابقة ومقبولة بالكامل (NO RECORDABLE DEFECTS - ACCEPTED)
                </td>
            </tr>
            """.trimIndent()
        } else {
            methodState.defects.joinToString("\n") { d ->
                val evalSelected = CodeEvaluator.evaluateDefectAgainstCode(m, d, uiState.selectedCode, thickness)
                val eApi = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.API_1104, thickness).status
                val eB31 = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.ASME_B31_3, thickness).status
                val eViii = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.ASME_VIII_1, thickness).status
                val eAws = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.AWS_D1_1, thickness).status

                val badgeClass = if (evalSelected.status == EvaluationStatus.ACCEPT) "badge-acc" else "badge-rej"
                """
                <tr>
                    <td class="ltr">${esc(pd.weldId)}</td>
                    <td class="ltr">${esc(d.id)}</td>
                    <td>${esc(d.type)}</td>
                    <td>${esc(d.loc)}</td>
                    <td class="ltr">${d.len} mm</td>
                    <td class="ltr">${d.depth} mm</td>
                    <td class="ltr">${d.extra}</td>
                    <td style="font-size:10px;" class="ltr">
                        API:${if (eApi == EvaluationStatus.ACCEPT) "ACC" else "REJ"} | B31.3:${if (eB31 == EvaluationStatus.ACCEPT) "ACC" else "REJ"} | VIII:${if (eViii == EvaluationStatus.ACCEPT) "ACC" else "REJ"} | AWS:${if (eAws == EvaluationStatus.ACCEPT) "ACC" else "REJ"}
                    </td>
                    <td><span class="$badgeClass">${evalSelected.status.name}</span></td>
                </tr>
                """.trimIndent()
            }
        }

        val overallBadgeClass = if (overallStatus == EvaluationStatus.ACCEPT) "badge-acc" else "badge-rej"
        val overallText = if (overallStatus == EvaluationStatus.ACCEPT) {
            "مقبول نهائياً — ACCEPTED"
        } else {
            "مرفوض / يتطلب إصلاح — REJECTED"
        }

        return """
        <div class="report-sheet ${if (isBatchItem) "batch-page-break" else ""}">
            <table class="rep-header-table">
                <tr>
                    <td style="width:22%; text-align:center; background:#f8fafc;">
                        <div style="font-size:18px; font-weight:800; color:#0f172a;" class="ltr">${m.code} REPORT</div>
                        <div style="font-size:11px; color:#475569;">تطوير: Ali Wardeh</div>
                    </td>
                    <td style="width:52%;">
                        <div class="rep-title-main">تقرير ${esc(m.nameAr)} للحامات</div>
                        <div class="rep-title-sub ltr">${esc(m.nameEn.uppercase(Locale.US))} EXAMINATION REPORT</div>
                    </td>
                    <td style="width:26%; font-size:11px;">
                        <div><strong>رقم التقرير:</strong> <span class="ltr">${esc(pd.reportNo)}-${m.code}</span></div>
                        <div><strong>التاريخ:</strong> <span class="ltr">${esc(pd.date)}</span></div>
                        <div><strong>الكود المعتمد:</strong> <span class="ltr" style="color:#1d4ed8;">${esc(uiState.selectedCode.codeName)}</span></div>
                        <div><strong>الإجراء:</strong> <span class="ltr">${esc(m.procedure)}</span></div>
                    </td>
                </tr>
            </table>

            <div class="rep-section-bar">1. بيانات المشروع والوصلة الملحومة (PROJECT &amp; WELD IDENTIFICATION)</div>
            <table class="rep-grid-table">
                <tr>
                    <td class="lbl">العميل (Client)</td><td>${esc(pd.client)}</td>
                    <td class="lbl">المشروع (Project)</td><td>${esc(pd.project)}</td>
                </tr>
                <tr>
                    <td class="lbl">رقم الوصلة (Weld ID)</td><td class="ltr">${esc(pd.weldId)}</td>
                    <td class="lbl">نوع الوصلة (Joint Type)</td><td class="ltr">${esc(pd.jointType)}</td>
                </tr>
                <tr>
                    <td class="lbl">المادة (Material)</td><td class="ltr">${esc(pd.material)}</td>
                    <td class="lbl">السماكة (Thickness)</td><td class="ltr">${esc(pd.thickness)} mm</td>
                </tr>
            </table>

            <div class="rep-section-bar">2. معاملات الفحص والمعدات الخاصة بطريقة ${esc(m.nameAr)} (${m.code} PARAMETERS)</div>
            <table class="rep-grid-table">
                $techRowsHtml
            </table>

            <div class="rep-section-bar">3. المخطط الهندسي المرجعي لمنطقة الفحص (${m.code} REFERENCE SKETCH)</div>
            <div style="border:1px solid #1e293b; border-top:none; background:#090e1a; padding:6px;">
                ${buildMethodSvg(methodState, thickness)}
            </div>

            <div class="rep-section-bar">4. سجل نتائج الفحص وتقييم العيوب (EXAMINATION RESULTS &amp; EVALUATION)</div>
            <table class="rep-grid-table" style="text-align:center;">
                <thead>
                    <tr style="background:#e2e8f0; font-weight:800;">
                        <th>الوصلة</th>
                        <th>رقم العيب</th>
                        <th>نوع العيب</th>
                        <th>الموقع</th>
                        <th>الطول</th>
                        <th>العمق</th>
                        <th>${esc(m.extraLabel)}</th>
                        <th>مقارنة الأكواد الأربعة</th>
                        <th>القرار (${esc(uiState.selectedCode.codeName)})</th>
                    </tr>
                </thead>
                <tbody>
                    $resultsRowsHtml
                </tbody>
            </table>

            <div class="rep-stamp-box">
                <div style="font-size:13px; font-weight:800;">
                    النتيجة النهائية للوصلة (<span class="ltr">${esc(pd.weldId)}</span>) بطريقة <span class="ltr">${m.code}</span> وفق كود <span class="ltr">${esc(uiState.selectedCode.codeName)}</span>:
                </div>
                <div>
                    <span class="$overallBadgeClass" style="font-size:13px; padding:5px 14px;">$overallText</span>
                </div>
            </div>

            <div class="rep-signatures">
                <div class="sig-card">
                    <div><strong>الفاحص المنفذ (Tested By):</strong><br>${esc(pd.inspector)} (<span class="ltr">${esc(pd.qualification)}</span>)</div>
                    <div style="border-top:1px dashed #64748b; padding-top:4px; color:#475569;">التوقيع والختم:</div>
                </div>
                <div class="sig-card">
                    <div><strong>مراجعة ضبط الجودة (QA/QC Review):</strong><br>مهندس ضبط الجودة المعتمد</div>
                    <div style="border-top:1px dashed #64748b; padding-top:4px; color:#475569;">التوقيع والختم:</div>
                </div>
                <div class="sig-card">
                    <div><strong>اعتماد العميل / الطرف الثالث (Client / TPI):</strong><br>مفتش الجهة المالكة / الطرف الثالث</div>
                    <div style="border-top:1px dashed #64748b; padding-top:4px; color:#475569;">التوقيع والختم:</div>
                </div>
            </div>

            <div class="rep-footer-note">
                <span>تقرير فحص لاإتلافي مستقل (<span class="ltr">${m.code}</span>) — صادر عن منظومة الفحص اللاإتلافي المتكاملة للحامات</span>
                <span style="font-weight:800; color:#0f172a;">تطوير: Ali Wardeh</span>
            </div>
        </div>
        """.trimIndent()
    }

    fun generateDocumentHtml(uiState: NdtUiState, batchAllActive: Boolean): String {
        val sheets = if (batchAllActive) {
            uiState.activeSequence.joinToString("\n") { method ->
                buildSingleSheetHtml(uiState, method, isBatchItem = true)
            }
        } else {
            buildSingleSheetHtml(uiState, uiState.activeMethodState, isBatchItem = false)
        }

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
            <meta charset="UTF-8">
            <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body {
                    font-family: sans-serif;
                    color: #0f172a;
                    background: #ffffff;
                    line-height: 1.45;
                    padding: 12px;
                }
                .ltr {
                    direction: ltr;
                    unicode-bidi: isolate;
                    display: inline-block;
                    font-weight: 700;
                }
                .report-sheet {
                    border: 2px solid #0f172a;
                    padding: 14px;
                    background: #ffffff;
                    margin-bottom: 14px;
                    page-break-inside: avoid;
                }
                .batch-page-break {
                    page-break-after: always;
                    break-after: page;
                }
                .batch-page-break:last-child {
                    page-break-after: auto;
                    break-after: auto;
                }
                .rep-header-table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-bottom: 8px;
                }
                .rep-header-table td {
                    border: 1.5px solid #0f172a;
                    padding: 6px 8px;
                    vertical-align: middle;
                }
                .rep-title-main { font-size: 16px; font-weight: 800; text-align: center; color: #0f172a; }
                .rep-title-sub { font-size: 12px; font-weight: 700; text-align: center; color: #1d4ed8; }
                .rep-section-bar {
                    background: #0f172a;
                    color: #ffffff;
                    font-size: 12px;
                    font-weight: 800;
                    padding: 4px 8px;
                    margin-top: 8px;
                    border: 1.5px solid #0f172a;
                    -webkit-print-color-adjust: exact;
                    print-color-adjust: exact;
                }
                .rep-grid-table {
                    width: 100%;
                    border-collapse: collapse;
                    font-size: 11px;
                }
                .rep-grid-table td, .rep-grid-table th {
                    border: 1px solid #1e293b;
                    padding: 5px 6px;
                }
                .rep-grid-table td.lbl {
                    background-color: #f1f5f9;
                    font-weight: 700;
                    width: 18%;
                    -webkit-print-color-adjust: exact;
                    print-color-adjust: exact;
                }
                .badge-acc {
                    display: inline-block;
                    background: #059669;
                    color: #ffffff;
                    padding: 2px 8px;
                    border-radius: 4px;
                    font-weight: 800;
                    font-size: 11px;
                    -webkit-print-color-adjust: exact;
                    print-color-adjust: exact;
                }
                .badge-rej {
                    display: inline-block;
                    background: #dc2626;
                    color: #ffffff;
                    padding: 2px 8px;
                    border-radius: 4px;
                    font-weight: 800;
                    font-size: 11px;
                    -webkit-print-color-adjust: exact;
                    print-color-adjust: exact;
                }
                .rep-stamp-box {
                    margin-top: 10px;
                    padding: 8px 12px;
                    border: 2px solid #0f172a;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    background: #f8fafc;
                    -webkit-print-color-adjust: exact;
                    print-color-adjust: exact;
                }
                .rep-signatures {
                    display: grid;
                    grid-template-columns: repeat(3, 1fr);
                    gap: 8px;
                    margin-top: 10px;
                }
                .sig-card {
                    border: 1px solid #1e293b;
                    padding: 6px 8px;
                    min-height: 68px;
                    font-size: 11px;
                    display: flex;
                    flex-direction: column;
                    justify-content: space-between;
                }
                .rep-footer-note {
                    margin-top: 8px;
                    padding-top: 5px;
                    border-top: 1px solid #cbd5e1;
                    display: flex;
                    justify-content: space-between;
                    font-size: 10px;
                    color: #475569;
                }
            </style>
        </head>
        <body>
            $sheets
        </body>
        </html>
        """.trimIndent()
    }
}
