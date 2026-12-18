\set ON_ERROR_STOP on

BEGIN READ ONLY;
DO $$
BEGIN
    IF current_database() NOT IN ('registry_lab10_fresh', 'registry_lab10_upgrade')
            OR current_user <> 'registry_lab07' THEN
        RAISE EXCEPTION 'Connect to a Lab 10 target database as registry_lab07.';
    END IF;
    IF EXISTS (
        SELECT FROM pg_database
        WHERE datname = current_database() AND datdba <> 'registry_lab07'::regrole
    ) THEN
        RAISE EXCEPTION 'The Lab 10 database has a different owner.';
    END IF;
    IF EXISTS (SELECT FROM pg_class WHERE relnamespace = 'public'::regnamespace)
            OR EXISTS (SELECT FROM pg_proc WHERE pronamespace = 'public'::regnamespace)
            OR EXISTS (SELECT FROM pg_type WHERE typnamespace = 'public'::regnamespace)
            OR EXISTS (
                SELECT FROM pg_namespace
                WHERE nspname NOT IN ('public', 'information_schema') AND nspname !~ '^pg_'
            ) THEN
        RAISE EXCEPTION 'Target % is not empty. Stop before running the restore or first startup.',
            current_database();
    END IF;
END
$$;
SELECT current_database() AS database, 'empty' AS status;
COMMIT;
