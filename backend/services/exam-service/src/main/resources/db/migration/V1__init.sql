CREATE TABLE exams (
    id           uuid PRIMARY KEY,
    tenant_id    uuid NOT NULL,
    school_id    uuid NOT NULL,
    name         varchar(120) NOT NULL,
    max_marks    int NOT NULL DEFAULT 100,
    published    boolean NOT NULL DEFAULT false,
    created_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE marks (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    exam_id    uuid NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    student_id uuid NOT NULL,
    subject    varchar(80) NOT NULL,
    score      numeric(6,2) NOT NULL,
    grade      varchar(5) NOT NULL,
    UNIQUE (exam_id, student_id, subject)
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

ALTER TABLE exams ENABLE ROW LEVEL SECURITY;
ALTER TABLE exams FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON exams USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE marks ENABLE ROW LEVEL SECURITY;
ALTER TABLE marks FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON marks USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
