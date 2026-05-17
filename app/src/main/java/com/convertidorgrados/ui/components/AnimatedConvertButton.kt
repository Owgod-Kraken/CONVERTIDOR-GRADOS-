package com.convertidorgrados.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.convertidorgrados.model.ConversionType
import com.convertidorgrados.ui.theme.KnobCold
import com.convertidorgrados.ui.theme.KnobCool
import com.convertidorgrados.ui.theme.KnobHot
import com.convertidorgrados.ui.theme.KnobWarm

/**
 * Botón de conversión animado con efecto de escala al presionar,
 * gradiente dinámico según el tipo de conversión, y sombra elegante.
 */
@Composable
fun AnimatedConvertButton(
    conversionType: ConversionType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "button_scale"
    )

    val gradientColors = when (conversionType) {
        ConversionType.CELSIUS_TO_FAHRENHEIT -> listOf(KnobHot, KnobHot.copy(red = 0.9f))
        ConversionType.FAHRENHEIT_TO_CELSIUS -> listOf(KnobCold, KnobCold.copy(blue = 0.7f))
        ConversionType.CELSIUS_TO_KELVIN -> listOf(KnobWarm, KnobWarm.copy(green = 0.8f))
        ConversionType.KELVIN_TO_CELSIUS -> listOf(KnobCool, KnobCool.copy(blue = 0.8f))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 4.dp else 12.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = gradientColors[0].copy(alpha = 0.4f),
                spotColor = gradientColors[0].copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Convertir",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}
