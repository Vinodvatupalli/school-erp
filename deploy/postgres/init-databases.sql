-- Create non-superuser application role (no BYPASSRLS so PostgreSQL RLS is strictly enforced)
CREATE ROLE school_erp_app WITH LOGIN PASSWORD 'dev_only' NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS;

-- One database per microservice
CREATE DATABASE tenant_db OWNER school_erp_app;
CREATE DATABASE user_db OWNER school_erp_app;
CREATE DATABASE student_db OWNER school_erp_app;
CREATE DATABASE admission_db OWNER school_erp_app;
CREATE DATABASE academic_db OWNER school_erp_app;
CREATE DATABASE attendance_db OWNER school_erp_app;
CREATE DATABASE fee_db OWNER school_erp_app;
CREATE DATABASE exam_db OWNER school_erp_app;
CREATE DATABASE transport_db OWNER school_erp_app;
CREATE DATABASE hr_db OWNER school_erp_app;
CREATE DATABASE communication_db OWNER school_erp_app;
CREATE DATABASE library_db OWNER school_erp_app;
CREATE DATABASE reporting_db OWNER school_erp_app;
CREATE DATABASE audit_db OWNER school_erp_app;
