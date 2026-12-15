\set ON_ERROR_STOP on

DO $$
BEGIN
    IF current_database() <> 'postgres' THEN
        RAISE EXCEPTION 'Run this file against the maintenance database postgres.';
    END IF;
    IF to_regrole('registry_lab07') IS NULL THEN
        RAISE EXCEPTION 'Run db/provision-lab09.sql first.';
    END IF;
    IF EXISTS (
        SELECT FROM pg_database
        WHERE datname = 'registry_lab09_demo_source' AND datdba <> 'registry_lab07'::regrole
    ) THEN
        RAISE EXCEPTION 'The demo source database has a different owner.';
    END IF;
END
$$;

SELECT 'CREATE DATABASE registry_lab09_demo_source OWNER registry_lab07 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'registry_lab09_demo_source')
\gexec
