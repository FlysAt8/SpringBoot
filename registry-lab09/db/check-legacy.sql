\set ON_ERROR_STOP on

BEGIN READ ONLY;
DO $$
DECLARE
    definitions text[];
BEGIN
    IF current_database() NOT IN ('registry_lab07', 'registry_lab09_demo_source',
            'registry_lab09_upgrade') OR current_user <> 'registry_lab07' THEN
        RAISE EXCEPTION 'Connect to the original registry or its Lab 09 copy as registry_lab07.';
    END IF;
    IF to_regclass('public.flyway_schema_history') IS NOT NULL THEN
        RAISE EXCEPTION 'This database already has Flyway history.';
    END IF;
    IF NOT EXISTS (
        SELECT FROM pg_class
        WHERE oid = to_regclass('public.students') AND relkind = 'r'
    ) THEN
        RAISE EXCEPTION 'Expected table public.students is missing.';
    END IF;

    SELECT array_agg(concat_ws(':', column_name, data_type, character_maximum_length,
        is_nullable, identity_generation, identity_start, identity_increment)
        ORDER BY ordinal_position)
    INTO definitions
    FROM information_schema.columns
    WHERE table_schema = 'public' AND table_name = 'students';
    IF definitions IS DISTINCT FROM ARRAY[
        'id:bigint:NO:BY DEFAULT:4:1',
        'name:character varying:60:NO',
        'surname:character varying:60:NO',
        'faculty:character varying:40:NO',
        'age:integer:NO'
    ] THEN
        RAISE EXCEPTION 'Columns in public.students differ from the Lab 07 schema expected by V1.';
    END IF;

    IF pg_get_serial_sequence('public.students', 'id') IS NULL
            OR NOT EXISTS (
                SELECT FROM pg_constraint
                WHERE conrelid = 'public.students'::regclass AND contype = 'p'
                    AND conkey = ARRAY[1]::smallint[]
            ) OR NOT EXISTS (
                SELECT FROM pg_constraint
                WHERE conrelid = 'public.students'::regclass AND contype = 'c'
                    AND convalidated
                    AND regexp_replace(pg_get_expr(conbin, conrelid), '[[:space:]()]', '', 'g')
                        = 'age>=16ANDage<=100'
            ) THEN
        RAISE EXCEPTION 'Expected ID sequence, primary key or age check is missing from public.students.';
    END IF;
END
$$;
SELECT current_database() AS database, 'matches V1 and has no Flyway history' AS status;
COMMIT;
