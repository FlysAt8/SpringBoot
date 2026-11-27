\set ON_ERROR_STOP on

DO $$
BEGIN
    IF current_database() <> 'postgres' THEN
        RAISE EXCEPTION 'Run this script against the maintenance database postgres.';
    END IF;
END
$$;

SELECT 'CREATE ROLE registry_lab07 LOGIN PASSWORD ''registry-lab07-local'''
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'registry_lab07')
\gexec

SELECT 'CREATE DATABASE registry_lab07 OWNER registry_lab07'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'registry_lab07')
\gexec

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT FROM pg_database
        WHERE datname = 'registry_lab07' AND datdba = 'registry_lab07'::regrole
    ) THEN
        RAISE EXCEPTION 'An existing registry_lab07 database has a different owner.';
    END IF;
END
$$;
