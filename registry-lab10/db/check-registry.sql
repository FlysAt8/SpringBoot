\set ON_ERROR_STOP on

BEGIN ISOLATION LEVEL REPEATABLE READ READ ONLY;
DO $$
BEGIN
    IF current_database() NOT IN ('registry_lab09_fresh', 'registry_lab09_upgrade',
            'registry_lab10_fresh', 'registry_lab10_upgrade') OR current_user <> 'registry_lab07' THEN
        RAISE EXCEPTION 'Connect to a Lab 09 or Lab 10 registry as registry_lab07.';
    END IF;
    IF to_regclass('public.flyway_schema_history') IS NULL THEN
        RAISE EXCEPTION 'Flyway history is missing. Start by completing Lab 09.';
    END IF;
    IF (SELECT count(*) FROM public.flyway_schema_history
            WHERE success AND version = '1' AND type IN ('SQL', 'BASELINE')) <> 1
            OR (SELECT count(*) FROM public.flyway_schema_history
                WHERE success AND version = '2' AND type = 'SQL') <> 1
            OR (SELECT count(*) FROM public.flyway_schema_history) <> 2 THEN
        RAISE EXCEPTION 'Expected successful Flyway versions 1 and 2 from Lab 09.';
    END IF;
    IF NOT EXISTS (
        SELECT FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'students' AND column_name = 'email'
            AND data_type = 'character varying' AND character_maximum_length = 254 AND is_nullable = 'YES'
    ) OR pg_get_serial_sequence('public.students', 'id') IS NULL THEN
        RAISE EXCEPTION 'Expected the optional students.email column and the student ID sequence.';
    END IF;
END
$$;

SELECT count(*) AS students, min(id) AS first_id, max(id) AS last_id,
    md5(coalesce(jsonb_agg(jsonb_build_array(id, name, surname, faculty, age, email)
        ORDER BY id)::text, '[]')) AS snapshot
FROM public.students;

-- Read sequence state without advancing the next ID.
SELECT format('SELECT last_value, is_called FROM %s', pg_get_serial_sequence('public.students', 'id'))
\gexec

SELECT version, type, description, checksum, success
FROM public.flyway_schema_history
ORDER BY installed_rank;
COMMIT;
