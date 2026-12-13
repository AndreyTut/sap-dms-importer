-- Цільова схема для тестового завдання 1.
-- Етап 1: sap_object, dms_object, object_mapping, mapping_issue. Етап 2: outage, import_run, import_issue.
-- Структуру таблиць змінювати не можна (можна додавати індекси та власні допоміжні таблиці).

CREATE TABLE IF NOT EXISTS sap_object (          -- вміст sap_objects.csv
    sap_code     VARCHAR(30)  PRIMARY KEY,
    name         VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS dms_object (          -- вміст dms_objects.csv
    dms_code     VARCHAR(30)  PRIMARY KEY,
    name         VARCHAR(100),
    sap_ref      VARCHAR(60)                     -- як у файлі, без нормалізації
);

CREATE TABLE IF NOT EXISTS object_mapping (
    sap_code     VARCHAR(30)  PRIMARY KEY REFERENCES sap_object(sap_code),
    dms_code     VARCHAR(30)  NOT NULL UNIQUE REFERENCES dms_object(dms_code),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS mapping_issue (
    id           BIGSERIAL    PRIMARY KEY,
    side         VARCHAR(3)   NOT NULL,      -- SAP / DMS: з якого списку об'єкт
    object_code  VARCHAR(30)  NOT NULL,      -- SAP_CODE або DMS_CODE
    code         VARCHAR(40)  NOT NULL,      -- див. перелік кодів в умові завдання
    message      TEXT
);

CREATE TABLE IF NOT EXISTS outage (
    id                 BIGSERIAL    PRIMARY KEY,
    sap_outage_id      VARCHAR(20)  NOT NULL UNIQUE,   -- OUTAGE_ID з SAP
    dms_code           VARCHAR(30)  NOT NULL,          -- ТП у DMS, з object_mapping
    source_tech_place  VARCHAR(60)  NOT NULL,          -- TECH_PLACE з файлу (без пробілів по краях)
    outage_type        VARCHAR(20)  NOT NULL,          -- EMERGENCY / PLANNED / SCHEDULED
    status             VARCHAR(20)  NOT NULL,          -- OPEN / IN_PROGRESS / CLOSED / CANCELLED
    reason_code        VARCHAR(30),                    -- цільовий код причини або NULL
    start_time         TIMESTAMPTZ  NOT NULL,
    end_time           TIMESTAMPTZ,                    -- NULL, якщо відключення триває
    customers          INTEGER,
    comment            TEXT,
    source_changed_at  TIMESTAMPTZ  NOT NULL,          -- CHANGED_AT з файлу
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS import_run (
    id            BIGSERIAL    PRIMARY KEY,
    file_name     VARCHAR(255) NOT NULL,
    started_at    TIMESTAMPTZ  NOT NULL,
    finished_at   TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS import_issue (
    id             BIGSERIAL    PRIMARY KEY,
    run_id         BIGINT       NOT NULL REFERENCES import_run(id),
    record_no      INTEGER,                 -- номер запису у файлі (1 = перший після заголовка)
    sap_outage_id  VARCHAR(20),
    code           VARCHAR(40)  NOT NULL,   -- див. перелік кодів в умові завдання
    message        TEXT
);
