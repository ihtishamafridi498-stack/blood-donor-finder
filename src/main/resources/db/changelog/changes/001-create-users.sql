--liquibase formatted sql

--changeset ihtisham:001-create-users
CREATE TABLE users (
                       id             uuid          NOT NULL,
                       name           varchar(100)  NOT NULL,
                       email          varchar(255),
                       phone          varchar(20),
                       password_hash  varchar(100)  NOT NULL,
                       role           varchar(20)   NOT NULL DEFAULT 'USER',
                       status         varchar(20)   NOT NULL DEFAULT 'ACTIVE',
                       created_at     timestamptz   NOT NULL DEFAULT now(),
                       updated_at     timestamptz   NOT NULL DEFAULT now(),

                       CONSTRAINT pk_users          PRIMARY KEY (id),
                       CONSTRAINT uk_users_email    UNIQUE (email),
                       CONSTRAINT uk_users_phone    UNIQUE (phone),
                       CONSTRAINT ck_users_contact  CHECK (email IS NOT NULL OR phone IS NOT NULL),
                       CONSTRAINT ck_users_role     CHECK (role IN ('USER', 'ADMIN')),
                       CONSTRAINT ck_users_status   CHECK (status IN ('ACTIVE', 'BLOCKED'))
);
--rollback DROP TABLE users;