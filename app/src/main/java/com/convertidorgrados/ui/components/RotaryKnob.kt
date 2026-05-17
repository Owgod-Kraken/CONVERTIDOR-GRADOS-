package com.convertidorgrados.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.convertidorgrados.model.ConversionType
import com.convertidorgrados.ui.theme.GlowCold
import com.convertidorgrados.ui.theme.GlowHot
import com.convertidorgrados.ui.theme.KnobCold
import com.convertidorgrados.ui.theme.KnobCool
import com.convertidorgrados.ui.theme.KnobHot
import com.convertidorgrados.ui.theme.KnobWarm
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Perilla giratoria personalizada que permite seleccionar el tipo de conversión
 * mediante gestos de arrastre circular. Incluye retroalimentación háptica,
 * efectos visuales de brillo (glow) y sonido opcional.
 */
@Composable
fun RotaryKnob(
    angle: Float,
    selectedType: ConversionType,
    soundEnabled: Boolean,
    onAngleChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Vibrador para retroalimentación háptica
    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    // SoundPool para sonidos de clic al girar
    val soundPool = remember {
        SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }

    DisposableEffect(Unit) {
        onDispose { soundPool.release() }
    }

    // Animación suave del ángulo
    val animatedAngle by animateFloatAsState(
        targetValue = angle,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "knob_rotation"
    )

    // Colores dinámicos según el tipo de conversión seleccionado
    val knobColor = when (selectedType) {
        ConversionType.CELSIUS_TO_FAHRENHEIT -> KnobHot
        ConversionType.FAHRENHEIT_TO_CELSIUS -> KnobCold
        ConversionType.CELSIUS_TO_KELVIN -> KnobWarm
        ConversionType.KELVIN_TO_CELSIUS -> KnobCool
    }

    val glowColor = when (selectedType) {
        ConversionType.CELSIUS_TO_FAHRENHEIT, ConversionType.CELSIUS_TO_KELVIN -> GlowHot
        ConversionType.FAHRENHEIT_TO_CELSIUS, ConversionType.KELVIN_TO_CELSIUS -> GlowCold
    }

    // Seguimiento del último sector para vibración en cambio de sector
    var lastSector by remember { mutableIntStateOf(-1) }
    var currentAngle by remember { mutableFloatStateOf(angle) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(220.dp)
    ) {
        Canvas(
            modifier = Modifier
                .size(220.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val touchPoint = change.position
                        val touchAngle = atan2(
                            touchPoint.y - center.y,
                            touchPoint.x - center.x
                        ) * (180f / PI.toFloat()) + 90f

                        val normalizedAngle = ((touchAngle % 360f) + 360f) % 360f
                        currentAngle = normalizedAngle
                        onAngleChanged(normalizedAngle)

                        // Detectar cambio de sector para vibración
                        val newSector = ((normalizedAngle + 45f) / 90f).toInt() % 4
                        if (newSector != lastSector) {
                            lastSector = newSector

                            // Vibración háptica ligera
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                vibrator.vibrate(
                                    VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE)
                                )
                            }

                            // Sonido de clic
                            if (soundEnabled) {
                                soundPool.play(1, 0.3f, 0.3f, 1, 0, 1.0f)
                            }
                        }
                    }
                }
        ) {
            drawKnob(animatedAngle, knobColor, glowColor)
        }
    }
}

/**
 * Dibuja la perilla con efectos visuales: anillo exterior, marcas de sector,
 * indicador de posición, y efecto glow/neón.
 */
private fun DrawScope.drawKnob(
    angle: Float,
    accentColor: Color,
    glowColor: Color
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension / 2f - 10f
    val innerRadius = outerRadius - 30f
    val knobRadius = innerRadius - 15f

    // Efecto glow exterior
    drawCircle(
        color = glowColor,
        radius = outerRadius + 15f,
        center = center
    )
    drawCircle(
        color = glowColor.copy(alpha = 0.3f),
        radius = outerRadius + 25f,
        center = center
    )

    // Anillo exterior con gradiente
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                Color(0xFF2D2D3A),
                Color(0xFF3D3D4A),
                Color(0xFF2D2D3A),
                Color(0xFF3D3D4A),
                Color(0xFF2D2D3A)
            ),
            center = center
        ),
        radius = outerRadius,
        center = center,
        style = Stroke(width = 8f)
    )

    // Marcas de los 4 sectores (cada 90°)
    for (i in 0 until 4) {
        val markAngle = (i * 90f - 90f) * (PI.toFloat() / 180f)
        val startX = center.x + (outerRadius - 5f) * cos(markAngle)
        val startY = center.y + (outerRadius - 5f) * sin(markAngle)
        val endX = center.x + (outerRadius + 8f) * cos(markAngle)
        val endY = center.y + (outerRadius + 8f) * sin(markAngle)

        drawLine(
            color = accentColor,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }

    // Marcas menores (cada 15°)
    for (i in 0 until 24) {
        if (i % 6 == 0) continue
        val markAngle = (i * 15f - 90f) * (PI.toFloat() / 180f)
        val startX = center.x + (outerRadius - 3f) * cos(markAngle)
        val startY = center.y + (outerRadius - 3f) * sin(markAngle)
        val endX = center.x + (outerRadius + 4f) * cos(markAngle)
        val endY = center.y + (outerRadius + 4f) * sin(markAngle)

        drawLine(
            color = Color.Gray.copy(alpha = 0.5f),
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
    }

    // Cuerpo de la perilla (círculo interior con gradiente metálico)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF4A4A5C),
                Color(0xFF35354A),
                Color(0xFF252538)
            ),
            center = center,
            radius = knobRadius
        ),
        radius = knobRadius,
        center = center
    )

    // Borde interior brillante
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.6f),
                accentColor.copy(alpha = 0.1f),
                accentColor.copy(alpha = 0.6f),
                accentColor.copy(alpha = 0.1f),
                accentColor.copy(alpha = 0.6f)
            ),
            center = center
        ),
        radius = knobRadius,
        center = center,
        style = Stroke(width = 2.5f)
    )

    // Indicador de posición (línea que rota con la perilla)
    rotate(angle, pivot = center) {
        val indicatorLength = knobRadius - 15f
        val indicatorAngle = -90f * (PI.toFloat() / 180f)
        val indicatorEndX = center.x + indicatorLength * cos(indicatorAngle)
        val indicatorEndY = center.y + indicatorLength * sin(indicatorAngle)

        // Línea indicadora con glow
        drawLine(
            color = accentColor.copy(alpha = 0.3f),
            start = center,
            end = Offset(indicatorEndX, indicatorEndY),
            strokeWidth = 8f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accentColor,
            start = center,
            end = Offset(indicatorEndX, indicatorEndY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )

        // Punto en el extremo del indicador
        drawCircle(
            color = accentColor,
            radius = 6f,
            center = Offset(indicatorEndX, indicatorEndY)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = 3f,
            center = Offset(indicatorEndX, indicatorEndY)
        )
    }

    // Punto central decorativo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF555566), Color(0xFF333344)),
            center = center,
            radius = 12f
        ),
        radius = 10f,
        center = center
    )
    drawCircle(
        color = accentColor.copy(alpha = 0.8f),
        radius = 10f,
        center = center,
        style = Stroke(width = 1.5f)
    )
}
