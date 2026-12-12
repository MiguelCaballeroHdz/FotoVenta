# MAPA — FotoVenta

> EN CURSO: paquete seguro FotoVenta — segundo agente — 2026-12-11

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
- Sesiones semanales: sábados 11:00.

## Siguiente paso

Sesión del sábado 11:00 con la checklist: build en PC (verificar el ícono
nuevo) y las 3 pruebas en el POCO en orden (solo foto del carro + texto
manual → anuncio; flujo completo 3 fotos con OCR de hoja impresa y
manuscrita; compartir por WhatsApp). Reportar: build pasó/falló, flujo
1 foto sí/no, OCR sí/no, WhatsApp sí/no, decisión A/B/C.

## Pendientes de Miguel

- Build en su PC y pruebas en su POCO (solo él puede hacerlas).
- Decisión **"Tomar o Subir" foto** (la cámara de la app saca peores fotos
  que la del POCO): las opciones están en la checklist; la opción B toca
  SPEC-01 y **no se toca sin su decisión**.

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

(Sin reportes todavía. El primer agente que trabaje aquí deja el suyo.)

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
