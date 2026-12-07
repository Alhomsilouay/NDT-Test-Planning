package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcceptanceCode
import com.example.model.CodeEvaluator
import com.example.model.MethodState
import com.example.model.NdtMethodCode
import com.example.model.RtParams
import com.example.model.UtParams
import com.example.model.VtParams
import com.example.ui.theme.Amber500
import com.example.ui.theme.Blue600
import com.example.ui.theme.Blue700
import com.example.ui.theme.Cyan300
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy950
import com.example.ui.theme.Red600
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import java.util.Locale
import kotlin.math.max

@Composable
fun NdtBlueprintDiagramCard(
    methodState: MethodState,
    thicknessMm: Double,
    acceptanceCode: AcceptanceCode,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Navy950)
            .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
            ) {
                val w = size.width
                val h = size.height
                val sx = w / 520f
                val sy = h / 175f

                when (methodState.code) {
                    NdtMethodCode.VT -> {
                        val p = methodState.params as VtParams
                        // Base Plate
                        drawRect(
                            color = Navy800,
                            topLeft = Offset(20f * sx, 65f * sy),
                            size = Size(480f * sx, 65f * sy),
                        )
                        drawRect(
                            color = Slate500,
                            topLeft = Offset(20f * sx, 65f * sy),
                            size = Size(480f * sx, 65f * sy),
                            style = Stroke(width = 1.5f * sx),
                        )
                        // V-Weld Metal
                        val weldPath = Path().apply {
                            moveTo(215f * sx, 65f * sy)
                            lineTo(305f * sx, 65f * sy)
                            lineTo(272f * sx, 130f * sy)
                            lineTo(248f * sx, 130f * sy)
                            close()
                        }
                        drawPath(weldPath, color = Slate700)
                        drawPath(weldPath, color = Slate300, style = Stroke(1.5f * sx))

                        // Reinforcement Crown
                        val crownPath = Path().apply {
                            moveTo(215f * sx, 65f * sy)
                            quadraticTo(260f * sx, 40f * sy, 305f * sx, 65f * sy)
                        }
                        drawPath(crownPath, color = Cyan300, style = Stroke(width = 2.5f * sx))

                        // Undercut Groove Highlight
                        val ucPath = Path().apply {
                            moveTo(202f * sx, 65f * sy)
                            quadraticTo(209f * sx, 76f * sy, 215f * sx, 65f * sy)
                        }
                        drawPath(ucPath, color = Red600, style = Stroke(width = 3f * sx))

                        // Dashed Reference Line
                        drawLine(
                            color = Amber500,
                            start = Offset(260f * sx, 52f * sy),
                            end = Offset(345f * sx, 52f * sy),
                            strokeWidth = 1.8f * sx,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                        )

                        val reinfRes = textMeasurer.measure(
                            "Crown: ${p.reinforcement}",
                            TextStyle(color = Amber500, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(reinfRes, topLeft = Offset(348f * sx, 40f * sy))

                        val ucLabel = textMeasurer.measure(
                            "Undercut Check",
                            TextStyle(color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(ucLabel, topLeft = Offset(78f * sx, 38f * sy))

                        val caption = textMeasurer.measure(
                            "VT Weld Profile & Gauge Check",
                            TextStyle(color = Cyan300, fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                        )
                        drawText(caption, topLeft = Offset((w - caption.size.width) / 2f, 144f * sy))
                    }

                    NdtMethodCode.PT -> {
                        // Base Metal
                        drawRect(
                            color = Navy800,
                            topLeft = Offset(30f * sx, 75f * sy),
                            size = Size(460f * sx, 65f * sy),
                        )
                        drawRect(
                            color = Slate500,
                            topLeft = Offset(30f * sx, 75f * sy),
                            size = Size(460f * sx, 65f * sy),
                            style = Stroke(1.5f * sx),
                        )
                        // White Developer Film
                        drawRect(
                            color = Color(0xFFF8FAFC),
                            topLeft = Offset(30f * sx, 68f * sy),
                            size = Size(460f * sx, 7f * sy),
                        )
                        // Surface Crack filled with Red Penetrant
                        val crack = Path().apply {
                            moveTo(260f * sx, 75f * sy)
                            lineTo(252f * sx, 112f * sy)
                            lineTo(266f * sx, 112f * sy)
                            close()
                        }
                        drawPath(crack, color = Red600)
                        // Bleed-out Oval
                        drawOval(
                            color = Color(0xFFEF4444).copy(alpha = 0.9f),
                            topLeft = Offset(234f * sx, 60f * sy),
                            size = Size(52f * sx, 15f * sy),
                        )
                        val bleedLabel = textMeasurer.measure(
                            "Red Penetrant Bleed-out over Developer",
                            TextStyle(color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(bleedLabel, topLeft = Offset((w - bleedLabel.size.width) / 2f, 26f * sy))

                        val capLabel = textMeasurer.measure(
                            "PT Capillary Action (Surface-Breaking Defect)",
                            TextStyle(color = Slate300, fontSize = 11.sp),
                        )
                        drawText(capLabel, topLeft = Offset((w - capLabel.size.width) / 2f, 148f * sy))
                    }

                    NdtMethodCode.MT -> {
                        // Plate
                        drawRect(
                            color = Navy800,
                            topLeft = Offset(30f * sx, 85f * sy),
                            size = Size(460f * sx, 55f * sy),
                        )
                        drawRect(
                            color = Slate500,
                            topLeft = Offset(30f * sx, 85f * sy),
                            size = Size(460f * sx, 55f * sy),
                            style = Stroke(1.5f * sx),
                        )
                        // Electromagnetic Yoke
                        drawRect(
                            color = Blue600,
                            topLeft = Offset(115f * sx, 30f * sy),
                            size = Size(26f * sx, 55f * sy),
                        )
                        drawRect(
                            color = Blue600,
                            topLeft = Offset(379f * sx, 30f * sy),
                            size = Size(26f * sx, 55f * sy),
                        )
                        drawRoundRect(
                            color = Blue700,
                            topLeft = Offset(115f * sx, 18f * sy),
                            size = Size(290f * sx, 15f * sy),
                            cornerRadius = CornerRadius(4f * sx, 4f * sy),
                        )
                        val nText = textMeasurer.measure("N", TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                        val sText = textMeasurer.measure("S", TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                        drawText(nText, topLeft = Offset(123f * sx, 50f * sy))
                        drawText(sText, topLeft = Offset(387f * sx, 50f * sy))

                        // Magnetic Flux Lines
                        drawLine(
                            color = Cyan300,
                            start = Offset(141f * sx, 105f * sy),
                            end = Offset(252f * sx, 105f * sy),
                            strokeWidth = 2.2f * sx,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
                        )
                        drawLine(
                            color = Cyan300,
                            start = Offset(268f * sx, 105f * sy),
                            end = Offset(379f * sx, 105f * sy),
                            strokeWidth = 2.2f * sx,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
                        )
                        // Crack & Flux Leakage
                        drawLine(
                            color = Red600,
                            start = Offset(260f * sx, 85f * sy),
                            end = Offset(260f * sx, 118f * sy),
                            strokeWidth = 3.5f * sx,
                        )
                        val leakPath = Path().apply {
                            moveTo(246f * sx, 85f * sy)
                            quadraticTo(260f * sx, 60f * sy, 274f * sx, 85f * sy)
                        }
                        drawPath(leakPath, color = Amber500, style = Stroke(width = 2.8f * sx))

                        val leakLabel = textMeasurer.measure(
                            "Magnetic Flux Leakage",
                            TextStyle(color = Amber500, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(leakLabel, topLeft = Offset((w - leakLabel.size.width) / 2f, 42f * sy))

                        val cap = textMeasurer.measure(
                            "MT Yoke Longitudinal & Transverse Magnetization",
                            TextStyle(color = Slate300, fontSize = 11.sp),
                        )
                        drawText(cap, topLeft = Offset((w - cap.size.width) / 2f, 148f * sy))
                    }

                    NdtMethodCode.UT -> {
                        val p = methodState.params as UtParams
                        val angle = p.probeAngle.toDoubleOrNull() ?: 60.0
                        val offset = p.probeOffset.toDouble()
                        val geom = CodeEvaluator.calculateUtGeometry(thicknessMm, angle)
                        val scale = 2.6f
                        val weldCL = 290f
                        val probeX = max(55.0, weldCL - offset * scale).toFloat()
                        val leg1X = (probeX + geom.halfSkipMm * scale).toFloat()
                        val leg2X = (leg1X + geom.halfSkipMm * scale).toFloat()

                        // Plate
                        drawRect(
                            color = Navy800,
                            topLeft = Offset(30f * sx, 55f * sy),
                            size = Size(460f * sx, 75f * sy),
                        )
                        drawRect(
                            color = Slate500,
                            topLeft = Offset(30f * sx, 55f * sy),
                            size = Size(460f * sx, 75f * sy),
                            style = Stroke(1.5f * sx),
                        )
                        // Center Line
                        drawLine(
                            color = Cyan300,
                            start = Offset(weldCL * sx, 28f * sy),
                            end = Offset(weldCL * sx, 144f * sy),
                            strokeWidth = 1.5f * sx,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)),
                        )
                        // Weld Bevel
                        val bevel = Path().apply {
                            moveTo((weldCL - 26f) * sx, 55f * sy)
                            lineTo((weldCL + 26f) * sx, 55f * sy)
                            lineTo((weldCL + 10f) * sx, 130f * sy)
                            lineTo((weldCL - 10f) * sx, 130f * sy)
                            close()
                        }
                        drawPath(bevel, color = Slate700)
                        drawPath(bevel, color = Slate300, style = Stroke(1.5f * sx))

                        // Ultrasonic Ray Bounce (1st & 2nd Leg)
                        val beam = Path().apply {
                            moveTo(probeX * sx, 55f * sy)
                            lineTo(leg1X.coerceAtMost(485f) * sx, 130f * sy)
                            lineTo(leg2X.coerceAtMost(490f) * sx, 55f * sy)
                        }
                        drawPath(beam, color = Amber500, style = Stroke(width = 2.8f * sx))

                        // Probe Wedge
                        drawRoundRect(
                            color = Blue600,
                            topLeft = Offset((probeX - 18f) * sx, 34f * sy),
                            size = Size(36f * sx, 21f * sy),
                            cornerRadius = CornerRadius(4f * sx, 4f * sy),
                        )
                        val degLabel = textMeasurer.measure(
                            "${angle.toInt()}°",
                            TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(degLabel, topLeft = Offset((probeX - 10f) * sx, 36f * sy))

                        val skipText = String.format(
                            Locale.US,
                            "Half Skip: %.1f mm | Full Skip: %.1f mm | 1-Leg Path: %.1f mm",
                            geom.halfSkipMm,
                            geom.fullSkipMm,
                            geom.soundPathLeg1Mm,
                        )
                        val skipMeasure = textMeasurer.measure(
                            skipText,
                            TextStyle(color = Color(0xFFFDE68A), fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(skipMeasure, topLeft = Offset((w - skipMeasure.size.width) / 2f, 148f * sy))
                    }

                    NdtMethodCode.RT -> {
                        val p = methodState.params as RtParams
                        val srcShort = p.sourceType.split(" ").firstOrNull() ?: "Ir-192"
                        val filmShort = p.filmType.split("(").firstOrNull()?.trim() ?: p.filmType

                        // Radiation Cone
                        val cone = Path().apply {
                            moveTo(260f * sx, 28f * sy)
                            lineTo(175f * sx, 125f * sy)
                            lineTo(345f * sx, 125f * sy)
                            close()
                        }
                        drawPath(cone, color = Amber500.copy(alpha = 0.14f))
                        drawPath(
                            cone,
                            color = Amber500,
                            style = Stroke(1.5f * sx, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
                        )
                        // Source Circle
                        drawCircle(
                            color = Amber500,
                            radius = 9f * sx,
                            center = Offset(260f * sx, 24f * sy),
                        )
                        val srcLabel = textMeasurer.measure(
                            "Source: $srcShort",
                            TextStyle(color = Amber500, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(srcLabel, topLeft = Offset(276f * sx, 16f * sy))

                        // Pipe Wall & Weld
                        drawRect(
                            color = Slate700,
                            topLeft = Offset(130f * sx, 92f * sy),
                            size = Size(260f * sx, 24f * sy),
                        )
                        drawRect(
                            color = Slate300,
                            topLeft = Offset(130f * sx, 92f * sy),
                            size = Size(260f * sx, 24f * sy),
                            style = Stroke(1.5f * sx),
                        )
                        val weld = Path().apply {
                            moveTo(242f * sx, 92f * sy)
                            lineTo(278f * sx, 92f * sy)
                            lineTo(270f * sx, 116f * sy)
                            lineTo(250f * sx, 116f * sy)
                            close()
                        }
                        drawPath(weld, color = Slate500)
                        drawPath(weld, color = Slate300, style = Stroke(1.2f * sx))

                        // IQI Indicator
                        drawRect(
                            color = Cyan300,
                            topLeft = Offset(210f * sx, 85f * sy),
                            size = Size(22f * sx, 6f * sy),
                        )
                        val iqiLabel = textMeasurer.measure(
                            "IQI",
                            TextStyle(color = Cyan300, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(iqiLabel, topLeft = Offset(184f * sx, 80f * sy))

                        // Film Strip
                        drawRect(
                            color = Emerald600,
                            topLeft = Offset(155f * sx, 123f * sy),
                            size = Size(210f * sx, 7f * sy),
                        )
                        val filmCaption = textMeasurer.measure(
                            "$filmShort | SFD: ${p.sfd}",
                            TextStyle(color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        )
                        drawText(filmCaption, topLeft = Offset((w - filmCaption.size.width) / 2f, 146f * sy))
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "إجراء الفحص: ${methodState.code.procedure}",
                style = MaterialTheme.typography.bodySmall,
                color = Slate300,
            )
            Text(
                text = "الكود المعتمد: ${acceptanceCode.codeName}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFDE68A),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
