--liquibase formatted sql

--changeset ihtisham:004-create-blood-requests
CREATE TABLE blood_requests (
                                id            uuid         NOT NULL,
                                requester_id  uuid         NOT NULL,
                                donor_id      uuid         NOT NULL,
                                hospital_id   bigint       NOT NULL,
                                blood_group   varchar(20)  NOT NULL,
                                urgency       varchar(20)  NOT NULL DEFAULT 'NORMAL',
                                status        varchar(20)  NOT NULL DEFAULT 'PENDING',
                                expires_at    timestamptz  NOT NULL,
                                responded_at  timestamptz,
                                completed_at  timestamptz,
                                version       bigint       NOT NULL DEFAULT 0,
                                created_at    timestamptz  NOT NULL DEFAULT now(),
                                updated_at    timestamptz  NOT NULL DEFAULT now(),

                                CONSTRAINT pk_blood_requests            PRIMARY KEY (id),
                                CONSTRAINT fk_blood_requests_requester  FOREIGN KEY (requester_id) REFERENCES users (id),
                                CONSTRAINT fk_blood_requests_donor      FOREIGN KEY (donor_id)     REFERENCES donor_profiles (user_id),
                                CONSTRAINT fk_blood_requests_hospital   FOREIGN KEY (hospital_id)  REFERENCES hospitals (id),
                                CONSTRAINT ck_blood_requests_not_self   CHECK (requester_id <> donor_id),
                                CONSTRAINT ck_blood_requests_group      CHECK (blood_group IN (
                                                                                               'A_POSITIVE', 'A_NEGATIVE', 'B_POSITIVE', 'B_NEGATIVE',
                                                                                               'AB_POSITIVE', 'AB_NEGATIVE', 'O_POSITIVE', 'O_NEGATIVE')),
                                CONSTRAINT ck_blood_requests_urgency    CHECK (urgency IN ('NORMAL', 'URGENT', 'CRITICAL')),
                                CONSTRAINT ck_blood_requests_status     CHECK (status IN (
                                                                                          'PENDING', 'ACCEPTED', 'DECLINED', 'COMPLETED', 'CANCELLED', 'EXPIRED'))
);

CREATE INDEX idx_blood_requests_donor_status       ON blood_requests (donor_id, status);
CREATE INDEX idx_blood_requests_requester_created  ON blood_requests (requester_id, created_at DESC);
CREATE INDEX idx_blood_requests_status_expires     ON blood_requests (status, expires_at);

-- Stops duplicate open requests from the same requester to the same donor
CREATE UNIQUE INDEX uk_blood_requests_open_pair
    ON blood_requests (requester_id, donor_id)
    WHERE status IN ('PENDING', 'ACCEPTED');
--rollback DROP TABLE blood_requests;