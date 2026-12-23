CREATE TABLE books (
    id               uuid PRIMARY KEY,
    tenant_id        uuid NOT NULL,
    school_id        uuid NOT NULL,
    isbn             varchar(30) NOT NULL,
    title            varchar(200) NOT NULL,
    author           varchar(120),
    available_copies int NOT NULL DEFAULT 1
);

CREATE TABLE loans (
    id          uuid PRIMARY KEY,
    tenant_id   uuid NOT NULL,
    school_id   uuid NOT NULL,
    book_id     uuid NOT NULL REFERENCES books(id),
    borrower_id uuid NOT NULL,
    due_date    date NOT NULL,
    returned_at timestamptz,
    fine_amount numeric(10,2) NOT NULL DEFAULT 0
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

ALTER TABLE books ENABLE ROW LEVEL SECURITY;
ALTER TABLE books FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON books USING (tenant_id = current_setting('app.tenant_id', true)::uuid);

ALTER TABLE loans ENABLE ROW LEVEL SECURITY;
ALTER TABLE loans FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON loans USING (tenant_id = current_setting('app.tenant_id', true)::uuid);
