CREATE TABLE attachments (
    id UUID PRIMARY KEY,
    file_name VARCHAR(255),
    url TEXT NOT NULL,
    content_type VARCHAR(100),
    broadcast_id UUID REFERENCES broadcasts(id)
);