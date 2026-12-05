--liquibase formatted sql

--changeset ihtisham:008-seed-hospitals
INSERT INTO hospitals (name, address, city, latitude, longitude, is_active)
VALUES
('Lady Reading Hospital', 'Soekarno Chowk, Peshawar', 'Peshawar', 34.0035, 71.5666, true),
('Khyber Teaching Hospital', 'University Road, Peshawar', 'Peshawar', 34.0013, 71.4843, true),
('Hayatabad Medical Complex', 'Phase 4, Hayatabad, Peshawar', 'Peshawar', 33.9945, 71.4391, true),
('Northwest General Hospital', 'Sector A-3, Phase 5, Hayatabad, Peshawar', 'Peshawar', 33.9783, 71.4254, true),
('Rehman Medical Institute', 'Phase 5, Hayatabad, Peshawar', 'Peshawar', 33.9753, 71.4207, true),
('Pakistan Institute of Medical Sciences (PIMS)', 'G-8/3, Islamabad', 'Islamabad', 33.7066, 73.0507, true),
('Shifa International Hospital', 'H-8/4, Islamabad', 'Islamabad', 33.6779, 73.0795, true),
('Polyclinic Hospital', 'G-6, Islamabad', 'Islamabad', 33.7028, 73.0804, true);
--rollback DELETE FROM hospitals WHERE name IN ('Lady Reading Hospital','Khyber Teaching Hospital','Hayatabad Medical Complex','Northwest General Hospital','Rehman Medical Institute','Pakistan Institute of Medical Sciences (PIMS)','Shifa International Hospital','Polyclinic Hospital');