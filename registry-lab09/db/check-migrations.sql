\set ON_ERROR_STOP on

BEGIN READ ONLY;
DO $$
BEGIN
    IF current_database() NOT IN ('registry_lab09_fresh', 'registry_lab09_upgrade')
            OR current_user <> 'registry_lab07' THEN
        RAISE EXCEPTION 'Connect to a Lab 09 target database as registry_lab07.';
    END IF;
    IF to_regclass('public.flyway_schema_history') IS NULL THEN
        RAISE EXCEPTION 'Flyway history is missing. Check the startup or baseline log.';
    END IF;
END
$$;

SELECT version, type, description, success
FROM public.flyway_schema_history
ORDER BY installed_rank;

SELECT column_name, is_nullable, character_maximum_length
FROM information_schema.columns
WHERE table_schema = 'public' AND table_name = 'students' AND column_name = 'email';
COMMIT;
