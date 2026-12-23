CREATE TABLE tenants (
    id          uuid PRIMARY KEY,
    name        varchar(150) NOT NULL,
    code        varchar(50) NOT NULL UNIQUE,
    status      varchar(20) NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE schools (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL REFERENCES tenants(id),
    name        varchar(150) NOT NULL,
    code        varchar(50) NOT NULL,
    board       varchar(50),
    timezone    varchar(60) NOT NULL DEFAULT 'Asia/Kolkata',
    status      varchar(20) NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, code)
);

CREATE TABLE campuses (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL REFERENCES schools(id),
    name        varchar(150) NOT NULL,
    address     varchar(300),
    city        varchar(100),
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

ALTER TABLE schools ENABLE ROW LEVEL SECURITY;
ALTER TABLE schools FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON schools
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE campuses ENABLE ROW LEVEL SECURITY;
ALTER TABLE campuses FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON campuses
    USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
