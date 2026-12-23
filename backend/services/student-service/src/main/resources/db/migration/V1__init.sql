CREATE TABLE students (
    id            uuid PRIMARY KEY,
    tenant_id     uuid NOT NULL,
    school_id     uuid NOT NULL,
    campus_id     uuid,
    section_id    uuid,
    admission_no  varchar(30) NOT NULL,
    first_name    varchar(80) NOT NULL,
    last_name     varchar(80),
    date_of_birth date NOT NULL,
    status        varchar(20) NOT NULL DEFAULT 'ACTIVE',
    version       bigint NOT NULL DEFAULT 0,
    created_at    timestamptz NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, school_id, admission_no)
);

CREATE TABLE guardians (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    student_id  uuid NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    full_name   varchar(120) NOT NULL,
    relation    varchar(40) NOT NULL,
    phone       varchar(30),
    email       varchar(150),
    created_at  timestamptz NOT NULL DEFAULT now()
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

ALTER TABLE students ENABLE ROW LEVEL SECURITY;
ALTER TABLE students FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON students
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE guardians ENABLE ROW LEVEL SECURITY;
ALTER TABLE guardians FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON guardians
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
