\set ON_ERROR_STOP on

DO $$
BEGIN
    IF current_database() <> 'registry_lab07' OR current_user <> 'registry_lab07' THEN
        RAISE EXCEPTION 'Connect to registry_lab07 as the lab role registry_lab07.';
    END IF;
END
$$;

BEGIN;
SET LOCAL search_path = public;
SELECT to_regclass('public.students') IS NULL AS needs_init
\gset
\if :needs_init
    \ir ../registry/src/main/resources/schema.sql
    \ir ../registry/src/main/resources/data.sql
\else
    \echo Table students already exists; initial rows were left unchanged.
\endif
COMMIT;
