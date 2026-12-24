# Firma de FotoVenta — guía para Miguel

Preparado el 2026-12-11 (segundo agente). Esto deja el andamiaje seguro
para repartir la app firmada. **Todavía no existe ninguna llave de firma
en este repo, y nunca debe existir**: la llave y las contraseñas viven
solo donde Miguel decida (su PC y su respaldo), fuera de GitHub y fuera
de cualquier chat.

## Qué ya quedó preparado

- La firma de release es **opcional y local**: solo se activa si existe
  `keystore.properties` en la raíz del proyecto con los cuatro datos
  completos y la llave presente en la ruta indicada.
- Sin ese archivo, el build de depuración no cambia y el build de
  release queda **sin firmar** (no sirve para repartir, pero tampoco
  rompe el trabajo diario).
- `keystore.properties.example` es la plantilla sin secretos.
- `.gitignore` ya ignoraba `*.jks` y `*.keystore`; ahora también ignora
  `keystore.properties` y `*.p12`. Los `*.apk` y `*.aab` ya estaban
  ignorados.
- Estado actual sin cambiar: identificador `com.fotoventa.app`,
  versión `0.1.0` (código 1), release sin ofuscar
  (`isMinifyEnabled = false`). Cambiar cualquiera de esos tres es
  decisión de Miguel (ver «Decisiones pendientes» en `MAPA.md`).

## Regla de oro

Perder la llave de firma significa **no poder actualizar** la app ya
repartida con esa firma: los usuarios tendrían que instalar otra app
como si fuera nueva. Por eso: llave fuera del repo, contraseñas en un
gestor de contraseñas y al menos dos respaldos en lugares distintos.
Nunca pegar la llave ni las contraseñas en un chat, correo o commit.

## Paso a paso (en la PC de Miguel)

1. **Decidir primero** canal, identificador definitivo y datos del
   certificado (lista numerada en `MAPA.md`). Generar la llave antes de
   decidir eso es rehacer trabajo.
2. **Generar la llave** con Android Studio:
   Build → Generate Signed App Bundle / APK → Android App Bundle →
   Create new… Ahí se elige la ruta del archivo de llave
   (**fuera de la carpeta del repo**, por ejemplo en una carpeta
   privada de documentos), la contraseña del almacén, un alias, la
   contraseña de la llave, la vigencia (**30 años** recomendado; Play
   exige certificado vigente más allá de 2033) y los datos del
   certificado que Miguel haya decidido.
   - Alternativa con `keytool` del JDK, si prefiere terminal. Los
     valores los escribe Miguel en su PC; no van en este documento.
3. **Respaldar de inmediato**: copiar el archivo de llave a un segundo
   lugar seguro (USB cifrado o nube privada) y guardar las dos
   contraseñas en su gestor de contraseñas. Verificar que la copia
   abre antes de seguir.
4. **Crear el archivo local**: copiar `keystore.properties.example`
   como `keystore.properties` en la raíz del proyecto y llenarlo solo
   en su PC. En la ruta usar diagonales `/` incluso en Windows.
   Confirmar con `git status` que `keystore.properties` **no** aparece
   como archivo nuevo (debe estar ignorado).
5. **Armar la versión firmada**:
   - Para Play Store: `gradlew.bat bundleRelease` (Windows) o
     `./gradlew bundleRelease`. El resultado `.aab` queda en
     `app/build/outputs/bundle/release/`.
   - Para reparto directo: `gradlew.bat assembleRelease` /
     `./gradlew assembleRelease`. El `.apk` queda en
     `app/build/outputs/apk/release/`. Si el nombre dice `unsigned`,
     la firma **no** se activó: revisar el paso 4.
   - Ojo: al repo le falta el jar del wrapper de Gradle (anotado desde
     el PR #1). Si `gradlew` falla por eso, abrir el proyecto en
     Android Studio y dejar que regenere el wrapper, o usar el asistente
     de Generate Signed App Bundle, que no depende de ese archivo.
6. **Verificar la firma** antes de repartir:
   - APK: `apksigner verify --print-certs <archivo.apk>` (viene con el
     SDK de Android) debe mostrar el certificado de Miguel, no el de
     depuración.
   - Llave: `keytool -list -v -keystore <ruta-de-la-llave>` muestra
     alias, vigencia y huella. La huella sí se puede compartir; la
     llave y las contraseñas, nunca.
7. **Probar en el POCO** la versión firmada instalada como la recibiría
   un usuario (no la de depuración): flujo de 3 fotos, anuncio,
   compartir por WhatsApp y límite diario.

## Si el canal es Play Store

- Recomendado: inscribirse en **Play App Signing** al subir el primer
  `.aab`. Google guarda la llave de firma de la app y Miguel firma las
  subidas con una llave de subida; si esa se pierde, Google puede
  restablecerla. Sin Play App Signing (o en reparto directo), perder
  la llave es perder la capacidad de actualizar.
- El identificador `com.fotoventa.app` queda fijo para siempre en
  cuanto se publica: decidirlo antes de la primera subida.
- Cada subida necesita un código de versión mayor que el anterior.
- Revisar al momento de subir el requisito vigente de Play sobre el
  nivel de API destino: hoy el proyecto apunta a API 34 y puede tocar
  subirlo en un slice aparte, con prueba en el POCO.
- Los IDs reales de AdMob y el producto de Play Billing siguen fuera
  del repo (`local.properties` / Play Console), como ya dicen
  `RULES.md` y las specs. Sin eso, la versión firmada lleva anuncios
  de prueba.

## Qué NO se hizo aquí

- No se generó ninguna llave ni contraseña.
- No se armó ni se probó ninguna versión firmada: en la VM del segundo
  agente no hay Java ni SDK de Android. Todo lo de arriba se confirma
  recién en la PC y el POCO de Miguel.
- No se cambió identificador, versión, ofuscación ni canal de reparto.
