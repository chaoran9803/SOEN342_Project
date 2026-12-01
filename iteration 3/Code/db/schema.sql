CREATE TABLE IF NOT EXISTS clinic_location (
    location_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    address TEXT
);

CREATE TABLE IF NOT EXISTS service (
    service_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    requires_referral INTEGER NOT NULL,
    is_insured INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS resource (
    resource_id TEXT PRIMARY KEY,
    type TEXT NOT NULL CHECK (type IN ('ROOM', 'EQUIPMENT', 'HUMAN_ROLE')),
    name TEXT NOT NULL,
    room_number TEXT,
    role_name TEXT
);

CREATE TABLE IF NOT EXISTS specialty (
    name TEXT PRIMARY KEY COLLATE NOCASE
);

CREATE TABLE IF NOT EXISTS professional (
    professional_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    license_number TEXT,
    type TEXT
);

CREATE TABLE IF NOT EXISTS professional_specialty (
    professional_id TEXT NOT NULL REFERENCES professional (professional_id),
    specialty_name TEXT NOT NULL REFERENCES specialty (name),
    PRIMARY KEY (professional_id, specialty_name)
);

CREATE TABLE IF NOT EXISTS availability_slot (
    slot_id TEXT PRIMARY KEY,
    professional_id TEXT NOT NULL REFERENCES professional (professional_id),
    location_id TEXT NOT NULL REFERENCES clinic_location (location_id),
    date TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL,
    CHECK (start_time < end_time)
);

CREATE TABLE IF NOT EXISTS patient (
    patient_id TEXT PRIMARY KEY,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    date_of_birth TEXT,
    phone TEXT,
    ramq_number TEXT
);

CREATE TABLE IF NOT EXISTS referral (
    referral_id TEXT PRIMARY KEY,
    patient_id TEXT NOT NULL REFERENCES patient (patient_id),
    specialty_name TEXT NOT NULL REFERENCES specialty (name),
    clinical_reason TEXT,
    priority TEXT,
    status TEXT NOT NULL,
    referring_professional TEXT NOT NULL DEFAULT 'Unknown'
);

CREATE TABLE IF NOT EXISTS appointment (
    appointment_id TEXT PRIMARY KEY,
    patient_id TEXT NOT NULL REFERENCES patient (patient_id),
    professional_id TEXT NOT NULL REFERENCES professional (professional_id),
    service_id TEXT NOT NULL REFERENCES service (service_id),
    slot_id TEXT NOT NULL REFERENCES availability_slot (slot_id),
    referral_id TEXT REFERENCES referral (referral_id),
    status TEXT NOT NULL CHECK (status IN ('BOOKED', 'CONFIRMED', 'ARRIVED', 'CANCELLED', 'COMPLETED')),
    notes TEXT
);

CREATE TABLE IF NOT EXISTS appointment_resource (
    appointment_id TEXT NOT NULL REFERENCES appointment (appointment_id),
    resource_id TEXT NOT NULL REFERENCES resource (resource_id),
    PRIMARY KEY (appointment_id, resource_id)
);

CREATE TABLE IF NOT EXISTS waitlist_entry (
    entry_id TEXT PRIMARY KEY,
    patient_id TEXT NOT NULL REFERENCES patient (patient_id),
    professional_id TEXT REFERENCES professional (professional_id),
    specialty_name TEXT,
    start_date TEXT,
    end_date TEXT,
    priority INTEGER NOT NULL CHECK (priority >= 1),
    requested_on TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('WAITING', 'BOOKED', 'REMOVED')),
    CHECK (professional_id IS NOT NULL OR specialty_name IS NOT NULL)
);

INSERT OR IGNORE INTO clinic_location VALUES ('L1', 'Main Clinic', 'Montreal');

INSERT OR IGNORE INTO service VALUES ('SV1', 'General consultation', 0, 1);
INSERT OR IGNORE INTO service VALUES ('SV2', 'Specialist consultation', 1, 1);
INSERT OR IGNORE INTO service VALUES ('SV3', 'Private consultation', 0, 0);

INSERT OR IGNORE INTO resource VALUES ('RS1', 'ROOM', 'Examination Room 1', '101', NULL);
INSERT OR IGNORE INTO resource VALUES ('RS2', 'ROOM', 'Examination Room 2', '102', NULL);
INSERT OR IGNORE INTO resource VALUES ('RS3', 'ROOM', 'Procedure Room', '201', NULL);
INSERT OR IGNORE INTO resource VALUES ('RS4', 'EQUIPMENT', 'ECG Machine', NULL, NULL);
INSERT OR IGNORE INTO resource VALUES ('RS5', 'EQUIPMENT', 'Ultrasound Machine', NULL, NULL);
INSERT OR IGNORE INTO resource VALUES ('RS6', 'HUMAN_ROLE', 'Nurse', NULL, 'Nurse');
INSERT OR IGNORE INTO resource VALUES ('RS7', 'HUMAN_ROLE', 'Medical Assistant', NULL, 'Medical Assistant');
