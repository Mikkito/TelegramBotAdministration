CREATE TABLE users (
    id UUID PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    tg_name VARCHAR(255),
    tg_id BIGINT UNIQUE,
    bot_role VARCHAR(50) NOT NULL,
    direction VARCHAR(255),
    application_withdrawn BOOLEAN DEFAULT FALSE,
    role_assigned_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ
);

-- Email
CREATE INDEX idx_users_email ON users (email);

-- Role
CREATE INDEX idx_users_role ON users (role);

-- Telegram ID
CREATE INDEX idx_users_tg_id ON users (tg_id);

-- Telegram name (для ILIKE)
CREATE INDEX idx_users_tg_name_lower ON users (LOWER(tg_name));

-- Phone
CREATE INDEX idx_users_phone ON users (phone_number);

-- Direction
CREATE INDEX idx_users_direction ON users (direction);

-- Application revoked
CREATE INDEX idx_users_application_revoked
    ON users (application_revoked);

-- Active date
CREATE INDEX idx_users_active_at ON users (active_at);

-- FIO search (last_name + first_name)
CREATE INDEX idx_users_fio ON users (LOWER(last_name || ' ' || first_name)
    );
-- For unique
CREATE UNIQUE INDEX ux_users_email_not_null ON users (email) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX ux_users_tg_id_not_null ON users (tg_id) WHERE tg_id IS NOT NULL;
CREATE UNIQUE INDEX ux_users_phone_not_null ON users (phone_number) WHERE phone_number IS NOT NULL;