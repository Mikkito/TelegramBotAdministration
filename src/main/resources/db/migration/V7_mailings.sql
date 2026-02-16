create table mailings (
    id uuid primary key,

    type varchar(32) not null,
    channel varchar(32) not null,
    status varchar(32) not null,

    recipient_type varchar(32) not null,
    recipient_params jsonb,

    template_id uuid not null,

    send_at timestamptz,
    cron varchar(255),

    created_at timestamptz,
    updated_at timestamptz,

    constraint fk_mailings_template
        foreign key (template_id)
        references mailing_templates (id)
);