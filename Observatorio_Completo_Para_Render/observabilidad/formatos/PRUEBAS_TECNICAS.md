# Matriz de pruebas técnicas

Completar únicamente después de ejecutar la prueba en desarrollo. Resultado permitido: detectado, no detectado o no aplicable. Adjuntar evidencia identificada, sin datos personales.

| Código | Procedimiento | Resultado esperado | Resultado real | Evidencia / observación |
|---|---|---|---|---|
| P01 Interacción Frontend | Abrir Indicadores y Dashboard; cambiar filtros, consultar y descargar CSV en cada página. Revisar Network, panel de administración y GA4 Tiempo real. | Registrar los eventos esperados una vez por acción, con ruta y control (`/indicadores` o `/dashboard`); sin valores personales ni filtros. | Pendiente |  |
| P02 HTTP exitoso | En desarrollo, ejecutar una consulta válida y revisar respuesta Network y Access LOG. | Estado 200 y ruta/método presentes en Access LOG. | Pendiente |  |
| P03 Error HTTP controlado | En desarrollo, solicitar `/ruta-inexistente` y revisar estado en Network y Access LOG. | Estado 404; el Error LOG puede no generar error de aplicación porque el 404 es controlado. | Pendiente |  |
| P04 Backend exitoso | Consultar Indicadores, Comparaciones y Mapa con filtros válidos; revisar `obs_telemetria_eventos` con fuente `backend`. | `consulta_iniciada` y `consulta_exitosa`, con ruta y request ID cuando se envía. Las consultas directas a Supabase desde Dashboard solo generan evento Frontend. | Pendiente |  |
| P05 Validación Backend fallida | En desarrollo, enviar parámetro inválido, por ejemplo `desde=2026`, a `/api/consultas/datos`. | HTTP de error y evento `validacion_fallida`; no registrar el valor del parámetro. | Pendiente |  |
| P06 Operación registrada en SGBD | Ejecutar una consulta controlada; revisar la fuente nativa de logs de PostgreSQL disponible para el proyecto. | Evidencia de registro del motor o constancia de restricción del proveedor; registrar nombre y hora. | Pendiente |  |
| P07 Trazabilidad integral | Realizar una consulta válida con herramientas abiertas; enlazar Frontend, Access LOG, eventos Backend y registro nativo PostgreSQL por request ID y ventana temporal. | Relación documentada; si PostgreSQL no contiene request ID, marcar asociación aproximada por hora. | Pendiente |  |

No se marca ninguna prueba como ejecutada por anticipado. Evitar activar logs generales o de consultas completas en producción.
