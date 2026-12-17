# Phone Optimizer

App personal para Android (root/Shizuku requerido) con:
- Analizador de almacenamiento con recomendaciones.
- Monitor de apps/procesos en segundo plano.
- Modo Juego: cierra apps en segundo plano, pone el CPU en modo rendimiento y activa No Molestar.
- Escáner de seguridad básico: marca apps con combinaciones de permisos sospechosas (NO es un antivirus real, son señales de alerta).

## Instalar
1. Descarga `app-debug.apk` desde los artefactos del build de GitHub Actions.
2. En el teléfono: activa "Instalar apps desconocidas" para la app que uses para abrir el archivo (Archivos, Chrome, etc.).
3. Instala el APK.
4. Al abrir la app, concede el permiso de root/su cuando lo pida (vía Magisk/KernelSU o Shizuku).
5. Dentro de la app, concede también: Acceso de uso, Acceso a todos los archivos, y Acceso a No Molestar — cada botón te lleva al ajuste correspondiente la primera vez que lo necesita.

## Paquete del juego
Para "Modo Juego", escribe el paquete de tu juego en el campo de texto:
- Free Fire: `com.dts.freefireth`
- Free Fire MAX: `com.dts.freefiremax`

## Límites honestos
- El Modo Juego depende de que tu kernel permita cambiar el gobernador de CPU vía root; en algunos teléfonos no se puede.
- El escáner de seguridad es heurístico (basado en permisos), no reemplaza un antivirus real ni Play Protect.
