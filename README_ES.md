# InventoryApp — inventario local para Android

Proyecto inicial de ejemplo para Android Studio / IDE Android compatible con Gradle.

## Funciones incluidas
- Alta de productos (nombre, cantidad y precio).
- Edición de productos.
- Eliminación con confirmación (mantén pulsada una tarjeta).
- Búsqueda por nombre.
- Resumen de productos y unidades.
- Base de datos local Room/SQLite; las operaciones normales no necesitan Internet.

## Paquete
`com.example.myapp`

## Requisitos de compilación
- JDK 17
- Android SDK Platform 36
- Gradle 8.13 compatible con Android Gradle Plugin 8.11.1
- Conexión a Internet la primera vez para descargar Gradle y las dependencias.

## Abrir el proyecto
1. Descomprime el ZIP.
2. En Android Studio, selecciona **Open** y elige la carpeta `InventoryApp_CodeAssist`.
3. Espera a que termine Gradle Sync.
4. Ejecuta la app en un emulador o teléfono.

## Importante
Este ZIP contiene el código fuente y la configuración Gradle, no un APK ya compilado. No incluye `gradlew` ni el archivo binario del wrapper. Si tu IDE exige wrapper, crea/añade el wrapper desde una instalación de Gradle 8.13 o abre el proyecto en Android Studio para que lo configure.

Si tu IDE móvil no admite AGP 8.11.1, abre el proyecto en Android Studio o adapta las versiones a las que soporte tu IDE. No cambies versiones al azar: AGP, Gradle, Kotlin, JDK y SDK deben ser compatibles entre sí.
