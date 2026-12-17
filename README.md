# VegaTabaco 🇨🇺🌾

**Aplicación Android para orientar y registrar todo el cultivo del tabaco en Cuba.**

Nació de un caso real: un productor entregó su tabaco al taller de beneficio en buen estado y, meses después en reposo, aparecieron manchas por humedad. Como en el taller se le dio el mismo tratamiento que al resto, la causa estaba en la etapa agrícola. VegaTabaco registra todos los parámetros del cultivo (labores, productos, clima, mediciones SPAD/nitratos y fotos) para que los científicos de la Estación Experimental puedan determinar la causa exacta.

## Contenido

| Pestaña | Qué hace |
|---|---|
| ⛅ **Clima** | GPS del teléfono + pronóstico Open-Meteo por coordenadas exactas de la vega (7 días con recomendación de labor) + boletín oficial del INSMET (espejo público del Centro de Pronósticos en Telegram). |
| 🌾 **Parcelas** | Registro de lotes: tipo de tabaco, variedad, área, fecha de plantación. Muestra el estado fenológico (DDT) con las próximas actividades que manda el Instructivo. |
| 📝 **Diario** | Registro de cada actividad cultural con producto/dosis, mediciones SPAD y nitratos, posición GPS y clima del momento + fotos de hojas y manchas. |
| 📖 **Guía** | Extracto de campo del Instructivo Técnico para el Cultivo del Tabaco en Cuba 2012: variedades y política varietal, canteros, preparación de suelo, plantación, fertilización, desbotone/deshije, recolección por piso foliar, resistencia al estrés, causas de manchas, curación y zafado. |
| 📊 **Datos** | Resumen de la zafra + exportación CSV/JSON/compartir para la Estación Experimental. |

Todos los datos se guardan **en el teléfono** (almacenamiento local del WebView); no se envían a ningún servidor. La exportación es el puente hacia los científicos.

## Compilar el APK en GitHub (recomendado)

1. Crea un repositorio nuevo en tu cuenta de GitHub (público o privado).
2. Sube el contenido de esta carpeta (raíz: `app/`, `gradle/`, `.github/`, `build.gradle`, `settings.gradle`, etc.).
   - En la web: *Add file → Upload files* y arrastra todo (incluye archivos ocultos como `.github`).
   - O por línea de comandos:
     ```bash
     git init && git add . && git commit -m "VegaTabaco v1.0"
     git remote add origin https://github.com/TU_USUARIO/vega-tabaco.git
     git branch -M main && git push -u origin main
     ```
3. Entra a la pestaña **Actions** del repositorio. El flujo "Compilar APK" arranca solo con cada push (o pulsa *Run workflow*).
4. Cuando termine (~3-5 min), abre la ejecución → sección **Artifacts** → descarga **VegaTabaco-APK**. Dentro está `app-debug.apk`: instálalo en el teléfono (activar "instalar apps de orígenes desconocidos").
5. (Opcional) APK *release* firmado: genera un keystore (`keytool -genkey -v -keystore keystore.jks -alias vegatabaco -keyalg RSA -keysize 2048 -validity 10000`), guárdalo como secreto `KEYSTORE_BASE64` (`base64 -w0 keystore.jks`) junto a `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, y descomenta el bloque final del workflow `.github/workflows/android.yml`.

## Compilar en una PC (alternativa)

Requisitos: Android Studio (o JDK 17 + SDK 34) con el plugin Android para Gradle 8.5.2 / Gradle 8.7:

```bash
# con gradle instalado:
gradle assembleDebug
# el APK queda en app/build/outputs/apk/debug/app-debug.apk
```

## Estructura

```
vega-tabaco/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml        # permisos: GPS, internet, cámara
│   │   ├── assets/index.html          # toda la app (HTML+CSS+JS, sin dependencias)
│   │   ├── java/cu/vega/tabaco/MainActivity.java   # WebView nativo: GPS, cámara, ficheros
│   │   └── res/                       # iconos y tema
│   └── build.gradle                   # minSdk 23 (Android 6+)
├── .github/workflows/android.yml      # compila el APK en GitHub Actions
├── build.gradle / settings.gradle     # Gradle 8.7 / AGP 8.5.2
└── README.md
```

## Notas técnicas

- **Fuentes**: Open-Meteo (pronóstico por coordenadas, gratis, sin clave) · INSMET (boletín oficial vía el espejo público del Centro de Pronósticos en Telegram, porque insmet.cu solo es accesible desde dentro de Cuba) · Instructivo Técnico para el Cultivo del Tabaco en Cuba, 2012 (Instituto de Investigaciones del Tabaco, TABACUBA, MINAG).
- **Datos en el teléfono**: `localStorage` del WebView (parcelas, actividades, fotos reducidas). Expórtalos con regularidad; "Borrar todos los datos" es definitivo.
- El flujo **Diario → Exportar CSV** produce exactamente la tabla que la Estación Experimental necesita: fecha, parcela, labor, producto, dosis, SPAD, nitratos, clima del momento y coordenadas.
