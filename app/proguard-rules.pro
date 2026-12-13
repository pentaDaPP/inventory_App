# Reglas de ProGuard/R8 para la build de release.
# La app no usa reflexión ni serialización, así que de momento no necesita
# reglas adicionales. Añade aquí las que pida cualquier librería nueva.

# Room genera implementaciones en tiempo de compilación; se conservan las
# entidades y DAOs por seguridad si algún día se activa la minificación.
-keep class com.example.myapp.data.model.** { *; }
-keep interface com.example.myapp.data.dao.** { *; }
