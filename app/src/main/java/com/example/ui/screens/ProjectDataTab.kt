package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.JOINT_TYPE_OPTIONS
import com.example.model.ProjectWeldData
import com.example.model.QUALIFICATION_OPTIONS
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDataTab(
    projectData: ProjectWeldData,
    onUpdate: ((ProjectWeldData) -> ProjectWeldData) -> Unit,
    modifier: Modifier = Modifier,
) {
    var jointMenuExpanded by remember { mutableStateOf(false) }
    var qualMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onUpdate { it.copy(date = fmt.format(Date(millis))) }
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("إلغاء")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Engineering,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                    Text(
                        text = "البيانات الأساسية للمشروع والوصلة الملحومة",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "تُدرج تلقائياً في كافة التقارير المنفصلة والمجمعة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = projectData.client,
                onValueChange = { v -> onUpdate { it.copy(client = v) } },
                label = { Text("اسم العميل (Client)") },
                modifier = Modifier.fillMaxWidth().testTag("input_client"),
                singleLine = true,
            )

            OutlinedTextField(
                value = projectData.project,
                onValueChange = { v -> onUpdate { it.copy(project = v) } },
                label = { Text("اسم المشروع (Project Name)") },
                modifier = Modifier.fillMaxWidth().testTag("input_project"),
                singleLine = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = projectData.reportNo,
                    onValueChange = { v -> onUpdate { it.copy(reportNo = v) } },
                    label = { Text("رقم التقرير الأساسي") },
                    modifier = Modifier.weight(1f).testTag("input_report_no"),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = projectData.weldId,
                    onValueChange = { v -> onUpdate { it.copy(weldId = v) } },
                    label = { Text("رقم الوصلة (Weld ID)") },
                    modifier = Modifier.weight(1f).testTag("input_weld_id"),
                    singleLine = true,
                )
            }

            ExposedDropdownMenuBox(
                expanded = jointMenuExpanded,
                onExpandedChange = { jointMenuExpanded = it },
            ) {
                val currentJointLabel = JOINT_TYPE_OPTIONS.find { it.value == projectData.jointType }?.labelAr
                    ?: projectData.jointType
                OutlinedTextField(
                    value = currentJointLabel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("نوع الوصلة (Joint Type)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jointMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("dropdown_joint_type"),
                )
                ExposedDropdownMenu(
                    expanded = jointMenuExpanded,
                    onDismissRequest = { jointMenuExpanded = false },
                ) {
                    JOINT_TYPE_OPTIONS.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.labelAr) },
                            onClick = {
                                onUpdate { it.copy(jointType = option.value) }
                                jointMenuExpanded = false
                            },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = projectData.material,
                    onValueChange = { v -> onUpdate { it.copy(material = v) } },
                    label = { Text("المادة (Material Grade)") },
                    modifier = Modifier.weight(1.4f).testTag("input_material"),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = projectData.thickness,
                    onValueChange = { v -> onUpdate { it.copy(thickness = v) } },
                    label = { Text("السماكة (mm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.8f).testTag("input_thickness"),
                    singleLine = true,
                )
            }

            OutlinedTextField(
                value = projectData.inspector,
                onValueChange = { v -> onUpdate { it.copy(inspector = v) } },
                label = { Text("اسم الفاحص (Inspector Name)") },
                modifier = Modifier.fillMaxWidth().testTag("input_inspector"),
                singleLine = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExposedDropdownMenuBox(
                    expanded = qualMenuExpanded,
                    onExpandedChange = { qualMenuExpanded = it },
                    modifier = Modifier.weight(1.2f),
                ) {
                    OutlinedTextField(
                        value = projectData.qualification,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("مستوى التأهيل") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = qualMenuExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .testTag("dropdown_qualification"),
                    )
                    ExposedDropdownMenu(
                        expanded = qualMenuExpanded,
                        onDismissRequest = { qualMenuExpanded = false },
                    ) {
                        QUALIFICATION_OPTIONS.forEach { q ->
                            DropdownMenuItem(
                                text = { Text(q) },
                                onClick = {
                                    onUpdate { it.copy(qualification = q) }
                                    qualMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = projectData.date,
                    onValueChange = { v -> onUpdate { it.copy(date = v) } },
                    label = { Text("تاريخ الفحص") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = "اختر التاريخ",
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("input_date"),
                    singleLine = true,
                )
            }
        }
    }
}
