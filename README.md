# InventoryApp

Aplicación Android de inventario y ventas para MIPYMES. Funciona sin conexión: todos los datos se guardan en el dispositivo con Room/SQLite.

## Funciones

- Registro de productos con nombre, cantidad y precio.
- Edición y eliminación de productos (mantén pulsada una tarjeta para borrar).
- Búsqueda de productos por nombre.
- Resumen de productos y unidades en existencia.
- Registro de ventas/pedidos: selección de cantidades, cálculo de total y descuento automático del inventario.
- Historial de ventas con detalle de productos y eliminación de pedidos.
- Interfaz en español y tema Material 3 (claro/oscuro).

## Stack

| Componente | Versión |
|---|---|
| Lenguaje | Kotlin 2.0.21 |
| Android Gradle Plugin | 8.11.1 |
| Gradle | 8.13 (wrapper incluido) |
| compileSdk / targetSdk / minSdk | 36 / 35 / 23 |
| Persistencia | Room 2.7.2 sobre SQLite |
| UI | ViewBinding, Material Components, RecyclerView |
| Arquitectura | Activity → ViewModel → Repository → DAO |

## Estructura

```
app/src/main/java/com/example/myapp/
├── data/
│   ├── model/        Producto, Pedido, DetallePedido
│   ├── dao/          ProductoDao
│   ├── database/     AppDatabase (Room, versión 2)
│   └── repository/   ProductoRepository
├── ui/               MainActivity, AddEditProductActivity,
│                     PedidosActivity, HistorialActivity y adaptadores
├── viewmodel/        ProductoViewModel
└── res/              layouts, temas, colores e iconos
```

## Requisitos

- JDK 17.
- Android SDK Platform 36 y Build Tools 36.x.
- Android Studio reciente (o el SDK + Gradle por consola).

## Compilar

El wrapper de Gradle ya está incluido, así que no hace falta instalar Gradle:

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Pruebas unitarias:

```bash
./gradlew testDebugUnitTest
```

Si compilas por consola, crea `local.properties` con la ruta de tu SDK:

```properties
sdk.dir=C:\\Users\\TuUsuario\\AppData\\Local\\Android\\Sdk
```

> `local.properties` está en `.gitignore` y no debe subirse.

## Abrir en Android Studio

1. **File → Open** y selecciona la carpeta del repositorio.
2. Espera el *Gradle Sync*.
3. Ejecuta la configuración `app` en un emulador o dispositivo.

## Iconos de la aplicación

- API 26+: icono adaptativo en `res/mipmap-anydpi-v26/` con fondo `@color/ic_launcher_background` y primer plano vectorial `@drawable/ic_launcher_foreground`.
- API 23–25: PNG en `res/mipmap-mdpi/`, `mipmap-hdpi/`, `mipmap-xhdpi/`, `mipmap-xxhdpi/` y `mipmap-xxxhdpi/`, incluyendo la variante circular `ic_launcher_round`.
- El manifest referencia `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`.

Para cambiar el diseño desde Android Studio: clic derecho en `res` → **New → Image Asset**. El asistente regenera las densidades y el icono adaptativo.

## Base de datos

Room versión 2 con las tablas `productos`, `pedidos` y `detalles_pedido`.
El esquema se exporta a `app/schemas/` para poder escribir y probar migraciones con `MigrationTestHelper`.

## CI

`.github/workflows/android.yml` ejecuta las pruebas unitarias y compila el APK de depuración en cada push a `main` y en cada pull request.

## applicationId

`com.pentadapp.inventory`. Cámbialo antes de publicar en Google Play si usas otro dominio; el `applicationId` no se puede modificar después de la primera publicación.

## Licencia

MIT. Consulta [LICENSE](LICENSE).
