\set ON_ERROR_STOP on

BEGIN ISOLATION LEVEL REPEATABLE READ READ ONLY;
SELECT count(*) AS students, min(id) AS first_id, max(id) AS last_id,
    md5(coalesce(jsonb_agg(jsonb_build_array(id, name, surname, faculty, age) ORDER BY id)::text, '[]'))
        AS snapshot
FROM public.students;

-- Read sequence state without calling nextval or advancing the next ID.
SELECT format('SELECT last_value, is_called FROM %s', pg_get_serial_sequence('public.students', 'id'))
\gexec
COMMIT;
