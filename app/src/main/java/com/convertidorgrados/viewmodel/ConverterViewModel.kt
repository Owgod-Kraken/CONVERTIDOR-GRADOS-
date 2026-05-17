package com.convertidorgrados.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.convertidorgrados.model.ConversionType
import com.convertidorgrados.model.TemperatureConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la UI para la pantalla de conversión.
 */
data class ConverterUiState(
    val inputValue: String = "",
    val conversionType: ConversionType = ConversionType.CELSIUS_TO_FAHRENHEIT,
    val result: String = "",
    val hasResult: Boolean = false,
    val errorMessage: String? = null,
    val knobAngle: Float = 0f,
    val soundEnabled: Boolean = true
)

/**
 * ViewModel principal de la aplicación.
 * Gestiona el estado de la conversión, la validación de entrada
 * y la persistencia del último tipo de conversión seleccionado.
 */
class ConverterViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("converter_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    init {
        loadSavedPreferences()
    }

    /**
     * Carga las preferencias guardadas: último tipo de conversión y estado del sonido.
     */
    private fun loadSavedPreferences() {
        val savedTypeIndex = prefs.getInt("last_conversion_type", 0)
        val savedSound = prefs.getBoolean("sound_enabled", true)
        val type = ConversionType.fromIndex(savedTypeIndex)
        val angle = savedTypeIndex * 90f
        _uiState.value = _uiState.value.copy(
            conversionType = type,
            knobAngle = angle,
            soundEnabled = savedSound
        )
    }

    /**
     * Actualiza el valor de entrada y realiza la conversión en tiempo real.
     */
    fun onInputChanged(newValue: String) {
        val filtered = newValue.filter { it.isDigit() || it == '.' || it == '-' }

        // Validar que no haya más de un punto decimal o guión
        val dotCount = filtered.count { it == '.' }
        val minusCount = filtered.count { it == '-' }
        val isValid = dotCount <= 1 && minusCount <= 1 &&
                (minusCount == 0 || filtered.startsWith("-"))

        if (!isValid && filtered.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                inputValue = _uiState.value.inputValue,
                errorMessage = "Formato numérico inválido"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            inputValue = filtered,
            errorMessage = null
        )

        performConversion(filtered)
    }

    /**
     * Actualiza el tipo de conversión basado en el ángulo de la perilla.
     */
    fun onKnobRotated(angle: Float) {
        val normalizedAngle = ((angle % 360f) + 360f) % 360f
        val typeIndex = ((normalizedAngle + 45f) / 90f).toInt() % 4
        val newType = ConversionType.fromIndex(typeIndex)

        _uiState.value = _uiState.value.copy(
            conversionType = newType,
            knobAngle = normalizedAngle
        )

        saveConversionType(typeIndex)
        performConversion(_uiState.value.inputValue)
    }

    /**
     * Ejecuta la conversión de temperatura.
     */
    fun onConvertClicked() {
        val input = _uiState.value.inputValue
        if (input.isEmpty() || input == "-" || input == ".") {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Por favor, ingresa un valor numérico",
                hasResult = false
            )
            return
        }
        performConversion(input)
    }

    /**
     * Alterna el estado del sonido.
     */
    fun toggleSound() {
        val newState = !_uiState.value.soundEnabled
        _uiState.value = _uiState.value.copy(soundEnabled = newState)
        prefs.edit().putBoolean("sound_enabled", newState).apply()
    }

    /**
     * Realiza la conversión y actualiza el resultado.
     */
    private fun performConversion(input: String) {
        if (input.isEmpty() || input == "-" || input == ".") {
            _uiState.value = _uiState.value.copy(hasResult = false, result = "")
            return
        }

        viewModelScope.launch {
            try {
                val value = input.toDouble()
                val result = TemperatureConverter.convert(value, _uiState.value.conversionType)
                val formatted = TemperatureConverter.formatResult(result)

                _uiState.value = _uiState.value.copy(
                    result = formatted,
                    hasResult = true,
                    errorMessage = null
                )
            } catch (e: NumberFormatException) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Valor numérico inválido",
                    hasResult = false
                )
            }
        }
    }

    /**
     * Persiste el tipo de conversión seleccionado.
     */
    private fun saveConversionType(index: Int) {
        prefs.edit().putInt("last_conversion_type", index).apply()
    }
}
