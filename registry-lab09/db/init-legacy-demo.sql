\set ON_ERROR_STOP on

BEGIN;
DO $$
BEGIN
    IF current_database() <> 'registry_lab09_demo_source' OR current_user <> 'registry_lab07' THEN
        RAISE EXCEPTION 'Connect to registry_lab09_demo_source as registry_lab07.';
    END IF;
END
$$;
SET LOCAL search_path = public;

SELECT to_regclass('public.students') IS NULL AS needs_init
\gset
\if :needs_init
    \ir ../registry/src/main/resources/db/migration/V1__create_students.sql
    INSERT INTO public.students (id, name, surname, faculty, age) VALUES
        (1, 'Anna', 'Ivanova', 'IT', 20),
        (2, 'Pavel', 'Petrov', 'IT', 22),
        (3, 'Olga', 'Sidorova', 'Math', 21);
    INSERT INTO public.students (name, surname, faculty, age)
    VALUES ('Mira', 'Volkova', 'Math', 23);
\else
    \echo The demo students table already exists. Current rows were left unchanged.
\endif
COMMIT;
