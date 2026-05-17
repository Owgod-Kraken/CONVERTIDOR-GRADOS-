package com.convertidorgrados.model

/**
 * Tipos de conversión de temperatura disponibles en la aplicación.
 * Cada tipo tiene una etiqueta descriptiva y un ícono asociado.
 */
enum class ConversionType(
    val label: String,
    val shortLabel: String,
    val fromUnit: String,
    val toUnit: String
) {
    CELSIUS_TO_FAHRENHEIT("Celsius → Fahrenheit", "C→F", "°C", "°F"),
    FAHRENHEIT_TO_CELSIUS("Fahrenheit → Celsius", "F→C", "°F", "°C"),
    CELSIUS_TO_KELVIN("Celsius → Kelvin", "C→K", "°C", "K"),
    KELVIN_TO_CELSIUS("Kelvin → Celsius", "K→C", "K", "°C");

    companion object {
        fun fromIndex(index: Int): ConversionType = entries[index % entries.size]
    }
}

/**
 * Clase utilitaria para realizar conversiones de temperatura.
 * Implementa las fórmulas estándar de conversión entre Celsius, Fahrenheit y Kelvin.
 */
object TemperatureConverter {

    fun convert(value: Double, type: ConversionType): Double {
        return when (type) {
            ConversionType.CELSIUS_TO_FAHRENHEIT -> celsiusToFahrenheit(value)
            ConversionType.FAHRENHEIT_TO_CELSIUS -> fahrenheitToCelsius(value)
            ConversionType.CELSIUS_TO_KELVIN -> celsiusToKelvin(value)
            ConversionType.KELVIN_TO_CELSIUS -> kelvinToCelsius(value)
        }
    }

    private fun celsiusToFahrenheit(celsius: Double): Double = (celsius * 9.0 / 5.0) + 32.0

    private fun fahrenheitToCelsius(fahrenheit: Double): Double = (fahrenheit - 32.0) * 5.0 / 9.0

    private fun celsiusToKelvin(celsius: Double): Double = celsius + 273.15

    private fun kelvinToCelsius(kelvin: Double): Double = kelvin - 273.15

    /**
     * Formatea el resultado de la conversión con 2 decimales.
     */
    fun formatResult(value: Double): String = String.format(java.util.Locale.US, "%.2f", value)
}
