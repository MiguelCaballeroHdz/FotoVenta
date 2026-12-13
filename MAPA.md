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

## Estado actual (2026-12-13)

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
  ninguna llave** ni se armó versión firmada. Miguel ya aceptó las
  recomendaciones de firma (ver reporte consolidado); solo faltan tres
  datos suyos: identidad definitiva, ciudad/estado del certificado y
  dónde respalda la llave.
- Migración API 36 + Billing 9 (2026-12-13, segundo agente) en la
  rama `segundo-agente/migracion-api36-billing9-2026-12-13`, **sexta
  en la fila tras #1→#5**, sin fusionar: `compileSdk`/`targetSdk`
  36, AGP 8.13.2, Kotlin 2.3.0, Billing 9.2.1, CameraX 1.4.2, ML Kit
  Text Recognition 16.0.1 y Ads 25.5.0; insets de barras del sistema
  para el edge-to-edge obligatorio y empaquetado nativo sin legacy
  para páginas de 16 KB. Build debug + pruebas unitarias verdes en
  la VM del segundo agente (ver reporte); nada probado todavía en la
  PC/POCO de Miguel. El jar del wrapper sigue sin entrar al repo por
  la vía de subida (binario): paso exacto en el reporte.
- **EN PAUSA (2026-12-11, actualizado 2026-12-13):** Miguel aprobó
  preparar el slice de migración; la fusión sigue en pausa hasta sus
  gates. Fila de fusión: PR #1, #2, #3, #4, #5 y #6 (migración),
  todos abiertos y sin fusionar. Si un PR falla, la fila se detiene
  ahí.
- Sesiones semanales: sábados 11:00.

## Siguiente paso

**Miguel decide: continuar / esperar / revisar antes.** La fila
sigue siendo fusionar en orden #1→#5 y después el #6 de migración,
con build/pruebas en su PC y gates en su POCO entre cada paso; si
un PR falla, la fila se detiene ahí. Antes de la versión firmada:
(1) confirmar qué alcance quedó instalado en el POCO y cerrar los
gates por PR; (2) prueba de campo de 3 fotos y decisión
Tomar/Subir; (3) generar el jar del wrapper en su PC (paso exacto
en el reporte de migración) y confirmar que el build reproducible
pasa sin Android Studio; (4) decidir el destino de la rama
`fix/icono-nuevo` (sin recursos de ícono en `main` el build limpio
no enlaza; ver reporte); (5) responder las tres decisiones de
firma pendientes y generar la llave siguiendo `FIRMA.md`;
(6) reclutar a los 12 probadores de la prueba cerrada de Play.
Gates de la migración en el POCO tras fusionar el #6: barras del
sistema sin tapar botones en cámara/resultado, cámara y OCR
reales, banner/interstitial, compra y restauración de Premium, y
arranque sin aviso de páginas de 16 KB. Sin su OK no se empieza
trabajo nuevo.

## Reporte consolidado — 2026-12-11 (pausa, para revisión de Miguel)

### Hice esto (segundo agente, 2026-12-11)

Cuatro slices en ramas aparte, ninguno directo a `main`, en esta
fila de fusión (todos abiertos y **sin fusionar**):

1. [PR #1 — Paquete seguro](https://github.com/MiguelCaballeroHdz/FotoVenta/pull/1):
   el año sale en el título del anuncio (sin duplicarse), limpieza
   automática de fotos propias de más de 7 días y las primeras
   pruebas automáticas del proyecto.
2. [PR #2 — Robustez de lectura de foto (OCR)](https://github.com/MiguelCaballeroHdz/FotoVenta/pull/2):
   la extracción ya no confunde kilometraje, año o WhatsApp con el
   precio; el texto corregido por Miguel manda sobre la lectura
   original; la segunda hoja suma a la descripción sin borrar la
   primera; una foto ilegible o salir a mitad de la lectura ya no
   tumba la pantalla.
3. [PR #3 — Errores y límite diario](https://github.com/MiguelCaballeroHdz/FotoVenta/pull/3):
   el contador del límite diario ya no se pierde al cerrar la app ni
   cuenta doble con doble toque; errores de anuncios, compra,
   guardar y compartir ya avisan en vez de fallar en silencio;
   restaurar la compra sin internet ya no apaga Premium.
4. [PR #4 — Preparación de app firmada](https://github.com/MiguelCaballeroHdz/FotoVenta/pull/4):
   firma de salida opcional y local (sin el archivo de llave de
   Miguel, el build de siempre no cambia), plantilla sin secretos,
   protección para que ninguna llave entre al repo y guía `FIRMA.md`
   paso a paso. **No se generó ni se subió ninguna llave,
   contraseña ni secreto.**

Cada slice dejó su reporte fechado en «Reportes de sesión» de este
MAPA, con hecho / verificado y cómo / pendiente / no probado.

### Decisiones que Miguel ya tomó (2026-12-11)

- Continuar con cada slice, en este orden, mientras él prueba.
- Tarjetas de aprobación juntadas en stack, las más posibles del
  tirón; empujes a la misma rama en serie (lección tras un choque
  de empujes simultáneos en el PR #2).
- **Aceptó las recomendaciones de firma:** Play Store con prueba
  interna primero; inscribirse en Play App Signing; versión 0.1.0
  para la prueba interna y 1.0.0 para la primera pública; llave con
  vigencia de 30 años; contraseñas distintas y fuertes en su gestor
  de contraseñas (nunca por chat ni en el repo); ofuscación apagada
  en la prueba interna y encenderla, probada en el POCO, antes de
  publicar.
- Pausa aquí: revisar el avance desde GitHub antes de seguir.

### Sigue esto

1. Miguel revisa este reporte y los cuatro PR desde GitHub.
2. Sábado 2026-12-12: pruebas/build en su PC y prueba en su POCO;
   fusionar en orden PR #1 → #2 → #3 → #4 si todo pasa. Si algo
   falla, se corrige en la misma rama del PR afectado.
3. Con los tres datos de firma pendientes (abajo), generar la llave
   en su PC según `FIRMA.md`, armar la primera versión firmada y
   probarla instalada en el POCO.
4. Decidir Tomar/Subir con el resultado de la prueba de campo.
5. Sin OK de Miguel, no se empieza ningún slice nuevo.

### Decisiones pendientes de Miguel

1. **Identidad definitiva:** confirmar que el nombre queda
   **FotoVenta** (con su identificador actual) para siempre al
   publicar en Play. Propuesta: se queda.
2. **Ciudad y estado para el certificado.** Propuesta ya aceptada
   en lo demás: organización FotoVenta, alias `fotoventa`, país
   México. Faltan solo ciudad y estado, que no constan y no se
   inventan.
3. **Dónde respalda la llave.** Propuesta: una copia en su PC fuera
   de la carpeta del proyecto y otra en USB o disco que él guarde.
   La llave y las contraseñas nunca van a GitHub ni a ningún chat.
4. **Prueba de campo en el POCO** (flujo completo de 3 fotos) y
   **decisión Tomar/Subir**, sin tocar hasta su palabra.
5. Relacionados de reparto, fuera de estos slices: cuenta de Play
   Console, IDs reales de anuncios, producto de compra en Play y
   revisar el requisito vigente de nivel de API destino de Play.

### NO probado (verdad cruda)

- **Las pruebas automáticas no se corrieron del lado del segundo
  agente:** en su VM no hay Java ni SDK de Android y al repo le
  falta el jar del wrapper de Gradle. Se corren en la PC de Miguel.
- **Nada de los PR #1 a #4 está probado en la PC ni en el POCO de
  Miguel.** El año en el título, la lectura real con hoja impresa y
  manuscrita, el límite al 4.º anuncio, la compra y la versión
  firmada se confirman recién con su build y su POCO.
- No se armó ninguna versión firmada todavía.
- La prueba de campo del flujo de 3 fotos sigue pendiente.

## Pendientes de Miguel

- Build en su PC y pruebas en su POCO (solo él puede hacerlas).
- Decisión **"Tomar o Subir" foto** (la cámara de la app saca peores fotos
  que la del POCO): las opciones están en la checklist; la opción B toca
  SPEC-01 y **no se toca sin su decisión**.

- **Decisiones de firma y reparto** (detalle en `FIRMA.md`): Miguel
  **aceptó las recomendaciones** el 2026-12-11 — Play Store con
  prueba interna primero, Play App Signing, 0.1.0 interna / 1.0.0
  pública, llave de 30 años, contraseñas en su gestor y ofuscación
  apagada en la prueba interna. Solo quedan pendientes los puntos
  3, 5 (ciudad/estado) y 8 de la lista original:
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
