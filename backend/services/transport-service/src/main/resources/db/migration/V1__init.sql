CREATE TABLE routes (
    id         uuid PRIMARY KEY,
    tenant_id  uuid NOT NULL,
    school_id  uuid NOT NULL,
    name       varchar(120) NOT NULL,
    vehicle_no varchar(40) NOT NULL,
    driver_id  uuid,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE vehicles (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    reg_no      varchar(40) NOT NULL,
    capacity    int NOT NULL DEFAULT 40
);

CREATE TABLE trips (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    vehicle_id  uuid NOT NULL,
    lat         double precision NOT NULL,
    lng         double precision NOT NULL,
    recorded_at timestamptz NOT NULL DEFAULT now()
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

ALTER TABLE routes ENABLE ROW LEVEL SECURITY;
ALTER TABLE routes FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON routes USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE vehicles ENABLE ROW LEVEL SECURITY;
ALTER TABLE vehicles FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON vehicles USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE trips ENABLE ROW LEVEL SECURITY;
ALTER TABLE trips FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON trips USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
