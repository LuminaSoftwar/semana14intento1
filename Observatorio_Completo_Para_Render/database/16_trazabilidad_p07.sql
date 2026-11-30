-- Traza explícita de una consulta de la aplicación en el LOG nativo de PostgreSQL.
-- El Backend llama esta función después de leer agrupaciones y total.
BEGIN;

CREATE OR REPLACE FUNCTION public.obs_traza_consulta_p07(
    p_request_id text,
    p_accion text,
    p_grupos integer
)
RETURNS boolean
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = pg_catalog
AS $$
BEGIN
    IF p_request_id IS NULL OR p_request_id !~ '^[A-Za-z0-9_-]{1,80}$'
       OR p_accion IS NULL
       OR p_accion NOT IN ('consulta_indicador', 'comparar_territorios', 'consulta_mapa')
       OR p_grupos IS NULL OR p_grupos < 0 THEN
        RETURN false;
    END IF;

    RAISE LOG 'obs_p07 request_id=% evento=consulta_sql_observada accion=% grupos=%',
        p_request_id, p_accion, p_grupos;
    RETURN true;
END;
$$;

REVOKE ALL ON FUNCTION public.obs_traza_consulta_p07(text, text, integer)
    FROM PUBLIC, anon, authenticated;
-- El rol propietario postgres conserva la ejecución para la conexión JDBC del proyecto.
COMMIT;
