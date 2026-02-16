create table mailing_attachments (
    id uuid primary key,
    mailing_id uuid not null,

    filename varchar(255) not null,
    content_type varchar(100),
    size bigint,
    storage_path text not null,

    constraint fk_attachments_mailing
        foreign key (mailing_id)
        references mailings (id)
        on delete cascade
);