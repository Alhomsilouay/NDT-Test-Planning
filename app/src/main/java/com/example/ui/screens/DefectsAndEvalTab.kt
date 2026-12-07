package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcceptanceCode
import com.example.model.CodeEvaluator
import com.example.model.EvaluationResult
import com.example.model.EvaluationStatus
import com.example.model.MethodState
import com.example.ui.theme.Blue600
import com.example.ui.theme.Blue700
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Red200
import com.example.ui.theme.Red50
import com.example.ui.theme.Red600
import com.example.ui.theme.Red700
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.viewmodel.DraftDefectInput

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DefectsAndEvalTab(
    methodState: MethodState,
    selectedCode: AcceptanceCode,
    thicknessMm: Double,
    draftDefect: DraftDefectInput,
    liveFourCodePreview: Map<AcceptanceCode, EvaluationResult>,
    onUpdateDraft: ((DraftDefectInput) -> DraftDefectInput) -> Unit,
    onAddDefect: () -> Unit,
    onRemoveDefect: (Int) -> Unit,
    onClearDefects: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val defectTypes = remember(methodState.code) { methodState.code.defectTypes() }
    var typeExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Defect Input + Live 4-Code Comparison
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
                        imageVector = Icons.Filled.Assessment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "تسجيل العيوب وتقييم الأكواد الأربعة (${methodState.code.code})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "النتائج مستقلة تماماً لكل طريقة فحص",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftDefect.id,
                        onValueChange = { v -> onUpdateDraft { it.copy(id = v) } },
                        label = { Text("رقم العيب (ID)") },
                        modifier = Modifier.weight(0.8f).testTag("draft_defect_id"),
                        singleLine = true,
                    )

                    ExposedDropdownMenuBox(
                        expanded = typeExpanded,
                        onExpandedChange = { typeExpanded = it },
                        modifier = Modifier.weight(1.4f),
                    ) {
                        val currentLabel = defectTypes.find { it.value == draftDefect.type }?.labelAr ?: draftDefect.type
                        OutlinedTextField(
                            value = currentLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("نوع العيب") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("draft_defect_type"),
                            singleLine = true,
                        )
                        ExposedDropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false },
                        ) {
                            defectTypes.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.labelAr) },
                                    onClick = {
                                        onUpdateDraft { it.copy(type = option.value) }
                                        typeExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = draftDefect.loc,
                    onValueChange = { v -> onUpdateDraft { it.copy(loc = v) } },
                    label = { Text("الموقع (Location / Datum)") },
                    modifier = Modifier.fillMaxWidth().testTag("draft_defect_loc"),
                    singleLine = true,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftDefect.len,
                        onValueChange = { v -> onUpdateDraft { it.copy(len = v) } },
                        label = { Text("الطول (mm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("draft_defect_len"),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = draftDefect.depth,
                        onValueChange = { v -> onUpdateDraft { it.copy(depth = v) } },
                        label = { Text("العمق (mm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("draft_defect_depth"),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = draftDefect.extra,
                        onValueChange = { v -> onUpdateDraft { it.copy(extra = v) } },
                        label = { Text(methodState.code.extraLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f).testTag("draft_defect_extra"),
                        singleLine = true,
                    )
                }

                // Live 4-code comparison box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate300),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "المقارنة الفورية للعيب المدخل عبر الأكواد الأربعة:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Navy900,
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = 2,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AcceptanceCode.entries.forEach { code ->
                                val res = liveFourCodePreview[code]
                                val isAccepted = res?.status == EvaluationStatus.ACCEPT
                                val isSelected = code == selectedCode
                                val bg = if (isAccepted) Emerald50 else Red50
                                val fg = if (isAccepted) Emerald700 else Red700
                                val borderCol = if (isSelected) Blue700 else if (isAccepted) Emerald200 else Red200

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("live_eval_${code.name}"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = bg,
                                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderCol),
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = code.codeName,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Navy900,
                                        )
                                        Text(
                                            text = if (isAccepted) "✔ مقبول ACCEPT" else "✖ مرفوض REJECT",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = fg,
                                        )
                                        Text(
                                            text = res?.reason ?: "",
                                            fontSize = 10.sp,
                                            color = Slate600,
                                            lineHeight = 14.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onAddDefect,
                        modifier = Modifier
                            .weight(1.3f)
                            .minimumInteractiveComponentSize()
                            .testTag("add_defect_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إضافة العيب للسجل", style = MaterialTheme.typography.labelMedium)
                    }

                    OutlinedButton(
                        onClick = onClearDefects,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("clear_defects_button"),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مسح الكل", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 2. Recorded Defects List
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "سجل العيوب المسجلة (${methodState.code.code}) — ${methodState.defects.size}",
                    style = MaterialTheme.typography.titleMedium,
                )

                if (methodState.defects.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = Emerald50,
                        border = BorderStroke(1.dp, Emerald200),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "مقبول بالكامل",
                                tint = Emerald600,
                            )
                            Text(
                                text = "لا توجد عيوب مسجلة — الوصلة مقبولة بالكامل (No Recordable Indications - ACCEPT)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Emerald700,
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                } else {
                    methodState.defects.forEachIndexed { index, defect ->
                        val eval = CodeEvaluator.evaluateDefectAgainstCode(
                            methodState.code,
                            defect,
                            selectedCode,
                            thicknessMm,
                        )
                        val isAcc = eval.status == EvaluationStatus.ACCEPT

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("defect_row_${defect.id}"),
                            shape = RoundedCornerShape(10.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, Slate300),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = defect.id,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Navy900,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isAcc) Emerald600 else Red600)
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = eval.status.name,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                        Text(
                                            text = defect.type,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }

                                    Text(
                                        text = "الموقع: ${defect.loc} | الطول: ${defect.len} mm | العمق: ${defect.depth} mm | القيمة: ${defect.extra}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate600,
                                    )
                                    Text(
                                        text = "${selectedCode.codeName}: ${eval.reason}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAcc) Emerald700 else Red700,
                                    )
                                }

                                IconButton(
                                    onClick = { onRemoveDefect(index) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_defect_${defect.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "حذف العيب ${defect.id}",
                                        tint = Red600,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
