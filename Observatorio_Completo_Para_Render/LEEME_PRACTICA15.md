# Práctica de Campo 15

La carpeta `Observatorio_Completo_Para_Render` conserva el proyecto original y agrega la solución de analítica y observabilidad.

- **Guía de instalación y evidencias:** `observabilidad/README.md`
- **Informe académico editable y PDF:** `docs/Informe_Practica_Campo_15.docx` y `.pdf`
- **Pruebas técnicas:** `observabilidad/formatos/PRUEBAS_TECNICAS.md`
- **Pruebas con usuarios:** `observabilidad/formatos/PRUEBAS_USUARIO.md`
- **Normalizadores locales de logs:** `observabilidad/herramientas/`
- **Script SQL de la tabla analítica:** `database/15_observabilidad.sql`

El registro de eventos del frontend muestra la ruta (`pagina`) y el control (`accion`) para distinguir, por ejemplo, las exportaciones de `/dashboard` y `/indicadores`. El backend correlaciona las consultas mediante `request_id` cuando el navegador lo envía.

Ejecuta la versión actualizada de `database/15_observabilidad.sql` en Supabase para crear la tabla o añadir las columnas faltantes de forma segura. Conserva las filas existentes. Después, despliega la aplicación; los datos de Dashboard se consultan desde Supabase en el navegador y por eso se registran como eventos Frontend, mientras que Indicadores, Comparaciones y Mapa generan además eventos Backend.

Los archivos de evidencia no contienen resultados simulados: completa las pruebas y el informe con datos reales de tu equipo.
