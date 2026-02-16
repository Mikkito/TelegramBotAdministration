create table mailing_templates (
    id uuid primary key,
    name varchar(255) not null,
    subject varchar(255),
    body text not null,
    created_at timestamptz,
    updated_at timestamptz
);