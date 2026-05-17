# Convertidor de Grados 🌡️

Aplicación Android moderna para convertir temperaturas con una **perilla giratoria interactiva** (Rotary Knob).

## Características

- **Perilla giratoria táctil** que permite seleccionar el tipo de conversión arrastrando con el dedo
- **4 tipos de conversión**: C→F, F→C, C→K, K→C
- **Material Design 3** con soporte para colores dinámicos
- **Modo oscuro y claro** automático
- **Animaciones Lottie** de termómetro animado
- **Retroalimentación háptica** (vibración) al girar la perilla
- **Sonidos opcionales** al cambiar de modo
- **Conversión en tiempo real** mientras se gira la perilla
- **Efectos glow/neón** en la perilla según el tipo de conversión
- **Validación de entrada** con mensajes de error elegantes
- **SharedPreferences** para guardar el último tipo de conversión
- **Fondo con degradados** y sombras suaves
- **Diseño responsive** compatible con Android 8+

## Arquitectura

El proyecto sigue el patrón **MVVM** (Model-View-ViewModel):

```
com.convertidorgrados/
├── model/
│   └── TemperatureConverter.kt    # Lógica de conversión
├── viewmodel/
│   └── ConverterViewModel.kt      # Estado y lógica de UI
├── ui/
│   ├── theme/
│   │   ├── Color.kt               # Paleta de colores
│   │   ├── Theme.kt               # Tema Material Design 3
│   │   └── Type.kt                # Tipografía
│   ├── components/
│   │   ├── RotaryKnob.kt          # Perilla giratoria custom
│   │   ├── ResultCard.kt          # Tarjeta de resultado
│   │   └── AnimatedConvertButton.kt # Botón animado
│   └── screen/
│       └── MainScreen.kt          # Pantalla principal
└── MainActivity.kt                # Actividad principal
```

## Tecnologías

- **Kotlin** + **Jetpack Compose**
- **Material Design 3**
- **Lottie** para animaciones
- **Canvas API** para la perilla personalizada
- **StateFlow** para gestión de estado reactivo
- **SharedPreferences** para persistencia

## Requisitos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Dispositivo o emulador con Android 8.0 (API 26) o superior

## Instalación

1. Clona el repositorio
2. Abre el proyecto en Android Studio
3. Sincroniza Gradle
4. Ejecuta la app en un emulador o dispositivo

## APK

El APK de debug está disponible como archivo adjunto en el PR para instalación directa.
