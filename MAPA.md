# MAPA — FotoVenta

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
  en la rama `fix/icono-nuevo`, **sin fusionar**.
- **Flujo completo de 3 fotos sin probar** todavía.
- Paquete seguro (2026-12-11, segundo agente) en la rama
  `segundo-agente/paquete-seguro-2026-12-11`, PR #1 abierto y **sin
  fusionar**: el año sale en el título del anuncio, limpieza de fotos
  viejas de la caché y primeras pruebas automáticas. Pruebas escritas
  pero **sin correr** (ver reporte); nada probado en PC/POCO.
- Robustez de lectura de foto (2026-12-11, segundo agente) en la rama
  `segundo-agente/ocr-robusto-2026-12-11`, PR abierto y **sin fusionar**,
  detrás del PR #1 en la fila: la extracción OCR ya no confunde
  kilometraje/WhatsApp con precio, el año respeta el rango de SPEC-02,
  el texto corregido manda sobre la lectura original y la segunda hoja
  suma a la descripción sin borrar la primera. Pruebas escritas pero
  **sin correr** (ver reporte); nada probado en PC/POCO.
- Errores y límite diario (2026-12-11, segundo agente) en la rama
  `segundo-agente/errores-limite-diario-2026-12-11`, PR abierto y
  **sin fusionar**, tercero en la fila tras el PR #1 y el PR de
  robustez OCR: límite gratis de 3/día con lógica pura probable y
  guardado síncrono, y errores de ads/compra/compartir ya no
  silenciosos ni con crash. Pruebas escritas pero **sin correr**
  (ver reporte); nada probado en PC/POCO.
- Preparación de app firmada (2026-12-11, segundo agente) en la rama
  `segundo-agente/app-firmada-2026-12-11`, PR abierto y **sin
  fusionar**, cuarta en la fila tras los PR #1, #2 y #3: firma de
  release opcional y local (solo si Miguel crea su
  `keystore.properties`, ignorado por git), plantilla sin secretos,
  `.gitignore` reforzado y guía `FIRMA.md` paso a paso. **No se generó
  ninguna llave** ni se armó versión firmada; faltan las decisiones de
  firma de Miguel (abajo).
- Sesiones semanales: sábados 11:00.

## Siguiente paso

Miguel fusiona en orden los PR #1, #2 y #3 (pruebas/build en PC entre
cada uno, flujo en el POCO) y el PR de preparación de app firmada va
**cuarto** en la fila. En la sesión del sábado 11:00 con la checklist:
correr las pruebas automáticas y el build en PC (verificar el ícono
nuevo) y las 3 pruebas en el POCO en orden (solo foto del carro +
texto manual → anuncio, revisando que el año salga en el título; flujo
completo 3 fotos con OCR de hoja impresa y manuscrita; compartir por
WhatsApp). Reportar: pruebas pasaron/fallaron, build pasó/falló, flujo
1 foto sí/no, OCR sí/no, WhatsApp sí/no, decisión A/B/C. Además,
Miguel decide la firma con la lista numerada de abajo; con eso se
genera la llave en su PC siguiendo `FIRMA.md` y se arma la primera
versión firmada para probarla en el POCO.

## Pendientes de Miguel

- Build en su PC y pruebas en su POCO (solo él puede hacerlas).
- Decisión **"Tomar o Subir" foto** (la cámara de la app saca peores fotos
  que la del POCO): las opciones están en la checklist; la opción B toca
  SPEC-01 y **no se toca sin su decisión**.

- **Decisiones de firma y reparto** (solo Miguel; recomendación del
  segundo agente entre paréntesis, detalle en `FIRMA.md`):
  1. Canal: ¿Play Store o reparto directo del APK? (Play Store, con
     prueba interna primero: el mapa y PLAN.md ya apuntan ahí, y
     Premium/AdMob reales dependen de Play. Directo = instalación
     manual con avisos de Android y compra sin funcionar como en Play.)
  2. Si es Play: ¿inscribirse en Play App Signing? (Sí: Google guarda
     la llave de la app y la de subida se puede restablecer si se
     pierde. Sin eso, perder la llave = no poder actualizar la app.)
  3. ¿Identificador definitivo `com.fotoventa.app` y nombre FotoVenta?
     (Queda fijo para siempre al publicar en Play; confirmarlo antes
     de la primera subida.)
  4. Versión de salida: hoy `0.1.0` código 1. (Prueba interna con esa;
     primera pública `1.0.0` subiendo el código en cada subida.)
  5. Datos del certificado y alias: nombre/organización, ciudad,
     estado, país y nombre del alias. (Datos mínimos y verdaderos; el
     certificado se puede ver en la app repartida. Nada de datos
     personales de más.)
  6. Vigencia de la llave. (30 años; Play exige certificado vigente
     más allá de 2033.)
  7. Contraseñas de almacén y de llave: distintas, fuertes y guardadas
     en su gestor de contraseñas. Nunca por chat ni en el repo.
  8. Dónde vive la llave y su respaldo: fuera del repo, al menos dos
     copias en lugares distintos, y quién más puede acceder.
  9. ¿Ofuscar la versión de release? Hoy está apagado. (Apagado para
     la primera prueba interna; encenderlo y probarlo en el POCO antes
     de publicar, en slice aparte.)
  10. Relacionados de reparto, fuera de este slice: cuenta de Play
      Console, IDs reales de AdMob, producto de Play Billing y revisar
      el requisito vigente de nivel de API destino de Play (hoy API
      34; puede tocar subirlo con prueba en el POCO).

## Reglas propias del proyecto

- Se queda **para autos**, no se generaliza. Genérico de marketplace es
  fase 2, después de probar con una venta real.
- SPEC-01 y SPEC-05 no se tocan sin decisión de Miguel.
- Premium $299 MXN único; no convertirlo en suscripción.
- Las pruebas en dispositivo las hace Miguel; nunca afirmarlas como hechas
  sin su confirmación.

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

(Sin notas todavía.)
