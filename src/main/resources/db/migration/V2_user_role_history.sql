CREATE TABLE user_role_history (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    bot_role VARCHAR(50) NOT NULL,
    valid_from TIMESTAMPTZ NOT NULL,
    valid_to TIMESTAMPTZ
);

CREATE INDEX idx_role_history_user ON user_role_history(user_id);
CREATE INDEX idx_role_history_valid ON user_role_history(valid_from, valid_to);