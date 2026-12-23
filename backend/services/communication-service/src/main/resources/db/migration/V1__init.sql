CREATE TABLE templates (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    channel    varchar(20) NOT NULL,
    code       varchar(60) NOT NULL,
    body       text NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE messages (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    channel    varchar(20) NOT NULL,
    recipient  varchar(150) NOT NULL,
    subject    varchar(150),
    body       text NOT NULL,
    status     varchar(20) NOT NULL DEFAULT 'QUEUED',
    created_at timestamptz NOT NULL DEFAULT now()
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

ALTER TABLE templates ENABLE ROW LEVEL SECURITY;
ALTER TABLE templates FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON templates USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON messages USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
