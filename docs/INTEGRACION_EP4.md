# Documento de integración — WIM 100 EP4

## Flujo de candidatas

1. La UI y `CandidataValidator` validan el formulario.
2. `CandidataRepository` normaliza el correo (`trim` + minúsculas) y consulta Room dentro de una transacción.
3. En alta, un correo que ya existe localmente se rechaza. Retrofit ejecuta POST contra `ms-candidatas` cuando hay cliente remoto disponible.
4. En edición, Room busca el correo excluyendo el ID de la propia candidata. Se permite conservar su correo y se rechaza uno perteneciente a otra fila.
5. Si el backend responde correctamente, el `serverId` se almacena en Room y el estado queda `SYNCED`.
6. Si ocurre un fallo de red (`IOException`), los datos locales permanecen como `PENDING`. Si el backend responde con HTTP 409, se muestra el mensaje de correo duplicado y se revierte el alta local rechazada; en una edición rechazada se restaura la versión anterior. Otros rechazos HTTP tampoco se muestran como guardados/sincronizados.
7. La lista de candidatas informa `SYNCED`, `PENDING`/`LOCAL` o `ERROR` al usuario. Los cambios de estado final también muestran si el PATCH se sincronizó o quedó pendiente; un rechazo HTTP se informa como error.

## Flujo de evaluaciones

1. La evaluación se valida con `EvaluacionValidator`.
2. `CalculadoraPuntaje` calcula el total con pesos 25/25/20/15/15.
3. Room guarda evaluación, puntajes e historial localmente.
4. Si la candidata tiene `serverId`, Retrofit envía la evaluación a `ms-evaluaciones`.
5. El servicio aplica la restricción única `candidata_id + evaluadora_clave`. Para editar se usa PUT con el ID remoto y no POST.
6. La app informa si la evaluación quedó sincronizada, pendiente por conectividad o con error de respuesta. El endpoint de evaluación no implementa DELETE; no se debe afirmar que existe ese CRUD.

## Aislamiento de servicios

`ms-candidatas` y `ms-evaluaciones` usan bases de datos separadas. El segundo servicio mantiene `candidataId` como referencia lógica remota y no depende de una FK de otra base.

## API externa

Nager.Date v4 se consume por un Retrofit independiente (`NagerDateApi`). El perfil carga los feriados de Chile y mantiene estados de carga/error separados. Sus datos no modifican las candidatas, evaluaciones ni Room.

## Consideraciones

- Las URLs por defecto `10.0.2.2` funcionan desde el emulador Android y apuntan al localhost del host. En un teléfono físico se debe configurar una IP LAN y permitir conexiones entrantes en el firewall.
- El permiso `INTERNET` está en el manifiesto principal.
- El tráfico HTTP se habilita únicamente en el manifiesto `debug`; para distribución real se deben usar URLs HTTPS y no publicar servicios de desarrollo.
- La sincronización de arranque y reintentos actuales es best-effort. Para una cola offline garantizada ante cierres abruptos se recomienda incorporar WorkManager como mejora posterior.
