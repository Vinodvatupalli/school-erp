CREATE TABLE classes (
    id            uuid PRIMARY KEY,
    tenant_id     uuid NOT NULL,
    school_id     uuid NOT NULL,
    academic_year varchar(20) NOT NULL,
    name          varchar(60) NOT NULL,
    created_at    timestamptz NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, school_id, academic_year, name)
);

CREATE TABLE sections (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    class_id   uuid NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    name       varchar(30) NOT NULL,
    capacity   int NOT NULL DEFAULT 40
);

CREATE TABLE timetable_slots (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    section_id  uuid NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    day_of_week varchar(15) NOT NULL,
    period_no   int NOT NULL,
    subject     varchar(80) NOT NULL,
    teacher_id  uuid
);

CREATE TABLE enrolments (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    student_id  uuid NOT NULL,
    section_id  uuid,
    enrolled_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE outbox_events (
    id           uuid PRIMARY KEY,
    tenant_id    uuid NOT NULL,
    topic        varchar(120) NOT NULL,
    aggregate_id varchar(80) NOT NULL,
    payload      text NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now(),
    published_at timestamptz
);

CREATE TABLE processed_events (
    event_id     uuid PRIMARY KEY,
    processed_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE classes ENABLE ROW LEVEL SECURITY;
ALTER TABLE classes FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON classes USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE sections ENABLE ROW LEVEL SECURITY;
ALTER TABLE sections FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON sections USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE timetable_slots ENABLE ROW LEVEL SECURITY;
ALTER TABLE timetable_slots FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON timetable_slots USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE enrolments ENABLE ROW LEVEL SECURITY;
ALTER TABLE enrolments FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON enrolments USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
