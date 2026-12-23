CREATE TABLE attendance (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    section_id uuid NOT NULL,
    student_id uuid NOT NULL,
    att_date   date NOT NULL,
    status     varchar(20) NOT NULL,
    marked_at  timestamptz NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, section_id, student_id, att_date)
);

CREATE TABLE devices (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    device_key varchar(100) NOT NULL UNIQUE,
    location   varchar(150),
    active     boolean NOT NULL DEFAULT true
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

ALTER TABLE attendance ENABLE ROW LEVEL SECURITY;
ALTER TABLE attendance FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON attendance USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE devices FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON devices USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
