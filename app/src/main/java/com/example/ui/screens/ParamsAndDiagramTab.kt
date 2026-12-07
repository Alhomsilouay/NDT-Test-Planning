package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AcceptanceCode
import com.example.model.MethodState
import com.example.model.MtParams
import com.example.model.NdtMethodCode
import com.example.model.PtParams
import com.example.model.RtParams
import com.example.model.UtParams
import com.example.model.VtParams
import com.example.ui.components.NdtBlueprintDiagramCard
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParamsAndDiagramTab(
    methodState: MethodState,
    thicknessMm: Double,
    selectedCode: AcceptanceCode,
    onUpdateVt: ((VtParams) -> VtParams) -> Unit,
    onUpdatePt: ((PtParams) -> PtParams) -> Unit,
    onUpdateMt: ((MtParams) -> MtParams) -> Unit,
    onUpdateUt: ((UtParams) -> UtParams) -> Unit,
    onUpdateRt: ((RtParams) -> RtParams) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Interactive Engineering Blueprint Diagram Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "المخطط الهندسي التفاعلي: ${methodState.code.nameAr} (${methodState.code.code})",
                    style = MaterialTheme.typography.titleMedium,
                )
                NdtBlueprintDiagramCard(
                    methodState = methodState,
                    thicknessMm = thicknessMm,
                    acceptanceCode = selectedCode,
                )
            }
        }

        // Method-Specific Parameters Editor Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "معاملات الفحص والمعدات: ${methodState.code.nameAr}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                when (methodState.code) {
                    NdtMethodCode.VT -> {
                        val p = methodState.params as VtParams
                        ParamField("شدة الإضاءة (Lighting ≥ 1000 Lux)", p.lighting) { v -> onUpdateVt { it.copy(lighting = v) } }
                        ParamField("زاوية ومسافة الرؤية (Viewing Angle/Dist)", p.viewingAngle) { v -> onUpdateVt { it.copy(viewingAngle = v) } }
                        ParamField("حالة السطح (Surface Condition)", p.surfaceCond) { v -> onUpdateVt { it.copy(surfaceCond = v) } }
                        ParamField("أدوات القياس (Weld Gauges)", p.weldGauge) { v -> onUpdateVt { it.copy(weldGauge = v) } }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ParamField("ارتفاع التاج المقاس", p.reinforcement, Modifier.weight(1f)) { v -> onUpdateVt { it.copy(reinforcement = v) } }
                            ParamField("أقصى تآكل جانبي", p.undercutMax, Modifier.weight(1f)) { v -> onUpdateVt { it.copy(undercutMax = v) } }
                        }
                    }

                    NdtMethodCode.PT -> {
                        val p = methodState.params as PtParams
                        ParamField("نوع المتغلغل (Penetrant Type)", p.penetrantType) { v -> onUpdatePt { it.copy(penetrantType = v) } }
                        ParamField("المزيل / المنظف (Cleaner / Remover)", p.cleaner) { v -> onUpdatePt { it.copy(cleaner = v) } }
                        ParamField("المظهر (Developer Form)", p.developer) { v -> onUpdatePt { it.copy(developer = v) } }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ParamField("زمن التغلغل (Dwell Time)", p.dwellTime, Modifier.weight(1f)) { v -> onUpdatePt { it.copy(dwellTime = v) } }
                            ParamField("زمن التظهير (Dev Time)", p.devTime, Modifier.weight(1f)) { v -> onUpdatePt { it.copy(devTime = v) } }
                        }
                        ParamField("درجة حرارة السطح (Surface Temp.)", p.surfaceTemp) { v -> onUpdatePt { it.copy(surfaceTemp = v) } }
                    }

                    NdtMethodCode.MT -> {
                        val p = methodState.params as MtParams
                        ParamField("تقنية المغنطة (Magnetization Technique)", p.technique) { v -> onUpdateMt { it.copy(technique = v) } }
                        ParamField("نوع الجزيئات (Magnetic Particles)", p.particleType) { v -> onUpdateMt { it.copy(particleType = v) } }
                        ParamField("اختبار قوة الرفع (Lifting Power)", p.liftingPower) { v -> onUpdateMt { it.copy(liftingPower = v) } }
                        ParamField("اتجاه المجال (Field Orientation)", p.fieldOrientation) { v -> onUpdateMt { it.copy(fieldOrientation = v) } }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ParamField("المسافة بين القطبين", p.poleSpacing, Modifier.weight(1f)) { v -> onUpdateMt { it.copy(poleSpacing = v) } }
                            ParamField("حرارة السطح", p.surfaceTemp, Modifier.weight(1f)) { v -> onUpdateMt { it.copy(surfaceTemp = v) } }
                        }
                    }

                    NdtMethodCode.UT -> {
                        val p = methodState.params as UtParams
                        var angleExpanded by remember { mutableStateOf(false) }

                        ParamField("جهاز الفحص (UT Flaw Detector)", p.equipment) { v -> onUpdateUt { it.copy(equipment = v) } }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = angleExpanded,
                                onExpandedChange = { angleExpanded = it },
                                modifier = Modifier.weight(1f),
                            ) {
                                OutlinedTextField(
                                    value = "${p.probeAngle}° Shear Wave",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("زاوية المجس") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = angleExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .testTag("ut_probe_angle_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = angleExpanded,
                                    onDismissRequest = { angleExpanded = false },
                                ) {
                                    listOf("45", "60", "70").forEach { angle ->
                                        DropdownMenuItem(
                                            text = { Text("$angle° Shear Wave") },
                                            onClick = {
                                                onUpdateUt { it.copy(probeAngle = angle) }
                                                angleExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = p.refGain,
                                onValueChange = { v -> onUpdateUt { it.copy(refGain = v) } },
                                label = { Text("Ref Gain (dB)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                            )
                        }

                        ParamField("التردد والمقاس (Frequency & Crystal)", p.frequency) { v -> onUpdateUt { it.copy(frequency = v) } }
                        ParamField("كتلة المعايرة (Calibration Block)", p.calBlock) { v -> onUpdateUt { it.copy(calBlock = v) } }
                        ParamField("حساسية المسح والتوصيل (Scan & Couplant)", p.scanGain) { v -> onUpdateUt { it.copy(scanGain = v) } }

                        Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "إزاحة المجس للمحاكاة (Probe Offset)",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Text(
                                    text = "${p.probeOffset.roundToInt()} mm",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Slider(
                                value = p.probeOffset,
                                onValueChange = { v -> onUpdateUt { it.copy(probeOffset = v) } },
                                valueRange = 8f..85f,
                                modifier = Modifier.testTag("ut_probe_offset_slider"),
                            )
                        }
                    }

                    NdtMethodCode.RT -> {
                        val p = methodState.params as RtParams
                        ParamField("مصدر الإشعاع (Radiation Source)", p.sourceType) { v -> onUpdateRt { it.copy(sourceType = v) } }
                        ParamField("نوع الفيلم / الكاشف (Film / Class)", p.filmType) { v -> onUpdateRt { it.copy(filmType = v) } }
                        ParamField("مؤشر جودة الصورة (IQI Type & Sensitivity)", p.iqiType) { v -> onUpdateRt { it.copy(iqiType = v) } }
                        ParamField("مسافة المصدر للفيلم (SFD)", p.sfd) { v -> onUpdateRt { it.copy(sfd = v) } }
                        ParamField("الكثافة الضوئية (Optical Density)", p.opticalDensity) { v -> onUpdateRt { it.copy(opticalDensity = v) } }
                        ParamField("عدم الوضوح الهندسي (Ug)", p.ugValue) { v -> onUpdateRt { it.copy(ugValue = v) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParamField(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
    )
}
