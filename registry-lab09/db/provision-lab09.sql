\set ON_ERROR_STOP on

DO $$
BEGIN
    IF current_database() <> 'postgres' THEN
        RAISE EXCEPTION 'Run this file against the maintenance database postgres.';
    END IF;
END
$$;

SELECT 'CREATE ROLE registry_lab07 LOGIN PASSWORD ''registry-lab07-local'''
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'registry_lab07')
\gexec

DO $$
BEGIN
    IF EXISTS (
        SELECT FROM pg_database
        WHERE datname IN ('registry_lab09_fresh', 'registry_lab09_upgrade')
            AND datdba <> 'registry_lab07'::regrole
    ) THEN
        RAISE EXCEPTION 'A Lab 09 database already exists with a different owner.';
    END IF;
END
$$;

SELECT format('CREATE DATABASE %I OWNER registry_lab07 TEMPLATE template0', target.name)
FROM (VALUES ('registry_lab09_fresh'), ('registry_lab09_upgrade')) AS target(name)
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = target.name)
\gexec
