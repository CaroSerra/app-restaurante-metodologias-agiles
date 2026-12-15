# Instalación de la app mediante APK

## Requisitos

- Dispositivo Android
- Permitir la instalación de aplicaciones de origen desconocido.

## Pasos

1. **Descarga el APK**
   Descarga el archivo `.apk` del siguiente enlace `https://drive.google.com/file/d/1iU-6Rd1zN8pX_3oTk7uC13IOBRSJtqLw/view?usp=drive_link`

2. **Pásalo al móvil** (si lo descargaste en el ordenador)
   Cópialo por cable USB, Bluetooth, correo o almacenamiento en la nube.

3. **Permite instalar apps desconocidas**
   - Al abrir el APK, el sistema te pedirá permiso para el navegador o gestor de archivos que estés usando. Pulsa **Ajustes** y activa **Permitir desde esta fuente**.
   - Android 7 o inferior: **Ajustes → Seguridad → Orígenes desconocidos**.

4. **Instala la app**
   Abre el archivo `.apk` desde el gestor de archivos o desde Descargas y pulsa **Instalar**.

5. **Ábrela**
   Pulsa **Abrir** o busca el icono de la app en tu menú de aplicaciones.

## Solución de problemas

- **"App no instalada"**: desinstala cualquier versión anterior de la app y vuelve a intentarlo.
- **"Archivo dañado" o "Análisis del paquete fallido"**: vuelve a descargar el APK, puede haberse cortado la descarga.
- **Play Protect muestra un aviso**: es normal en apps que no vienen de Google Play; pulsa **Instalar de todos modos**.

## Compilar el APK desde el código

```bash
git clone https://github.com/USUARIO/REPOSITORIO.git
cd REPOSITORIO
./gradlew assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.