package com.convertidorgrados.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.convertidorgrados.R
import com.convertidorgrados.model.ConversionType
import com.convertidorgrados.ui.components.AnimatedConvertButton
import com.convertidorgrados.ui.components.ResultCard
import com.convertidorgrados.ui.components.RotaryKnob
import com.convertidorgrados.ui.theme.CardSurface
import com.convertidorgrados.ui.theme.CardSurfaceDark
import com.convertidorgrados.ui.theme.GradientEnd
import com.convertidorgrados.ui.theme.GradientEndDark
import com.convertidorgrados.ui.theme.GradientStart
import com.convertidorgrados.ui.theme.GradientStartDark
import com.convertidorgrados.ui.theme.KnobCold
import com.convertidorgrados.ui.theme.KnobCool
import com.convertidorgrados.ui.theme.KnobHot
import com.convertidorgrados.ui.theme.KnobWarm
import com.convertidorgrados.viewmodel.ConverterViewModel

/**
 * Pantalla principal de la aplicación de conversión de temperaturas.
 * Incluye campo de entrada, perilla giratoria, botón de conversión
 * y tarjeta de resultado con animaciones suaves.
 */
@Composable
fun MainScreen(
    viewModel: ConverterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDark = isSystemInDarkTheme()
    val scrollState = rememberScrollState()

    // Colores animados según el tipo de conversión
    val accentColor by animateColorAsState(
        targetValue = when (uiState.conversionType) {
            ConversionType.CELSIUS_TO_FAHRENHEIT -> KnobHot
            ConversionType.FAHRENHEIT_TO_CELSIUS -> KnobCold
            ConversionType.CELSIUS_TO_KELVIN -> KnobWarm
            ConversionType.KELVIN_TO_CELSIUS -> KnobCool
        },
        animationSpec = tween(500),
        label = "accent_color"
    )

    // Fondo con degradado moderno
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(GradientStartDark, GradientEndDark)
                    } else {
                        listOf(GradientStart.copy(alpha = 0.15f), GradientEnd.copy(alpha = 0.1f))
                    }
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior con título e ícono de sonido
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Thermostat,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Convertidor",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(onClick = { viewModel.toggleSound() }) {
                    Icon(
                        imageVector = if (uiState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp
                        else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = "Toggle sonido",
                        tint = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animación Lottie de termómetro
            val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.temperature_animation)
            )
            val progress by animateLottieCompositionAsState(
                composition = composition,
                iterations = LottieConstants.IterateForever
            )
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(80.dp)
            )

            // Subtítulo
            Text(
                text = "Gira la perilla para cambiar el tipo de conversión",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDark) Color.White.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Campo de texto para ingresar temperatura
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CardSurfaceDark else CardSurface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Temperatura",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.inputValue,
                        onValueChange = { viewModel.onInputChanged(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Ingresa un valor ${uiState.conversionType.fromUnit}")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = when (uiState.conversionType) {
                                    ConversionType.CELSIUS_TO_FAHRENHEIT,
                                    ConversionType.CELSIUS_TO_KELVIN -> Icons.Rounded.Thermostat
                                    ConversionType.FAHRENHEIT_TO_CELSIUS -> Icons.Rounded.LocalFireDepartment
                                    ConversionType.KELVIN_TO_CELSIUS -> Icons.Rounded.AcUnit
                                },
                                contentDescription = null,
                                tint = accentColor
                            )
                        },
                        suffix = {
                            Text(
                                text = uiState.conversionType.fromUnit,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            cursorColor = accentColor
                        ),
                        isError = uiState.errorMessage != null
                    )

                    // Mensaje de error animado
                    val errorAlpha by animateFloatAsState(
                        targetValue = if (uiState.errorMessage != null) 1f else 0f,
                        animationSpec = tween(300),
                        label = "error_alpha"
                    )
                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.alpha(errorAlpha)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = uiState.errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Etiqueta del modo de conversión actual
            Text(
                text = uiState.conversionType.label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = accentColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Perilla giratoria
            RotaryKnob(
                angle = uiState.knobAngle,
                selectedType = uiState.conversionType,
                soundEnabled = uiState.soundEnabled,
                onAngleChanged = { viewModel.onKnobRotated(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Etiquetas de los sectores alrededor de la perilla
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ConversionType.entries.forEach { type ->
                    val isSelected = type == uiState.conversionType
                    val labelAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.4f,
                        animationSpec = tween(300),
                        label = "label_alpha_${type.name}"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.alpha(labelAlpha)
                    ) {
                        Icon(
                            imageVector = when (type) {
                                ConversionType.CELSIUS_TO_FAHRENHEIT -> Icons.Rounded.LocalFireDepartment
                                ConversionType.FAHRENHEIT_TO_CELSIUS -> Icons.Rounded.AcUnit
                                ConversionType.CELSIUS_TO_KELVIN -> Icons.Outlined.WbSunny
                                ConversionType.KELVIN_TO_CELSIUS -> Icons.Rounded.Thermostat
                            },
                            contentDescription = null,
                            tint = if (isSelected) accentColor else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = type.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) accentColor else Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de conversión animado
            AnimatedConvertButton(
                conversionType = uiState.conversionType,
                onClick = { viewModel.onConvertClicked() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tarjeta de resultado
            ResultCard(
                result = uiState.result,
                conversionType = uiState.conversionType,
                isVisible = uiState.hasResult
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
