# MAPA — FotoVenta

## Estado vigente (2026-12-25)

- La fila completa ya está en `main`: Miguel fusionó #2→#7 la noche
  del 2026-12-23, #8 y #9 cayeron en la rama lateral del #7
  (`segundo-agente/ocr-literal-revision-2026-12-17`) y el PR #10 de
  rescate, con exactamente #8+#9 y sin contenido nuevo, lo fusionó
  Miguel el 2026-12-25 10:10 CST. `main` quedó en `3e5c71a`, sin PR
  abiertos y con la rama lateral del #7 ya borrada (verificado en
  vivo el 2026-12-25 ~13:02 CST). FotoVenta ya no espera ninguna
  fusión; las secciones de abajo con fila #2→#9 pendiente quedan
  como historia.
- Sigue como estaba: filtro personal de OCR de Miguel sobre
  `aa04c40` pendiente, sin probadores hasta su veredicto; decisión
  LICENSE, firma, jar del wrapper, lint completo y revisión corta
  de Saul del #6 siguen de Miguel/Saul.
- Candado de esta actualización puesto al empezar y retirado al
  cerrar en este mismo tramo docs.



## Adenda tramo #3 (2026-12-17)

- Tramo #3 (este PR): errores y límite diario — el contador diario no
  se pierde al cerrar la app ni cuenta doble al tocar Generar dos
  veces; los errores de anuncios y de compra avisan en vez de fallar
  en silencio; restaurar la compra sin internet ya no apaga Premium;
  guardar o compartir sin WhatsApp avisa y ofrece copiar. Pruebas del
  límite escritas, sin correr en PC/POCO.

### 2026-12-11 — segundo agente (errores y límite diario)
- Hecho: slice elegido por Miguel, tercero en la fila de fusión tras
  el PR #1 y el PR de robustez OCR, en la rama
  `segundo-agente/errores-limite-diario-2026-12-11`, un commit por
  cambio lógico y candado puesto al empezar y retirado al cerrar.
  Este MAPA parte del texto del PR de robustez OCR para que el diff
  quede limpio al fusionar en orden. El límite ya estaba definido en
  SPEC-03 (3 anuncios gratis/día, reinicia a medianoche local, cada
  extra cuesta un interstitial; Premium sin límite), así que no hubo
  número ni mensaje que inventar. (1) Límite diario: lógica pura
  probable separada de SharedPreferences; el contador se guarda
  síncrono (cerrar la app no lo pierde), un dato dañado no tumba la
  app ni regala anuncios, el extra solo se consume pasando el
  límite y la generación tras ver el ad se registra en el momento
  sin dejar extra reutilizable; doble toque en Generar ya no cuenta
  dos veces. (2) Errores de ads y compra: el interstitial llama un
  solo callback y no se muestra dos veces ni sobre una pantalla
  cerrada; la compra cancelada avisa «Compra cancelada», sin
  internet o sin producto avisa y sigue en gratis, un error al
  verificar la compra ya no apaga Premium (antes restaurar sin red
  lo apagaba), la compra se reconoce ante Play para que no se
  reembolse sola y el flag se guarda síncrono. (3) Errores al
  compartir/guardar: guardar imagen ya no crashea con la vista sin
  medir, solo avisa éxito si la imagen quedó escrita y no deja
  archivo vacío en la galería; sin WhatsApp avisa y ofrece Copiar
  como pide SPEC-05. (4) Pruebas automáticas del límite con datos
  ficticios (usan la dependencia de pruebas del PR #1). No se tocó
  UI más allá de esos avisos de error, ni SPEC-01, ni SPEC-05, ni
  la decisión Tomar/Subir. Único traslape con el PR #1:
  MainActivity en otra zona del archivo (aquel agrega limpieza de
  caché al arrancar; este, el guard de Generar y el aviso de error
  de compra), sin conflicto esperado al fusionar en orden.
- Verificado (y cómo): lectura completa de MAPA-GENERAL.md y de este
  MAPA en main, en la rama del PR #1 y en la rama del PR de
  robustez OCR, más ambos PR y sus archivos, antes de tocar código
  (sin candado ajeno; sin notas de revisión todavía); specs y código
  reales inspeccionados (el límite de 3/día ya existía pero guardaba
  asíncrono, la compra fallaba en silencio y restaurar sin red
  apagaba Premium, guardar imagen podía crashear y avisar éxito sin
  escribir); espejo local de la lógica del límite con los casos de
  la prueba, todos correctos; chequeo estático de
  llaves/paréntesis en los archivos Kotlin.
- Pendiente: fusionar en orden PR #1, PR de robustez OCR y este PR;
  correr las pruebas automáticas y el build en la PC de Miguel;
  prueba de campo del flujo de 3 fotos en el POCO (incluye llegar
  al 4.º anuncio y ver el interstitial) y decisión Tomar/Subir,
  ambas sin tocar. Siguiente desbloqueado: aplicación firmada para
  repartir, que exige decisiones de firma de Miguel.
- No probado: las pruebas automáticas **no se corrieron** en la VM
  del segundo agente (sin Java ni SDK de Android ahí, y al repo le
  falta el jar del wrapper de Gradle); nada está probado en la PC
  ni en el POCO de Miguel. El límite real, el interstitial y la
  compra se confirman recién con build + POCO.

## Qué es

App Android (Kotlin) que convierte 3 fotos en un anuncio para vender un
carro por WhatsApp: foto del carro obligatoria, hoja escrita y foto de
specs opcionales, con OCR ML Kit on-device.

Modelo de negocio: **AdMob es el negocio**; Premium $299 MXN compra única
de por vida solo quita anuncios, límite y leyenda. Gratis: 3 anuncios/día.
Es la **prioridad #1 para facturar**: rumbo a Play Store, y con eso financiar
los demás proyectos.

## Repo

- Público: `MiguelCaballeroHdz/FotoVenta`
- Plan semanal: `~/workspace/goals/fotoventa-app-delivery/files/PLAN-SEMANAL.md`
- Checklist sesión sáb 12 dic: `~/workspace/goals/fotoventa-app-delivery/files/CHECKLIST-SABADO-12-DIC.md`

## Estado actual (2026-12-11)

- App funcional en el POCO de Miguel (verificado 2026-11-28). Bloque 1
  cerrado.
- Ícono nuevo aprobado (cámara + silueta de auto + $ dorado) y construido
  en la rama `fix/icono-nuevo`, **sin fusionar** (absorbido en el
  tramo #8 el 2026-12-19; ver reporte de esa fecha).
- **Flujo completo de 3 fotos sin probar** todavía.
- Paquete seguro (2026-12-11, segundo agente) en la rama
  `segundo-agente/paquete-seguro-2026-12-11`, PR #1 abierto y **sin
  fusionar**: el año sale en el título del anuncio, limpieza de fotos
  viejas de la caché y primeras pruebas automáticas. Pruebas escritas
  pero **sin correr** (ver reporte); nada probado en PC/POCO.
- Sesiones semanales: sábados 11:00.

### Estado de la cadena (2026-12-17)

- El PR #1 ya **fusionó** el 2026-12-15 (main dd50db4); la bullet de
  arriba quedó superada por esta nota.
- Cadena #2→#6 **re-resuelta** contra main dd50db4 (2026-12-17, tras
  la decisión de Miguel de re-resolver ya aceptando que la punta se
  mueve): fila de fusión #2→#3→#4→#5→#6, cada tramo con historia
  compartida con su base y diff solo de su tramo. Tramo #2:
  robustez de lectura de foto y corrección de calidad OCR intactas
  (captura a calidad máxima con enfoque al tocar, foto enderezada por
  EXIF y a tamaño útil, dos pasadas de OCR, texto en orden de lectura
  y limpieza prudente sin inventar datos); el traslape con el PR #1
  en CameraFragment se resolvió conservando ambas cosas (la limpieza
  de caché del #1 sobre la captura corregida del #2). Pruebas escritas
  pero **sin correr** en PC/POCO; nada probado en PC/POCO.
- Tramo #7 (2026-12-17, revista 20:30): corrección de la prueba en
  POCO de Miguel de ese día («se envía bien, pero los textos no los
  pone como son»): texto literal sin sustituciones silenciosas,
  revisión editable con renglones dudosos marcados y sugerencias
  que el usuario aplica, teléfono detectado solo con confirmación
  y aviso de anuncio incompleto antes de generar y de enviar.
  Fila vigente: #2→#3→#4→#5→#6→#7. Pruebas nuevas escritas, sin
  correr en PC/POCO; nada probado en PC/POCO.
- Tramo #8 (2026-12-19, revista 14:30): aterrizan en la fila los
  arreglos que opencode aplicó en local para instalar el #7 el
  2026-12-18 (banner sin reasignar adUnitId; íconos launcher
  adaptativos absorbidos de `fix/icono-nuevo`) y la corrección de
  la barra de estado en modo claro. El arreglo de Properties ya
  estaba en la fila, pero con el nombre calificado que rompe la
  configuración en Kotlin DSL; corregido la noche del 2026-12-19
  con import explícito (ver reporte de esa fecha). Fila vigente:
  #2→#3→#4→#5→#6→#7→#8. La noche del 2026-12-19 el build del
  #8 quedó **verificado en la PC y el POCO de Miguel** (reportes
  de opencode pegados por Miguel): 58/58 pruebas y build exitoso
  sobre la punta `aa04c40`, instalado a las 19:23, arranque sin
  crash y la excepción «#008 Must be called on the main UI
  thread» desaparecida del log (el «Ad failed to load: 3» es sin
  llenado, no fallo); barra de estado legible en claro y oscuro
  e ícono nuevo visible, verificados en la instalación de las
  19:15 sobre `f8cf04a` con el código de barra e ícono idéntico
  en `aa04c40` (la corrección del banner solo tocó el despacho
  al hilo principal). El OCR sigue **sin verificar**: manda el
  filtro personal de Miguel sobre `aa04c40` ya instalado.
- Tramo #9 (2026-12-20, revista 14:30; solo documentos): este
  tramo asienta en MAPA y README el build verificado de arriba
  y el siguiente paso vigente. No toca código ni mueve la punta
  `aa04c40` del #8, que es el build del filtro de Miguel. Fila
  vigente: #2→#3→#4→#5→#6→#7→#8→#9.


## Siguiente paso

Miguel revisa el PR #1 (paquete seguro) y decide: continuar / esperar /
revisarlo antes de fusionar. En la sesión del sábado 11:00 con la
checklist: correr las pruebas automáticas y el build en PC (verificar el
ícono nuevo) y las 3 pruebas en el POCO en orden (solo foto del carro +
texto manual → anuncio, revisando que el año salga en el título; flujo
completo 3 fotos con OCR de hoja impresa y manuscrita; compartir por
WhatsApp). Reportar: pruebas pasaron/fallaron, build pasó/falló, flujo
1 foto sí/no, OCR sí/no, WhatsApp sí/no, decisión A/B/C.


### Siguiente paso vigente (2026-12-20, revista 14:30)

El #8 (punta `aa04c40`) quedó instalado y verificado en el
POCO de Miguel la noche del 2026-12-19 (58/58, build exitoso,
arranque sin crash, excepción #008 desaparecida; barra e
ícono verificados). El build de verificación del #8 quedó
cerrado en verde esa noche y no se repite, salvo que Saul
mueva la punta en su revisión. Sigue el filtro personal de
OCR de Miguel sobre `aa04c40` ya instalado, en su ventana del
domingo 2026-12-20 (el orden del día va en la hoja que Miguel
está revisando): misma hoja que falló el 2026-12-17 y, si
puede, la foto del vidrio, con su plantilla de 13 puntos.
Solo si el filtro pasa se comparte para revisión de grupo y
se retoma el reclutamiento; si no pasa, se corrige sobre la
punta del #8 con su ejemplo. Tras el veredicto: gates por
tramo y fusión en orden #2→#3→#4→#5→#6→#7→#8→#9 (fusionar
uno, esperar el reacomodo y limpio del siguiente, luego el
que sigue). Saul revisa el #8 y este tramo #9 en su siguiente
entrada. Bloqueos de Miguel que siguen: LICENSE del repo,
revisión corta de Saul del #6, jar del wrapper de Gradle,
lint completo en su PC y las respuestas de firma (ciudad y
estado, y confirmación del respaldo doble; la llave y las
contraseñas nunca van a GitHub ni al chat). El destino de la
rama del ícono quedó resuelto: absorbida en el #8;
`fix/icono-nuevo` queda superseded como vehículo y su borrado
tras la fusión es decisión de Miguel. La decisión Tomar/Subir
sigue sin tocarse. El «Siguiente paso» de arriba (revisión
del PR #1) quedó superado por la fusión del #1.

## Pendientes de Miguel

- Build en su PC y pruebas en su POCO (solo él puede hacerlas).
- Decisión **"Tomar o Subir" foto** (la cámara de la app saca peores fotos
  que la del POCO): las opciones están en la checklist; la opción B toca
  SPEC-01 y **no se toca sin su decisión**.


## Adenda tramo #4 (2026-12-17)

- Tramo #4 (este PR): preparación segura de la app firmada — firma de
  salida opcional y local (sin el archivo de llave de Miguel su build
  de siempre no cambia), plantilla sin secretos, protección para que
  ninguna llave entre al repo por accidente y guía paso a paso en
  FIRMA.md. No se armó ninguna versión firmada.

### 2026-12-11 — segundo agente (preparación app firmada)
- Hecho: preparación segura de la aplicación firmada para repartir,
  elegida por Miguel, cuarta en la fila de fusión tras los PR #1, #2
  y #3, en la rama `segundo-agente/app-firmada-2026-12-11`, un commit
  por cambio lógico y candado puesto al empezar y retirado al cerrar.
  Este MAPA parte del texto del PR #3 para diff limpio al fusionar en
  orden. Ya existía: build de release sin firma y sin ofuscar,
  identificador `com.fotoventa.app`, versión `0.1.0` código 1, y
  `.gitignore` que ya cubría llaves `*.jks`/`*.keystore`,
  `local.properties` y salidas `*.apk`/`*.aab`. Se agregó: (1) firma
  de release opcional y local en la configuración de build — solo se
  activa si Miguel crea `keystore.properties` completo con la llave
  presente; sin ese archivo el build de depuración no cambia y
  release queda sin firmar; (2) plantilla
  `keystore.properties.example` sin secretos y `.gitignore` reforzado
  con `keystore.properties` y `*.p12`; (3) guía `FIRMA.md` paso a paso
  para generar la llave en la PC de Miguel, respaldarla, armar el
  `.aab`/`.apk` firmado y verificar la firma, enlazada desde el
  README; (4) lista numerada de decisiones de firma en «Pendientes de
  Miguel». **No se generó ni se subió ninguna llave, contraseña ni
  secreto**; no se cambió identificador, versión, ofuscación ni
  canal; no se tocó SPEC-01, SPEC-05 ni la decisión Tomar/Subir.
  Traslape con el PR #1: ambos tocan la configuración de build del
  módulo app, en zonas distintas (aquel agrega la dependencia de
  pruebas al final; este, la firma al principio), sin conflicto
  esperado al fusionar en orden.
- Verificado (y cómo): lectura completa de MAPA-GENERAL.md y de este
  MAPA en main y en las ramas de los PR #1, #2 y #3, más los tres PR
  y sus archivos, specs, README, RULES, PLAN, ESTADO y configuración
  de build reales, antes de tocar nada (sin candado ajeno; sin notas
  de revisión todavía); chequeo estático de llaves/paréntesis en la
  configuración de build modificada y revisión de que ningún archivo
  del cambio contiene secretos ni rutas personales.
- Pendiente: las decisiones de firma numeradas de arriba (solo
  Miguel); con eso, generar la llave en su PC siguiendo `FIRMA.md`,
  crear su `keystore.properties` local, armar la primera versión
  firmada y probarla instalada en el POCO; fusionar en orden los PR
  #1, #2, #3 y este; prueba de campo del flujo de 3 fotos y decisión
  Tomar/Subir, ambas sin tocar.
- No probado: **no se armó ninguna versión firmada** y el build no se
  corrió en la VM del segundo agente (sin Java ni SDK de Android ahí,
  y al repo le falta el jar del wrapper de Gradle); nada está probado
  en la PC ni en el POCO de Miguel. Que la firma opcional no rompa el
  build de depuración y que el `.aab`/`.apk` salga firmado se
  confirma recién en su PC.

## Reglas propias del proyecto

- Se queda **para autos**, no se generaliza. Genérico de marketplace es
  fase 2, después de probar con una venta real.
- SPEC-01 y SPEC-05 no se tocan sin decisión de Miguel.
- Premium $299 MXN único; no convertirlo en suscripción.
- Las pruebas en dispositivo las hace Miguel; nunca afirmarlas como hechas
  sin su confirmación.


## Adenda tramo #6 (2026-12-17)

- Tramo #6 (este PR): migración API 36 + Billing 9 — compilación y
  objetivo API 36 (AGP 8.13.2, Kotlin 2.3.0, Gradle 8.13), Play
  Billing 9.2.1 con Premium como compra única de por vida, CameraX
  1.4.2, ML Kit 16.0.1 y Ads 25.5.0 (páginas de 16 KB), insets de
  barras del sistema para el edge-to-edge obligatorio y Guava
  31.1-android explícito. Traslapes resueltos en la re-resolución: el
  gestor de Premium conserva el manejo de errores del tramo #3
  aplicando encima Billing 9 (QueryProductDetailsResult,
  reconocimiento de compra y lógica pura PremiumPurchaseLogic), y el
  bloque de firma del tramo #4 queda con `java.util.Properties`
  calificado junto a Billing 9.2.1 y JUnit. Verificado en VM al
  entregarse (pruebas 4/4, build debug y alineación 16 KB); lint
  completo pendiente como gate en la PC de Miguel. Nada probado en
  PC/POCO.

### 2026-12-13 — segundo agente (migración API 36 + Billing 9)
- Hecho: slice aprobado por Miguel el 2026-12-13 (opción 1 del
  análisis de requisitos de Play), sexto en la fila tras #1→#5 y
  antes de la versión firmada, en la rama
  `segundo-agente/migracion-api36-billing9-2026-12-13` contra
  `main`, con este MAPA partiendo del texto del PR #5 y candado
  puesto al empezar y retirado al cerrar. Sin fusionar nada; sin
  tocar Tomar/Subir, SPEC-01 ni SPEC-05; sin llaves ni secretos; no
  se generó versión firmada. Cambios: (1) `compileSdk`/`targetSdk`
  34→36, AGP 8.7.3→8.13.2 y Kotlin 1.9.24→2.3.0 (con la DSL
  `compilerOptions` que Kotlin 2.3 exige en vez de `jvmTarget`
  como texto); Gradle se queda en 8.13, que es el que AGP 8.13
  pide. (2) Billing 7.0.0→9.2.1: compras pendientes con
  `PendingPurchasesParams` de solo productos únicos (Premium sigue
  compra única de por vida, sin suscripción ni planes
  prepagados), detalle de producto leído desde
  `QueryProductDetailsResult`, e IDs de compra leídos con la API
  vigente `productsList` en vez de la deprecada `products`; la
  decisión de «esta compra es Premium» vive en lógica pura
  probable (`PremiumPurchaseLogic`) con 4 pruebas nuevas de datos
  ficticios (la dependencia JUnit es la del PR #1: dependencia de
  fila, al fusionar en orden ya existe). No se activó la
  reconexión automática de Billing: es opcional y el PR #3 ya
  reconecta al lanzar la compra; no se deshizo ningún manejo de
  errores del PR #3. (3) Edge-to-edge de target 35+: insets de
  barras del sistema y recorte de pantalla aplicados como padding
  en la raíz de la actividad principal, para que la barra de
  estado no tape el título de cámara y la de navegación no tape
  banner ni botones; sin rediseñar pantallas. (4) Páginas de
  16 KB: CameraX 1.3.4→1.4.2 (la 1.3.4 alineaba sus `.so` a 4 KB;
  la 1.4.2 alinea a 16 KB, comprobado con `readelf`), ML Kit Text
  Recognition 16.0.0→16.0.1 (su `.so` de OCR alinea a 16 KB,
  comprobado igual), Ads 22.6.0→25.5.0 (la línea 22.x quedó fuera
  de soporte; el AAR de Ads no trae `.so` propios) y empaquetado
  nativo con `useLegacyPackaging = false`. Guava 31.1-android se
  declara explícito: ya llegaba en runtime vía Ads 25.5, pero no
  al classpath de compilación, y CameraX expone `ListenableFuture`
  de Guava en su API (sin declararlo, Kotlin 2.3 no compila la
  cámara; con el jar vacío de `listenablefuture` forzado, el dex
  duplica la clase contra Guava). (5) Corrección exigida por
  Kotlin 2.3: el ViewModel ahora invoca el constructor de su
  supertipo (`ViewModel()`); sin eso no compila. (6) Manifiesto:
  `tools:targetApi` 34→36. Versiones y fuentes primarias: AGP
  8.13.2/Gradle 8.13/API 36 y Kotlin 2.3 (Android Developers,
  notas de AGP 8.13 y compatibilidad Kotlin; Kotlin 2.3.0
  compatible con Gradle 8.13 y AGP hasta 8.13), Billing 9.2.1
  (guía oficial de migración a Billing 9 y notas de versión:
  `enablePendingPurchases()` sin argumentos eliminado y
  equivalente de solo productos únicos, firma nueva de
  `queryProductDetailsAsync`, `compileSdk` 35+ requerido),
  páginas de 16 KB (guía oficial de Android: objetivo 35+ debe
  soportarlas y se verifica con `zipalign -P 16` y alineación ELF
  0x4000), ML Kit 16.0.1 (notas de versión de ML Kit: soporte de
  páginas de 16 KB) y Ads 25.5.0 (notas de versión y deprecación
  de AdMob: 22.x fuera de soporte desde 2026-06-30).
- Verificado (y cómo): lectura de MAPA-GENERAL.md, de este MAPA en
  main y en las ramas de los PR #1 a #5, de los cinco PR y sus
  archivos y de las specs de monetización/Premium antes de tocar
  código (sin candado ajeno vigente; los cinco PR abiertos y sin
  fusionar). Build real en la VM del segundo agente con JDK 17
  (Temurin 17.0.13), SDK Android 36 y build-tools 35/36 instalados
  en el workspace y Gradle 8.13 oficial (sha256 verificado):
  `testDebugUnitTest` verde (4/4 pruebas nuevas) y `assembleDebug`
  verde; el APK declara `targetSdkVersion 36`, pasa
  `zipalign -v -c -P 16` y sus tres `.so` arm64 alinean a 0x4000.
  También se compiló una copia de simulación de la fila ya
  fusionada (PR #1 limpieza de caché + PR #3 errores/límite con
  su `DailyLimitPolicy` + PR #4 firma opcional + esta migración,
  resolviendo los traslapes como se indica abajo): build y
  pruebas verdes. Chequeos estáticos: sin APIs de Billing
  eliminadas/deprecadas en el código, sin secretos ni IDs reales
  nuevos (solo los IDs de prueba de Google que ya estaban). El
  lint **no** se completó: la VM no pudo descargar el artefacto de
  lint de Google Maven por un fallo TLS del proxy de la VM
  (PKIX), no por un error del código; queda como gate en la PC de
  Miguel. Hallazgo honesto: `main` no trae recursos
  `mipmap/ic_launcher` aunque el manifiesto los referencia, así
  que un checkout limpio no enlaza recursos; la verificación en
  VM usó íconos adaptativos temporales **solo en la copia de
  verificación, fuera de este PR**. El destino de
  `fix/icono-nuevo` debe decidirse antes de la versión firmada.
- Pendiente: fusionar en orden #1→#5 y después este #6, con los
  gates de Miguel entre pasos. Traslapes esperados al fusionar el
  #6 y cómo resolverlos (verificado compilando la simulación):
  `PremiumManager` choca con el PR #3 — quedarse con el manejo de
  errores del PR #3 y aplicar encima los tres cambios de Billing
  9 (parámetros de compras pendientes, `QueryProductDetailsResult`
  y `productsList` vía `PremiumPurchaseLogic`); la configuración
  de build choca con el PR #1 (JUnit al final, zona distinta) y
  con el PR #4 (firma al principio; bajo Kotlin 2.3 el bloque de
  firma necesita `import java.util.Properties` y usar
  `Properties()`, porque `java.util.Properties()` ya no resuelve
  en el script); `MainActivity` choca en zonas distintas (PR #1
  limpieza al arrancar, PR #3 guard de Generar, este PR insets
  tras `setContentView`). Wrapper de Gradle: el jar **no** entró
  al repo porque la vía de subida del conector solo acepta texto
  UTF-8 y el jar es binario; paso exacto para Miguel/opencode en
  su PC: con Gradle 8.13 o Android Studio, correr
  `gradle wrapper --gradle-version 8.13` en la raíz del proyecto,
  verificar que aparecen `gradle/wrapper/gradle-wrapper.jar` y
  `gradlew.bat`, commitearlos en una rama y confirmar que
  `./gradlew testDebugUnitTest assembleDebug` pasa sin Android
  Studio. En la VM la tarea `wrapper` llegó a ejecutarse pero su
  prueba de URL de distribución falló por el proxy TLS de la VM;
  el jar embebido en la distribución oficial 8.13 se extrajo solo
  para la copia de verificación. Siguen pendientes de Miguel:
  alcance instalado en el POCO, gates por PR, prueba de campo y
  Tomar/Subir, tres datos de firma, destino del ícono y reclutar
  12 probadores.
- No probado: nada en la PC ni en el POCO de Miguel. Edge-to-edge
  real (barras sin tapar botones), cámara y OCR con CameraX 1.4.2
  y ML Kit 16.0.1, banner/interstitial de Ads 25.5.0, compra y
  restauración de Premium con Billing 9.2.1, arranque en un
  dispositivo/emulador de páginas de 16 KB y el lint completo se
  confirman recién con su PC/POCO tras la fusión. El APK de
  verificación de la VM llevaba íconos temporales y la dependencia
  JUnit simulada del PR #1; no es un artefacto para repartir.

### 2026-12-17 — segundo agente (re-resolución de la cadena #2→#6)
- Hecho: Miguel levantó el 2026-12-17 su freno del 16 («déjame
  revisarlo antes de continuar») y eligió re-resolver ya aceptando
  que la punta se mueve; Saul había marcado la re-resolución como
  siguiente implementación (20:00 del 16). Cadena re-resuelta en
  orden contra main dd50db4 (PR #1 fusionado el 15), cada rama con
  historia compartida con su base: #2 sobre main, #3 sobre #2, #4
  sobre #3, #5 sobre #4, #6 sobre #5. Traslapes resueltos
  conservando cada tramo: CameraFragment conserva la captura
  corregida del #2 y la limpieza de caché del #1; MainActivity
  conserva el límite diario del #3 y los insets edge-to-edge del #6;
  PremiumManager conserva el manejo de errores del #3 aplicando
  encima Billing 9 del #6; el bloque de firma del #4 queda en
  build.gradle.kts junto a Billing 9.2.1 y JUnit. La auditoría de
  Saul (tramo #5) quedó intacta. Candado puesto al empezar y
  retirado al cerrar.
- Verificado (y cómo): fusiones locales simuladas tramo por tramo
  contra su base actualizada antes de empujar; árbol final de cada
  tramo comparado contra el árbol verificado en local; lectura en
  vivo de base, punta y estado fusionable de cada PR al cerrar. La
  corrección OCR del #2 sobrevive intacta en su árbol.
- Pendiente: filtro personal de OCR de Miguel sobre la punta nueva
  del #2 con la misma hoja que falló (el texto para opencode se
  actualizó a la punta nueva; el anterior quedó muerto por nombre);
  si pasa, gates por tramo y fusión en orden #2→#6; si no pasa, se
  corrige sobre la punta nueva con su ejemplo. Gates del #6 en el
  POCO tras fusionar: barras sin tapar botones, cámara y OCR reales,
  banner e interstitial, compra y restauración de Premium, arranque
  sin aviso de páginas de 16 KB y lint completo en PC. Revisión
  corta de Saul del PR #6. LICENSE del repo (decisión de Miguel).
  Destino de la rama del ícono y jar del wrapper.
- No probado: nada se compiló en la VM en esta sesión (decisión de
  Miguel de revisar antes de que el segundo agente compile su repo
  en la VM); nada está probado en la PC ni en el POCO de Miguel. La
  re-resolución no sustituye su filtro OCR: el reclutamiento de
  probadores sigue en pausa hasta que el filtro pase.

## Protocolo de relevo (resumen)

1. Leer este MAPA completo, el último reporte y las notas de revisión
   antes de tocar nada.
2. Candado: escribir `EN CURSO: <tarea> — <agente> — <fecha>` antes de
   empezar; si hay candado vigente de otro agente en esa tarea, no tocarla.
3. Rama + PR, un commit por cambio lógico, agrupar operaciones de GitHub.
4. Al cerrar la sesión: actualizar estado/siguiente paso y dejar reporte
   con fecha (hecho / verificado y cómo / pendiente / no probado).
5. Si Miguel no confirma prueba en PC/POCO, seguir con lo siguiente
   desbloqueado y dejar la verificación como pendiente.
6. **División de trabajo**: el segundo agente ("el primo", otra cuenta)
   escribe el máximo de código en los slices/sprints ya definidos en este
   MAPA, para aprovechar sus tokens al máximo; no redefine arquitectura ni
   alcance sin dejarlo anotado para revisión. El agente principal lleva
   arquitectura, specs, decisiones, revisión de PRs y reportes, memoria y
   coordinación.
7. **Regla del 90%**: el segundo agente revisa su consumo de tokens al
   iniciar la sesión y periódicamente (con su herramienta de estado de
   suscripción). Al llegar al 90% del pool activo: no toma trabajo nuevo,
   lleva lo en curso a un punto seguro (commit en su rama + PR abierto o
   estado limpio documentado, nunca código a medias sin commit), actualiza
   este MAPA y escribe su reporte de sesión completo.
8. **Ciclo de revisión**: Miguel y el agente principal revisan el
   reporte y el PR, y dejan en "Notas de revisión" qué se acepta, qué se
   corrige y cuál es el siguiente encargo. La siguiente sesión del segundo
   agente empieza leyendo esas notas. Miguel fusiona los PRs y prueba en
   su PC y su POCO; ningún agente afirma verificado lo no probado.
9. Verdad cruda, sin humo. Miguel decide entre opciones numeradas; está
   aprendiendo a programar, nunca llamarlo programador.

**Modo automático (2026-12-11):** el segundo agente, al reiniciarse su contador semanal de tokens, arranca leyendo MAPA-GENERAL.md y este MAPA, toma el siguiente encargo de la cola (1) GPS Quest slice 4, 2) El-ingenioso-prompt Sprint 2, 3) FotoVenta tras la prueba POCO del sáb 12 dic y la decisión Tomar/Subir) y trabaja sin esperar orden nueva; al 90% de sus tokens hace cierre seguro, deja reporte completo y se duerme hasta su siguiente reinicio. Aprobaciones y merges siguen siendo de Miguel.

## Reportes de sesión

### 2026-12-11 — segundo agente (robustez de lectura de foto / OCR)
- Hecho: slice elegido por estar desbloqueado, no depender de la
  decisión Tomar/Subir ni de la prueba de campo, y no tocar los
  archivos de código del PR #1 (solo el MAPA se traslapa; este MAPA
  parte del texto del PR #1 para que al fusionarse aquel, el diff
  quede limpio). Rama `segundo-agente/ocr-robusto-2026-12-11`, un
  commit por cambio lógico. Nota honesta de proceso: las tarjetas se
  dispararon en stack como pidió Miguel y dos empujes a la misma rama
  chocaron entre sí (el cierre del MAPA entró primero; el candado y el
  código se re-empujaron después, ya verificados contra la rama). Al
  cerrar no queda candado vigente. (1) Extracción
  de campos OCR movida a lógica pura y probable: WhatsApp (10 dígitos,
  agrupado o con prefijo +52) y kilometraje se detectan primero y ya
  no se confunden con precio; precio solo con señal clara ($, etiqueta
  o pesos) o número grande suelto de 5 a 7 dígitos; año solo entre
  1980 y 2026 según SPEC-02. (2) El texto corregido por el usuario
  manda: al continuar se re-extraen los campos del texto corregido.
  (3) La segunda hoja suma a la descripción sin borrar la primera.
  (4) Robustez de pantalla: si el usuario sale antes de que el OCR
  responda, no se toca la vista destruida; el reconocedor se cierra
  al terminar; una foto ilegible no tumba la pantalla. (5) Pruebas
  automáticas de la extracción con datos ficticios. No se tocó UI,
  SPEC-01, SPEC-05 ni la decisión Tomar/Subir.
- Verificado (y cómo): lectura completa de MAPA-GENERAL.md y de este
  MAPA en main y en la rama del PR #1, más el PR #1 y sus archivos,
  antes de tocar código (sin candado ajeno; sin notas de revisión
  todavía); inspección del repo real (la extracción anterior tomaba
  el primer número de 4+ dígitos como precio, así que kilometraje,
  año o WhatsApp podían salir como precio); espejo local de la lógica
  de extracción con los casos de la prueba, todos correctos; chequeo
  estático de llaves/paréntesis en todos los archivos Kotlin.
- Pendiente: fusionar primero el PR #1 y después este PR; correr las
  pruebas automáticas y el build en la PC de Miguel; prueba de campo
  del flujo de 3 fotos en el POCO y decisión Tomar/Subir, ambas sin
  tocar. Siguen desbloqueados para después: errores y límite diario,
  aplicación firmada para repartir.
- No probado: las pruebas automáticas **no se corrieron** en la VM del
  segundo agente (sin Java ni SDK de Android ahí, y al repo le falta
  el jar del wrapper de Gradle); nada está probado en la PC ni en el
  POCO de Miguel. La lectura OCR real con hojas impresa y manuscrita
  se confirma recién en la prueba de campo.

### 2026-12-14 — segundo agente (corrección de calidad OCR, PR #2)
- Hecho: corrección de calidad de lectura tras la prueba de Miguel en
  su POCO (la lectura cambiaba letras y algunas frases no se
  entendían). Candado puesto al empezar y retirado al cerrar, en la
  misma rama del PR #2, un commit por cambio lógico. Diagnóstico con
  evidencia del código y de la guía oficial de ML Kit/CameraX:
  (1) la captura usaba el modo por defecto de CameraX (prioriza
  latencia, JPEG 95) sin resolución explícita ni enfoque al tocar, y
  la rotación se fijaba al abrir la cámara, no al disparar;
  (2) el OCR recibía la foto tal cual, sin enderezar por EXIF ni
  llevarla al tamaño útil que pide ML Kit (caracteres de al menos
  16x16 px; una hoja carta se lee desde 720x1280);
  (3) el texto se tomaba directo del resultado, cuyo orden de bloques
  no garantiza orden de lectura en hojas con columnas o datos
  sueltos, mezclando frases;
  (4) no había limpieza de confusiones típicas (la O por el 0 en
  "$15O,OOO", "krn" por km, acentos perdidos), así que la extracción
  también fallaba con esas lecturas.
  Correcciones: (a) captura a calidad máxima con resolución más alta
  disponible, JPEG 100 y flash automático en las hojas, enfoque al
  tocar la vista y rotación fijada al disparar; (b) preparación de
  imagen local: enderezado EXIF, tamaño útil (lado largo 2000) y
  variante de alto contraste; (c) dos pasadas de OCR como máximo:
  gana la de mejor puntaje (confianza, campos detectados y texto);
  el reconocedor latino por defecto ya es el correcto para español
  y el código queda compatible con ML Kit 16.0.0 (esta rama) y
  16.0.1 (PR #6 de migración), sin cambiar la versión aquí para no
  chocar con aquel PR; (d) texto armado en orden de lectura por
  renglón y columna, con palabras partidas por guion unidas;
  (e) limpieza prudente: normaliza tokens numéricos con letras
  confundidas solo con dígitos suficientes, restaura acentos del
  vocabulario de la hoja/autos y deshace confusiones (dígitos por
  letras, "rn" por "m") solo si el resultado es palabra conocida;
  lo dudoso queda intacto y editable, y el texto corregido por el
  usuario sigue mandando. La extracción además acepta "150 mil",
  WhatsApp con puntos y la etiqueta "krn" sin cruzar campos.
  Pruebas automáticas nuevas con datos ficticios: confusiones de
  letras/dígitos, acentos, orden de líneas/frases y campos sin
  cruces, con casos de hoja antes/después. No se tocó Tomar/Subir,
  SPEC-01 ni SPEC-05; la limpieza es de confusiones de lectura, no
  reescritura del texto del usuario (SPEC-02 deja la corrección
  ortográfica general fuera de alcance y el texto sigue editable
  antes de generar).
- Verificado (y cómo): lectura de MAPA-GENERAL, de este MAPA en la
  rama del PR #2 y en la del PR #6, de SPEC-01 y SPEC-02 y de todo
  el código foto→OCR→extracción→anuncio antes de tocar nada; causas
  contrastadas con la guía oficial de ML Kit (tamaño de carácter,
  resolución por tipo de documento, confianza por línea) y la
  referencia de CameraX (modo de captura, JPEG, selector de
  resolución). Espejo local de la lógica nueva (limpieza y
  extracción) con los casos de las pruebas: todos correctos,
  incluido el hallazgo de que el signo $ pegado al precio impedía
  normalizar "$15O,OOO", corregido antes de subir. Commits leídos
  de vuelta en la rama tras cada empuje.
- Pendiente: que Miguel empaquete e instale la rama corregida y haga
  su prueba personal de OCR (gates en el siguiente paso); solo si
  pasa su filtro se comparte para revisión de grupo. Fusionar en
  orden tras el PR #1. Si alguna frase sigue saliendo mal, una foto
  de ejemplo de la hoja que falló (sin datos personales) permite
  afinar con evidencia real.
- No probado: el build y las pruebas automáticas **no se corrieron**
  en la VM del segundo agente en esta sesión: el contenido clonado
  del repo no pasó la revisión de riesgo de ejecución del entorno,
  así que no se ejecutó código del repo ahí; la verificación fue por
  espejo de lógica y lectura. Nada está probado en la PC ni en el
  POCO de Miguel: la calidad real de lectura (impresa y manuscrita,
  luz, enfoque) se confirma recién en su prueba personal.

Formato de cada reporte:

```
### AAAA-MM-DD — <agente>
- Hecho:
- Verificado (y cómo):
- Pendiente:
- No probado:
```

### 2026-12-11 — segundo agente (paquete seguro, PR #1)
- Hecho: paquete seguro elegido por Miguel, en rama
  `segundo-agente/paquete-seguro-2026-12-11` con PR #1, un commit por
  cambio lógico y candado puesto al empezar y retirado al cerrar.
  (1) El año sale en el título del anuncio según SPEC-05: aparece aunque
  no haya marca/modelo y no se duplica si ya iba en ese campo; el texto
  del anuncio se movió a lógica pura y probable, sin cambiar formato,
  emojis, orden ni leyenda. (2) Limpieza de caché: al arrancar sesión
  nueva se borran en segundo plano las fotos propias de la caché interna
  con más de 7 días; al retomar, la foto descartada se borra en el
  momento y una captura fallida no deja archivo parcial. (3) Primeras
  pruebas automáticas del proyecto (texto del anuncio y limpieza), con
  JUnit solo como dependencia de pruebas, justificado en el PR.
  No se tocó la decisión Tomar/Subir, ni SPEC-01, ni la UI.
- Verificado (y cómo): lectura completa de MAPA-GENERAL.md y de este
  MAPA antes de tocar código (sin candado ajeno, sin reportes ni notas
  de revisión previos); inspección del repo real (no había pruebas
  automáticas; el campo año existía pero no se imprimía en el anuncio;
  las fotos de caché nunca se borraban); chequeo estático local de
  llaves/paréntesis en todos los archivos Kotlin y espejo de la lógica
  del título con los casos de la prueba; PR #1 leído de vuelta tras
  abrirlo.
- Pendiente: que Miguel revise el PR #1 y decida continuar / esperar /
  revisarlo antes de fusionar; correr las pruebas automáticas y el
  build en su PC; prueba de campo del flujo de 3 fotos en el POCO y
  decisión Tomar/Subir, ambas sin tocar. Nota: al repo le falta el jar
  del wrapper de Gradle (ya venía así); no se agregó porque es binario
  y no entra por la vía de subida usada.
- No probado: las pruebas automáticas **no se corrieron** en la VM del
  segundo agente (sin Java ni SDK de Android ahí); nada está probado en
  la PC ni en el POCO de Miguel. La limpieza de caché y el año en el
  anuncio se confirman recién con build + POCO.

### 2026-12-17 — segundo agente (tramo #7: OCR literal y revisión editable)
- Hecho: tramo nuevo apilado sobre la punta del #6, sin reescribir
  los tramos #2→#6 ya limpios, atendiendo la corrección de Saul de
  la prueba en POCO de Miguel del 2026-12-17 15:01 y su revisión de
  las 20:00. Candado puesto al empezar y retirado al cerrar.
  (1) Texto literal: la pantalla de revisión muestra el texto tal
  cual lo leyó el OCR; la limpieza prudente del tramo #2 ya no
  sustituye palabras en silencio y ahora produce sugerencias
  visibles («transrnision» → «transmisión») que el usuario aplica
  con «Usar» o descarta; la limpieza solo sigue trabajando por
  dentro para proponer campos. (2) Revisión editable real: los
  renglones de baja confianza se marcan en amarillo con subrayado,
  la pantalla resume qué campos detectó y cuáles no, y si el
  usuario toca «El texto está bien» con marcas sin revisar, un
  aviso lo dice antes de seguir (nunca bloquea; si ya editó el
  texto, sigue directo). La ayuda en pantalla pide borrar lo que
  no sea de la venta (calcomanías o letreros de la foto) para que
  no se mezcle con los datos. (3) Teléfono con confirmación: el
  número detectado en la foto ya no llena el campo solo; la
  pantalla pregunta «¿Usarlo como WhatsApp?» y solo entra al
  anuncio si el usuario confirma. Sin placa ni teléfono en ningún
  registro. (4) Aviso de anuncio incompleto: al generar y antes
  de compartir/copiar/guardar, si falta título (marca/modelo o
  año), precio o WhatsApp, un aviso dice qué falta y el usuario
  decide generar así o volver a llenar. (5) Pruebas automáticas
  nuevas con datos ficticios: sugerencias sobre texto literal,
  renglones dudosos marcados y completitud del anuncio (11
  pruebas nuevas). No se tocó Tomar/Subir, SPEC-01 ni SPEC-05 (los
  campos vacíos siguen sin aparecer; lo nuevo es el aviso), ni el
  formato del anuncio.
- Verificado (y cómo): lectura de MAPA-GENERAL (correcciones de
  Saul 14:42, 15:01 y 20:00 del 2026-12-17), de este MAPA en la
  punta del #6, de SPEC-02 y SPEC-05 y del código foto→OCR→
  extracción→plantilla→anuncio antes de tocar nada; fila #2→#6
  verificada limpia en vivo tramo por tramo antes de apilar el
  #7. Espejo local de la lógica pura (sugerencias, rangos dudosos
  y completitud) con los casos de las pruebas nuevas y los de las
  pruebas existentes de limpieza y armado: 29 casos correctos,
  incluido que el texto literal no cambia y que cada rango apunta
  a su palabra. Chequeo estático: llaves balanceadas en los
  archivos Kotlin, XML del layout bien formado y cada id usado
  por la pantalla existe en su layout. Preflight de build: la
  cadena ya compiló e instaló en el POCO de Miguel (no es primer
  build); el tramo no agrega dependencias ni recursos nuevos;
  settings y AndroidX correctos; siguen conocidos el jar del
  wrapper ausente y los recursos del ícono fuera de la fila.
- Pendiente: que Miguel empaquete e instale la punta del #7 y haga
  su filtro personal de OCR (misma hoja del 14 y foto del vidrio
  del 17); solo si pasa se comparte para revisión de grupo y se
  retoma el reclutamiento. Después: gates por tramo y fusión en
  orden #2→#7. Siguen suyos: LICENSE, revisión corta de Saul del
  #6, destino de la rama del ícono, jar del wrapper, lint
  completo y respuestas de firma.
- No probado: el build y las pruebas automáticas **no se corrieron**
  en la VM del segundo agente (sin Java ni SDK de Android ahí); la
  verificación fue por espejo de lógica y chequeos estáticos.
  Nada está probado en la PC ni en el POCO de Miguel: que el texto
  salga como es, las marcas, las sugerencias, la confirmación del
  teléfono y el aviso de incompleto se confirman recién en su
  filtro personal.

### 2026-12-19 — segundo agente (tramo #8: arreglos locales + barra de estado)
- Hecho: tramo nuevo apilado sobre la punta del #7, atendiendo el
  encargo vigente de Saul (revisión 2026-12-18 20:00): meter en la
  fila los 3 arreglos locales con los que opencode instaló el #7
  en el POCO de Miguel (58/58, arranque sin crash) y corregir la
  barra de estado blanca con iconos blancos en modo claro.
  Candado puesto al empezar y retirado al cerrar. (1) Banner:
  `loadBanner` ya no reasigna `adUnitId` (ya viene en
  `activity_main.xml`; AdView solo acepta fijarlo una vez y
  reasignarlo truena al arrancar); solo lo fija si el layout no
  trajera ninguno. (2) Íconos launcher: absorbidos los 4 archivos
  del ícono aprobado por Miguel desde `fix/icono-nuevo`
  (83a1d16), blobs idénticos (`ic_launcher_foreground` 94d29fb,
  `ic_launcher`/`ic_launcher_round` a8a8fa5, fondo a0b5753); con
  minSdk 26 los adaptativos de `mipmap-anydpi-v26` bastan y un
  checkout limpio ya enlaza los recursos que el manifiesto
  referencia. La rama `fix/icono-nuevo` queda superseded como
  vehículo: no fusionarla aparte. (3) Properties: verificado que
  ya estaba en la fila (`java.util.Properties` calificado en
  `app/build.gradle.kts` desde la re-resolución del #6); sin
  cambio. (4) Barra de estado: la actividad fija la apariencia
  de iconos según el modo (oscuros en claro, claros en oscuro)
  con el controlador de insets, junto a los insets edge-to-edge
  del #6. No se tocó Tomar/Subir, SPEC-01, SPEC-03 ni SPEC-05.
- Verificado (y cómo): lectura de MAPA-GENERAL (sin entrada nueva
  de Saul el 2026-12-19 14:00; guardia de sábado con reporte a
  las 20:00), de este MAPA y del código en la punta del #7
  (812fc27, limpio contra el #6 verificado en vivo el
  2026-12-19 ~14:35 CST); fila #2→#7 sin movimientos desde la
  marca de las 08:50. Íconos comparados blob a blob contra
  `fix/icono-nuevo` (idénticos) y XML bien formado; manifiesto
  contra recursos: `@mipmap/ic_launcher` y
  `@mipmap/ic_launcher_round` ahora resuelven, y el fondo
  `@color/ic_launcher_background` existe. Chequeo estático:
  llaves y paréntesis balanceados en los dos archivos Kotlin
  tocados; el banner del layout y el de `AdManager` nombran el
  mismo ID de prueba. Preflight de build: la cadena ya compiló e
  instaló en el POCO de Miguel (no es primer build); el tramo no
  agrega dependencias; settings, AndroidX y versiones como en el
  #6; el jar del wrapper sigue ausente (binario, lo genera Miguel
  con Gradle 8.13 en su PC).
- Pendiente: el filtro personal de OCR de Miguel sobre lo ya
  instalado (sin reinstalar); tras su veredicto, build de
  verificación sobre el #8 en su PC (pruebas completas, barra de
  estado en claro y oscuro, banner sin crash al arrancar) y
  gates por tramo antes de fusionar en orden #2→#8. Saul revisa
  el #8 en su siguiente entrada. Siguen de Miguel: LICENSE,
  revisión corta de Saul del #6, jar del wrapper, lint completo,
  respuestas de firma y el borrado de `fix/icono-nuevo` tras la
  fusión.
- No probado: el build y las pruebas automáticas **no se
  corrieron** en la VM del segundo agente (sin Java ni SDK de
  Android ahí y sin ejecutar código del repo en ese entorno); la
  verificación fue por lectura, comparación de blobs y chequeos
  estáticos. Nada nuevo está probado en la PC ni en el POCO de
  Miguel: que la barra se vea bien en claro y que el banner no
  truene se confirman recién en su build de verificación. El OCR
  sigue sin verificar: manda su filtro personal.

### 2026-12-19 (noche) — segundo agente (corrección Gradle en el tramo #8)
- Hecho: corrección urgente sobre la misma rama del PR #8 tras el
  reporte de opencode en la PC de Miguel (2026-12-19 19:09 CST,
  punta 0e604980 verificada por opencode): el proyecto ni
  configuraba. Error exacto: `app/build.gradle.kts:13:31:
  Unresolved reference: util` en `java.util.Properties()`, con
  cascada en las líneas 18-19 (`Unresolved reference: it`); sin
  pruebas corridas ni build generado. Causa: en Kotlin DSL,
  `java` se resuelve como la extensión de Java del proyecto, no
  como el paquete `java.util`. Corrección: import explícito
  `java.util.Properties` en la cabecera y `Properties()` sin
  calificar; el comportamiento de firma no cambia
  (`keystore.properties` local opcional, sin secretos en el
  repo). Candado puesto al empezar y retirado al cerrar. Queda
  corregida la afirmación del reporte del tramo #8 de esta
  tarde: el arreglo local de Properties que opencode aplicó en
  la PC de Miguel no era el `java.util.Properties` calificado
  que viajaba en la fila desde el #6; ese calificado era el
  defecto. Barrido del mismo patrón: `settings.gradle.kts` y el
  `build.gradle.kts` raíz no usan `java.*` calificado; en
  `app/build.gradle.kts` el único uso era la línea 13.
- Verificado (y cómo): lectura de MAPA-GENERAL y de este MAPA
  completo (incluido el reporte del tramo #8) antes de tocar;
  PR #8 leído en vivo antes de corregir (base
  `segundo-agente/ocr-literal-revision-2026-12-17` 812fc27,
  punta 0e604980, limpio). Chequeo estático tras la corrección:
  el script ya no contiene `java.util.Properties()` calificado
  en código (solo el import), llaves y paréntesis balanceados,
  y el bloque de firma conserva la misma lógica opcional. Árbol
  remoto comparado contra el local al cerrar.
- Pendiente: el reintento de opencode en la PC de Miguel
  (fetch, checkout de esta rama, confirmar la punta nueva,
  `testDebugUnitTest` + `assembleDebug` con conteo, sin
  instalar hasta que Miguel corra su filtro OCR sobre lo ya
  instalado). Siguen igual: filtro personal de Miguel, gates
  por tramo, fusión en orden #2→#8 tras su veredicto, revisión
  de Saul del #8, LICENSE, jar del wrapper, lint completo y
  respuestas de firma.
- No probado: nada compilado contra Android en la VM del
  segundo agente ni probado en la PC/POCO de Miguel en esta
  corrección; que el proyecto configure y compile se confirma
  recién con el reintento de opencode en su PC.

### 2026-12-19 (noche) — segundo agente (corrección del banner: hilo principal)
- Hecho: corrección sobre la misma rama del PR #8 tras la
  instalación y verificación de opencode en el POCO de Miguel
  (2026-12-19 19:19 CST, punta f8cf04a): pasaron arranque sin
  crash, barra de estado legible en claro y oscuro e ícono nuevo
  visible, y ya no aparece el error de reasignar adUnitId; el
  banner NO pasó. Evidencia exacta: `IllegalStateException:
  #008 Must be called on the main UI thread` en
  `BaseAdView.loadAd` ← `AdManager.loadBanner` (AdManager.kt:42)
  ← `MainActivity.refreshAdsVisibility` (MainActivity.kt:94) ←
  lambda de `onCreate` (MainActivity.kt:45) ←
  `PremiumManager.onBillingSetupFinished` (PremiumManager.kt:79),
  que corre en hilo de fondo; Billing se traga la excepción y el
  banner nunca se pinta. Causa: el callback de Billing dispara
  `refreshAdsVisibility` fuera del hilo principal y `loadAd`
  (como todo toque a la vista) exige ese hilo. Corrección con
  doble blindaje: (1) `refreshAdsVisibility` despacha con
  `runOnUiThread` (corre de inmediato si ya está en el hilo
  principal), cubriendo los tres caminos que la llaman —la
  directa de `onCreate`, la de conexión lista de Billing y la de
  compra confirmada—; (2) `AdManager.loadBanner` verifica el
  hilo y, si no es el principal, despacha con `adView.post` al
  cuerpo real `loadBannerOnMain`. No cambia la visibilidad
  Premium (Premium oculta el banner, gratis lo muestra) ni se
  reasigna adUnitId (sigue fijándose solo si el layout no trae
  ninguno). Los «Ad failed to load : 3» del log son sin llenado
  (anuncios de prueba/red) y no son el bug: no se trataron como
  fallo. Candado puesto al empezar y retirado al cerrar.
- Verificado (y cómo): lectura de MAPA-GENERAL y de este MAPA
  completo (reporte del tramo #8 y corrección de Gradle de hoy)
  antes de tocar; PR #8 leído en vivo (base
  `segundo-agente/ocr-literal-revision-2026-12-17` 812fc27,
  punta f8cf04a). Barrido de caminos: `loadBanner` solo se llama
  desde `refreshAdsVisibility`, `loadAd` solo existe en
  `AdManager`, y `refreshAdsVisibility` solo se dispara desde
  `onCreate` y los callbacks de `PremiumManager` (conexión lista
  y compra confirmada); el aviso de error de compra ya usaba
  `runOnUiThread`. Chequeo estático tras la corrección: un solo
  `loadAd` en el cuerpo despachado al hilo principal, llaves y
  paréntesis balanceados en los dos archivos Kotlin tocados, ID
  de prueba intacto. Prueba unitaria nueva: no se agregó; el
  despacho de hilo depende del Looper de Android y las 58
  pruebas del proyecto son de lógica pura sin montar Android;
  la verificación queda estática hasta el reintento en PC/POCO.
  Árbol remoto comparado contra el local al cerrar.
- Pendiente: el reintento de opencode en la PC/POCO de Miguel
  (fetch, checkout de esta rama, confirmar la punta nueva,
  pruebas con conteo, compilar, instalar y verificar que la
  excepción #008 desapareció del log y el banner carga o reporta
  solo sin llenado). Siguen igual: filtro personal de OCR de
  Miguel, gates por tramo, fusión en orden #2→#8 tras su
  veredicto, revisión de Saul del #8, LICENSE, jar del wrapper,
  lint completo y respuestas de firma.
- No probado: nada compilado contra Android en la VM del
  segundo agente ni probado en la PC/POCO de Miguel en esta
  corrección; que el banner se pinte se confirma recién con el
  reintento de opencode en su POCO.

### 2026-12-20 (revista 14:30) — segundo agente (estado: build del #8 verificado)
- Hecho: tramo #9 solo de documentos, apilado sobre el #8 sin
  tocar código ni mover su punta `aa04c40`. Asienta el estado
  real de la noche del 2026-12-19: la corrida de opencode
  ordenada por Miguel cerró el Proyecto 1 (FotoVenta) en
  verde. Instalación de las 19:15 sobre `f8cf04a`: arranque
  sin crash, barra de estado legible en modo claro y oscuro e
  ícono nuevo visible en el lanzador; el banner no pasó por
  la excepción #008 (ver reporte anterior). Corrección del
  banner en la misma rama (punta `aa04c40`) y reintento:
  58/58 pruebas, build exitoso, instalado a las 19:23,
  arranque sin crash y la excepción #008 desaparecida del
  log; el único evento de anuncios fue «Ad failed to load:
  3» (sin llenado), que no cuenta como fallo. Este tramo
  actualiza el estado de la cadena, el siguiente paso vigente
  y la caja de estado del README, y corrige el cuerpo del
  PR #8 (decía «nada probado» y Properties «sin cambio»).
  Preparado completo en la revista 20:30 del 2026-12-19; por
  la guardia del bloque en vivo de esa noche (sin tarjetas),
  el disparo pasó al domingo. En la revista 08:30 del
  2026-12-20 la tarjeta de crear la rama venció por tiempo
  sin aterrizar nada (verificado en vivo: la rama no
  existía); esta revista 14:30 redisparó la secuencia
  completa, con candado puesto y retirado en esta rama.
- Verificado (y cómo): evidencia primaria leída en la revista
  20:30: los dos reportes de opencode pegados por Miguel en
  el chat principal (instalación 19:15 y Proyecto 1 «pasa»
  sobre `aa04c40`) y el MAPA y README completos en la punta
  del #8. PR #8 leído en vivo en la revista: abierto, limpio
  contra el #7 (`812fc27`), punta `aa04c40`, 0 revisiones y
  0 comentarios, reverificado en vivo en la revista 14:30
  del 2026-12-20 (limpio, MAPA blob `b2623094` intacto, sin
  candado vigente); MAPA-GENERAL sin entrada nueva de Saul
  (main `a269ec1`, corrección del 2026-12-18 20:00; sin
  entrada de las 20:00 del 19 ni de las 08:00 o 14:00 del
  20 al chequeo).
  El diff de este tramo es solo MAPA.md y README.md contra
  `aa04c40`, así que la app del filtro de Miguel no cambia.
- Pendiente: filtro personal de OCR de Miguel sobre
  `aa04c40` (domingo 2026-12-20, hoja del 17 y foto del
  vidrio si puede); si pasa, gates por tramo y fusión en
  orden #2→#9 por Miguel; si no pasa, corrección sobre el
  #8 con su ejemplo. Revisión de Saul del #8 y de este
  tramo en su siguiente entrada. Bloqueos de Miguel:
  LICENSE, jar del wrapper, lint completo, respuestas de
  firma y borrado de `fix/icono-nuevo` tras la fusión.
- No probado: el OCR en este build (sigue sin verificar
  hasta el filtro de Miguel); el banner pintado con llenado
  real de anuncios (solo se verificó que la excepción
  desapareció; el sin llenado de prueba no pinta banner);
  el flujo completo de 3 fotos y el envío por WhatsApp sobre
  `aa04c40` no constan en los reportes de la noche. Nada
  compilado en la VM del segundo agente en este tramo.

## Notas de revisión

Miguel y el agente principal dejan aquí, con fecha, la revisión de cada
reporte/PR del segundo agente. La siguiente sesión del segundo agente
empieza leyendo estas notas antes de tocar código.

Formato de cada nota:

```
### AAAA-MM-DD — Revisado por: <Miguel / agente principal>
- Se acepta:
- A corregir:
- Siguiente encargo:
```

### 2026-12-11 — Revisado por: agente principal (Saul), auditoría pedida por Miguel

- Se acepta: los 4 PR en fila de fusión (#1 paquete seguro, #2 OCR
  robusto, #3 errores y límite diario, #4 preparación app firmada).
  Protocolo cumplido: mapas leídos antes de tocar código, candado puesto
  y retirado, rama + PR sin tocar main, un commit por cambio lógico,
  reporte en este MAPA en cada PR y nada afirmado como probado.
  SPEC-01, SPEC-05 y la decisión Tomar/Subir quedaron intactas, como
  debía ser. En el PR #4 no hay ningún secreto en el repo: solo
  plantilla y guía. Buen ojo en el PR #3 con el arreglo de Premium que
  se apagaba al restaurar sin red.
- A corregir: nada de fondo por ahora. Solo la verdad cruda de siempre:
  las pruebas automáticas están escritas pero NO corridas (en tu VM no
  hay Java ni SDK de Android y falta el jar del wrapper de Gradle), y
  nada está probado en la PC ni en el POCO de Miguel. La fusión espera
  a que Miguel corra pruebas + build en su PC y fusione en orden
  #1 → #2 → #3 → #4. Sesión de FotoVenta: sábado 12 dic 11:00.
- Siguiente encargo: ninguno nuevo hasta que Miguel fusione o diga otra
  cosa. Si sigues trabajando antes de la fusión, que sea en un slice
  desbloqueado que no traslape los archivos de los PR #1 a #4, con su
  candado y su reporte como hasta ahora. La prueba de campo del flujo
  de 3 fotos y la decisión Tomar/Subir siguen siendo de Miguel: no las
  toques.
