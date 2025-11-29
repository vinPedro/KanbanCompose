// Novo arquivo: ColorPicker.kt
package com.example.kanban_compose.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ColorWheel(
    hue: Float,
    saturation: Float,
    onColorChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val radius = 100f // Raio do círculo

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    updateColorFromOffset(offset, size, radius, onColorChange)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    updateColorFromOffset(change.position, size, radius, onColorChange)
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)

        // Desenhar o wheel de cores (Hue e Saturation) com mais pontos para suavidade
        for (angle in 0..359 step 2) { // Passo menor para mais suavidade
            val radian = (angle * PI / 180.0).toFloat()
            for (sat in 0..100 step 10) { // Vários raios para gradiente
                val satRadius = radius * (sat / 100f)
                val x = center.x + satRadius * cos(radian)
                val y = center.y + satRadius * sin(radian)
                val color = Color.hsv(angle.toFloat(), sat / 100f, 1f)
                drawCircle(
                    color = color,
                    radius = 3f, // Raio maior para cobrir melhor
                    center = Offset(x, y)
                )
            }
        }

        // Desenhar um gradiente radial para saturation (do centro para fora)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color.Transparent),
                center = center,
                radius = radius
            ),
            center = center,
            radius = radius
        )

        // Indicador da cor selecionada (mais destacado)
        val indicatorAngle = (hue * PI / 180f).toFloat()
        val indicatorRadius = saturation * radius
        val indicatorX = center.x + indicatorRadius * cos(indicatorAngle)
        val indicatorY = center.y + indicatorRadius * sin(indicatorAngle)
        drawCircle(
            color = Color.White,
            radius = 10f,
            center = Offset(indicatorX, indicatorY),
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = Color.Black,
            radius = 8f,
            center = Offset(indicatorX, indicatorY),
            style = Stroke(width = 2f)
        )
    }
}

private fun updateColorFromOffset(
    offset: Offset,
    size: androidx.compose.ui.unit.IntSize,
    radius: Float,
    onColorChange: (Float, Float) -> Unit
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val dx = offset.x - center.x
    val dy = offset.y - center.y
    val distance = hypot(dx, dy)

    if (distance <= radius) {
        val newHue = ((atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI + 360.0) % 360.0).toFloat()
        val newSaturation = (distance / radius).coerceIn(0f, 1f)
        onColorChange(newHue, newSaturation)
    }
}

fun Color.hsvHue(): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    return hsv[0]
}

fun Color.hsvSaturation(): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    return hsv[1]
}

fun Color.hsvValue(): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    return hsv[2]
}
