--liquibase formatted sql

--changeset ihtisham:007-seed-first-admin
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM users WHERE role = 'ADMIN'
INSERT INTO users (id, name, email, password_hash, role, status)
VALUES (gen_random_uuid(), 'System Admin', '${adminEmail}', '${adminPasswordHash}', 'ADMIN', 'ACTIVE');
--rollback DELETE FROM users WHERE email = '${adminEmail}' AND role = 'ADMIN';