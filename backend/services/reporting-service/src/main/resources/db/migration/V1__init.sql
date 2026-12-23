CREATE TABLE fee_due_models (
    invoice_id uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    student_id uuid NOT NULL,
    net_amount numeric(12,2) NOT NULL,
    status     varchar(20) NOT NULL DEFAULT 'PENDING',
    updated_at timestamptz NOT NULL DEFAULT now()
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

ALTER TABLE fee_due_models ENABLE ROW LEVEL SECURITY;
ALTER TABLE fee_due_models FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON fee_due_models USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
