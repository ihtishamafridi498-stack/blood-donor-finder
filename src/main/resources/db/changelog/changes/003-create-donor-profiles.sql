--liquibase formatted sql

--changeset ihtisham:003-create-donor-profiles
CREATE TABLE donor_profiles (
                                user_id              uuid          NOT NULL,
                                blood_group          varchar(20)   NOT NULL,
                                city                 varchar(100)  NOT NULL,
                                last_donation_date   date,
                                availability         varchar(20)   NOT NULL DEFAULT 'NOT_AVAILABLE',
                                latitude             double precision,
                                longitude            double precision,
                                location_updated_at  timestamptz,
                                created_at           timestamptz   NOT NULL DEFAULT now(),
                                updated_at           timestamptz   NOT NULL DEFAULT now(),

                                CONSTRAINT pk_donor_profiles        PRIMARY KEY (user_id),
                                CONSTRAINT fk_donor_profiles_user   FOREIGN KEY (user_id) REFERENCES users (id),
                                CONSTRAINT ck_donor_blood_group     CHECK (blood_group IN (
                                                                                           'A_POSITIVE', 'A_NEGATIVE', 'B_POSITIVE', 'B_NEGATIVE',
                                                                                           'AB_POSITIVE', 'AB_NEGATIVE', 'O_POSITIVE', 'O_NEGATIVE')),
                                CONSTRAINT ck_donor_availability    CHECK (availability IN ('AVAILABLE', 'NOT_AVAILABLE')),
                                CONSTRAINT ck_donor_latitude        CHECK (latitude  IS NULL OR latitude  BETWEEN -90 AND 90),
                                CONSTRAINT ck_donor_longitude       CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180)
);

CREATE INDEX idx_donor_search   ON donor_profiles (blood_group, availability, last_donation_date);
CREATE INDEX idx_donor_location ON donor_profiles (latitude, longitude);
--rollback DROP TABLE donor_profiles;