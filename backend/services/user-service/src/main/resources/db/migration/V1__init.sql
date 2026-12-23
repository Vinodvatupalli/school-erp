CREATE TABLE users (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    email       varchar(150) NOT NULL,
    full_name   varchar(150) NOT NULL,
    keycloak_id varchar(80),
    status      varchar(20) NOT NULL DEFAULT 'INVITED',
    created_at  timestamptz NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, email)
);

CREATE TABLE user_roles (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    user_id    uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_name  varchar(40) NOT NULL,
    UNIQUE (user_id, role_name)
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

ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE users FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON users USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE user_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_roles FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON user_roles USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
