CREATE TABLE bot_messages (
    id UUID PRIMARY KEY,
    tg_chat_id BIGINT NOT NULL,
    user_id UUID REFERENCES users(id),
    direction VARCHAR(10) NOT NULL,
    text TEXT,
    sent_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_bot_messages_chat ON bot_messages(tg_chat_id, sent_at);