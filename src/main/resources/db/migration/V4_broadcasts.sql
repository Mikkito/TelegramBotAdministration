CREATE TABLE broadcasts (
    id UUID PRIMARY KEY,
    channel VARCHAR(20) NOT NULL,
    subject VARCHAR(255),
    body TEXT,
    recipients_query TEXT,
    status VARCHAR(30) NOT NULL,
    scheduled_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL
);