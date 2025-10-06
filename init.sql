-- Database initialization script for Docker
-- This script runs when the PostgreSQL container starts for the first time

-- Create the database if it doesn't exist (usually handled by POSTGRES_DB env var)
-- CREATE DATABASE IF NOT EXISTS moviesdb;

-- Grant additional permissions to the user
GRANT CREATE ON SCHEMA public TO movies_user;
GRANT USAGE ON SCHEMA public TO movies_user;

-- Create sequences if needed (Hibernate will handle this, but just in case)
-- This ensures proper permissions for sequence creation
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO movies_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO movies_user;
