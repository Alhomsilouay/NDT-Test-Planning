package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcceptanceCode
import com.example.model.EvaluationStatus
import com.example.model.MethodState
import com.example.model.NdtMethodCode
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue600
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.Red200
import com.example.ui.theme.Red50
import com.example.ui.theme.Red600
import com.example.ui.theme.Red700
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600

@Composable
fun NdtTopHeader(
    onBatchPdfClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Navy950, Navy800)),
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(Blue600, Amber500))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "NDT",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                    )
                }

                Column {
                    Text(
                        text = "منظومة الفحص اللاإتلافي للحامات",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "VT • PT • MT • UT • RT | تطوير: Ali Wardeh",
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber100,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onBatchPdfClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("batch_pdf_header_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = "تصدير جميع التقارير PDF",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PDF الكل",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(Amber500),
    )
}

@Composable
fun AcceptanceCodeBar(
    selectedCode: AcceptanceCode,
    onSelectCode: (AcceptanceCode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        ) {
            Text(
                text = "الكود القياسي المرجعي للتقييم:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AcceptanceCode.entries.forEach { code ->
                    val isSelected = code == selectedCode
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCode(code) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("code_pill_${code.name}"),
                        label = {
                            Text(
                                text = "${code.codeName} (${code.subtitleAr})",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else {
                            null
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Navy900,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Amber500,
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveMethodsSequenceBar(
    activeSequence: List<MethodState>,
    removedSequence: List<MethodState>,
    activeMethod: NdtMethodCode,
    methodStatusProvider: (NdtMethodCode) -> EvaluationStatus,
    onSelectMethod: (NdtMethodCode) -> Unit,
    onRemoveMethod: (NdtMethodCode) -> Unit,
    onRestoreMethod: (NdtMethodCode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            activeSequence.forEach { state ->
                val isSelected = state.code == activeMethod
                val status = methodStatusProvider(state.code)
                val borderColor = if (isSelected) Blue600 else Slate200
                val bgColor = if (isSelected) Blue50 else MaterialTheme.colorScheme.surface

                Surface(
                    modifier = Modifier
                        .width(168.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectMethod(state.code) }
                        .testTag("method_card_${state.code.code}"),
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    tonalElevation = if (isSelected) 3.dp else 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) Blue600 else Navy900)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = state.code.code,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }

                            val pillBg = if (status == EvaluationStatus.ACCEPT) Emerald50 else Red50
                            val pillFg = if (status == EvaluationStatus.ACCEPT) Emerald700 else Red700
                            val pillBorder = if (status == EvaluationStatus.ACCEPT) Emerald200 else Red200

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(pillBg)
                                    .border(1.dp, pillBorder, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = status.name,
                                    color = pillFg,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }

                        Text(
                            text = state.code.nameAr,
                            style = MaterialTheme.typography.titleSmall,
                            color = Navy900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "العيوب: ${state.defects.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600,
                                fontWeight = FontWeight.Bold,
                            )

                            IconButton(
                                onClick = { onRemoveMethod(state.code) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("remove_method_${state.code.code}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إزالة ${state.code.code} من التسلسل",
                                    tint = Red600,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = removedSequence.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Amber50,
                border = BorderStroke(1.dp, Amber500),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "طرق محذوفة من التسلسل — اضغط للاستعادة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Amber600,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        removedSequence.forEach { removed ->
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onRestoreMethod(removed.code) }
                                    .testTag("restore_method_${removed.code.code}"),
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(1.5.dp, Amber600),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = Amber600,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "استعادة ${removed.code.code} (${removed.code.nameAr})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Navy900,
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
