CREATE TABLE fee_plans (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    name       varchar(120) NOT NULL,
    amount     numeric(12,2) NOT NULL,
    currency   varchar(10) NOT NULL DEFAULT 'INR',
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE invoices (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    student_id  uuid NOT NULL,
    title       varchar(150) NOT NULL,
    amount      numeric(12,2) NOT NULL,
    discount    numeric(12,2) NOT NULL DEFAULT 0,
    net_amount  numeric(12,2) NOT NULL,
    due_date    date NOT NULL,
    status      varchar(20) NOT NULL DEFAULT 'PENDING',
    created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE payments (
    id           uuid PRIMARY KEY,
    tenant_id    uuid NOT NULL,
    school_id    uuid NOT NULL,
    invoice_id   uuid NOT NULL REFERENCES invoices(id),
    provider     varchar(40) NOT NULL,
    external_ref varchar(100) UNIQUE,
    amount       numeric(12,2) NOT NULL,
    status       varchar(20) NOT NULL DEFAULT 'CREATED',
    created_at   timestamptz NOT NULL DEFAULT now()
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

ALTER TABLE fee_plans ENABLE ROW LEVEL SECURITY;
ALTER TABLE fee_plans FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON fee_plans USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE invoices ENABLE ROW LEVEL SECURITY;
ALTER TABLE invoices FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON invoices USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE payments ENABLE ROW LEVEL SECURITY;
ALTER TABLE payments FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON payments USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
