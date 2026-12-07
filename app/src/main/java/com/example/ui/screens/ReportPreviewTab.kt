package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.NdtBlueprintDiagramCard
import com.example.ui.theme.Amber600
import com.example.ui.theme.Blue100
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Red600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.viewmodel.NdtUiState

@Composable
fun ReportPreviewTab(
    uiState: NdtUiState,
    onExportSinglePdf: () -> Unit,
    onExportBatchPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeState = uiState.activeMethodState
    val m = activeState.code
    val pd = uiState.projectData
    val overallStatus = uiState.methodStatus(m)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Export Action Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, Blue100),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(Blue50, Color.White)))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "معاينة التقرير الهندسي المستقل: ${m.nameAr} (${m.code})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Navy900,
                )
                Text(
                    text = "تصدير هذا التقرير بمفرده أو إصدار كافة التقارير النشطة (${uiState.activeSequence.size}) في التسلسل دفعة واحدة بصيغة PDF",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onExportSinglePdf,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_single_pdf_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber600),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تقرير ${m.code} (PDF)", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                        onClick = onExportBatchPdf,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_batch_pdf_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("الكل (${uiState.activeSequence.size}) PDF", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Standard Engineering Report Sheet
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Navy900, RoundedCornerShape(6.dp)),
            shape = RoundedCornerShape(6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Report Header Block
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.5.dp, Navy900),
                    color = Slate50,
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${m.code} REPORT",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Navy900,
                            )
                            Text(
                                text = "تطوير: Ali Wardeh",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate600,
                            )
                        }
                        Text(
                            text = "تقرير ${m.nameAr} للحامات",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy900,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "${m.nameEn.uppercase()} EXAMINATION REPORT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Blue700,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HorizontalDivider(color = Slate300, modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("التقرير: ${pd.reportNo}-${m.code}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("التاريخ: ${pd.date}", fontSize = 11.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("الكود: ${uiState.selectedCode.codeName}", fontSize = 11.sp, color = Blue700, fontWeight = FontWeight.Bold)
                            Text("الإجراء: ${m.procedure}", fontSize = 11.sp)
                        }
                    }
                }

                // Section 1: Project & Weld Identification
                ReportSectionHeader("1. بيانات المشروع والوصلة الملحومة (PROJECT & WELD ID)")
                ReportKeyValueGrid(
                    listOf(
                        "العميل" to pd.client,
                        "المشروع" to pd.project,
                        "رقم الوصلة" to pd.weldId,
                        "نوع الوصلة" to pd.jointType,
                        "المادة" to pd.material,
                        "السماكة" to "${pd.thickness} mm",
                    ),
                )

                // Section 2: Method Parameters
                ReportSectionHeader("2. معاملات الفحص والمعدات (${m.code} PARAMETERS)")
                ReportKeyValueGrid(methodParamRows(activeState))

                // Section 3: Reference Sketch
                ReportSectionHeader("3. المخطط الهندسي المرجعي (${m.code} REFERENCE SKETCH)")
                NdtBlueprintDiagramCard(
                    methodState = activeState,
                    thicknessMm = uiState.thicknessMm,
                    acceptanceCode = uiState.selectedCode,
                )

                // Section 4: Examination Results
                ReportSectionHeader("4. سجل نتائج الفحص وتقييم العيوب (EXAMINATION RESULTS)")
                if (activeState.defects.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Emerald50)
                            .border(1.dp, Emerald600)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = "لم يتم رصد أي عيوب تتجاوز حدود التسجيل — الوصلة مطابقة ومقبولة بالكامل (NO RECORDABLE DEFECTS - ACCEPTED)",
                            color = Emerald700,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Slate200)
                                .border(1.dp, Navy800)
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TableCell("رقم العيب", 70, true)
                            TableCell("النوع", 110, true)
                            TableCell("الموقع", 110, true)
                            TableCell("الطول", 60, true)
                            TableCell("العمق", 60, true)
                            TableCell("القيمة", 65, true)
                            TableCell("مقارنة 4 أكواد", 220, true)
                            TableCell("القرار", 80, true)
                        }
                        activeState.defects.forEach { d ->
                            val evalSel = CodeEvaluator.evaluateDefectAgainstCode(m, d, uiState.selectedCode, uiState.thicknessMm)
                            val eApi = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.API_1104, uiState.thicknessMm).status
                            val eB31 = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.ASME_B31_3, uiState.thicknessMm).status
                            val eViii = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.ASME_VIII_1, uiState.thicknessMm).status
                            val eAws = CodeEvaluator.evaluateDefectAgainstCode(m, d, AcceptanceCode.AWS_D1_1, uiState.thicknessMm).status
                            val comp = "API:${if (eApi == EvaluationStatus.ACCEPT) "ACC" else "REJ"} | B31:${if (eB31 == EvaluationStatus.ACCEPT) "ACC" else "REJ"} | VIII:${if (eViii == EvaluationStatus.ACCEPT) "ACC" else "REJ"} | AWS:${if (eAws == EvaluationStatus.ACCEPT) "ACC" else "REJ"}"

                            Row(
                                modifier = Modifier
                                    .border(1.dp, Slate300)
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TableCell(d.id, 70, false)
                                TableCell(d.type, 110, false)
                                TableCell(d.loc, 110, false)
                                TableCell("${d.len} mm", 60, false)
                                TableCell("${d.depth} mm", 60, false)
                                TableCell("${d.extra}", 65, false)
                                TableCell(comp, 220, false)
                                Box(
                                    modifier = Modifier
                                        .width(80.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (evalSel.status == EvaluationStatus.ACCEPT) Emerald600 else Red600)
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = evalSel.status.name,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Final Decision Stamp Box
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(2.dp, Navy900),
                    color = Slate50,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "النتيجة النهائية (${pd.weldId}) بطريقة ${m.code}:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy900,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (overallStatus == EvaluationStatus.ACCEPT) Emerald600 else Red600)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = if (overallStatus == EvaluationStatus.ACCEPT) "مقبول — ACCEPTED" else "مرفوض — REJECTED",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                // Signatures Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SignatureCard("الفاحص المنفذ", "${pd.inspector}\n(${pd.qualification})", Modifier.weight(1f))
                    SignatureCard("ضبط الجودة", "مهندس QA/QC\nالمعتمد", Modifier.weight(1f))
                    SignatureCard("العميل / TPI", "مفتش الطرف\nالثالث", Modifier.weight(1f))
                }

                HorizontalDivider(color = Slate300)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("تقرير فحص لاإتلافي مستقل (${m.code})", fontSize = 10.sp, color = Slate600)
                    Text("تطوير: Ali Wardeh", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Navy900)
                }
            }
        }
    }
}

@Composable
private fun ReportSectionHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Navy900)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun ReportKeyValueGrid(items: List<Pair<String, String>>) {
    Column(modifier = Modifier.border(1.dp, Navy800)) {
        items.forEachIndexed { index, (k, v) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (index % 2 == 0) Color.White else Slate50),
            ) {
                Text(
                    text = k,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy900,
                    modifier = Modifier
                        .weight(0.38f)
                        .background(Slate100)
                        .padding(6.dp),
                )
                Text(
                    text = v,
                    fontSize = 11.sp,
                    color = Navy900,
                    modifier = Modifier
                        .weight(0.62f)
                        .padding(6.dp),
                )
            }
            if (index < items.lastIndex) HorizontalDivider(color = Slate300)
        }
    }
}

@Composable
private fun TableCell(text: String, widthDp: Int, isHeader: Boolean) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = if (isHeader) FontWeight.ExtraBold else FontWeight.Normal,
        color = Navy900,
        modifier = Modifier.width(widthDp.dp),
    )
}

@Composable
private fun SignatureCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .border(1.dp, Navy800)
            .padding(6.dp)
            .height(74.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Navy900)
            Text(subtitle, fontSize = 9.sp, color = Slate600, lineHeight = 12.sp)
        }
        Text("التوقيع والختم:", fontSize = 9.sp, color = Slate600)
    }
}

private fun methodParamRows(methodState: MethodState): List<Pair<String, String>> = when (methodState.code) {
    NdtMethodCode.VT -> {
        val p = methodState.params as VtParams
        listOf(
            "شدة الإضاءة" to p.lighting,
            "زاوية ومسافة الرؤية" to p.viewingAngle,
            "حالة السطح" to p.surfaceCond,
            "أدوات القياس" to p.weldGauge,
            "ارتفاع التاج" to p.reinforcement,
            "أقصى تآكل جانبي" to p.undercutMax,
        )
    }
    NdtMethodCode.PT -> {
        val p = methodState.params as PtParams
        listOf(
            "نوع المتغلغل" to p.penetrantType,
            "المزيل" to p.cleaner,
            "المظهر" to p.developer,
            "زمن التغلغل" to p.dwellTime,
            "زمن التظهير" to p.devTime,
            "حرارة السطح" to p.surfaceTemp,
        )
    }
    NdtMethodCode.MT -> {
        val p = methodState.params as MtParams
        listOf(
            "تقنية المغنطة" to p.technique,
            "نوع الجزيئات" to p.particleType,
            "قوة الرفع" to p.liftingPower,
            "اتجاه المجال" to p.fieldOrientation,
            "المسافة بين القطبين" to p.poleSpacing,
            "حرارة السطح" to p.surfaceTemp,
        )
    }
    NdtMethodCode.UT -> {
        val p = methodState.params as UtParams
        listOf(
            "جهاز الفحص" to p.equipment,
            "زاوية المجس" to "${p.probeAngle}° Shear Wave",
            "التردد والمقاس" to p.frequency,
            "كتلة المعايرة" to p.calBlock,
            "حساسية المرجع" to "${p.refGain} dB",
            "حساسية المسح والتوصيل" to p.scanGain,
        )
    }
    NdtMethodCode.RT -> {
        val p = methodState.params as RtParams
        listOf(
            "مصدر الإشعاع" to p.sourceType,
            "نوع الفيلم" to p.filmType,
            "مؤشر الجودة IQI" to p.iqiType,
            "مسافة المصدر للفيلم" to p.sfd,
            "الكثافة الضوئية" to p.opticalDensity,
            "عدم الوضوح Ug" to p.ugValue,
        )
    }
}
