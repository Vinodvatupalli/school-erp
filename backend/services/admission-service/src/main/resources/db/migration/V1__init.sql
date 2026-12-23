CREATE TABLE enquiries (
    id           uuid PRIMARY KEY,
    tenant_id    uuid NOT NULL,
    school_id    uuid NOT NULL,
    student_name varchar(120) NOT NULL,
    parent_name  varchar(120) NOT NULL,
    phone        varchar(30) NOT NULL,
    grade        varchar(30) NOT NULL,
    status       varchar(20) NOT NULL DEFAULT 'OPEN',
    created_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE applications (
    id            uuid PRIMARY KEY,
    tenant_id     uuid NOT NULL,
    school_id     uuid NOT NULL,
    first_name    varchar(80) NOT NULL,
    last_name     varchar(80),
    date_of_birth date NOT NULL,
    grade         varchar(30) NOT NULL,
    guardian_name varchar(120) NOT NULL,
    status        varchar(20) NOT NULL DEFAULT 'SUBMITTED',
    created_at    timestamptz NOT NULL DEFAULT now()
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

ALTER TABLE enquiries ENABLE ROW LEVEL SECURITY;
ALTER TABLE enquiries FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON enquiries USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE applications ENABLE ROW LEVEL SECURITY;
ALTER TABLE applications FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON applications USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
