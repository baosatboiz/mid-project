create table if not exists payments (
    payment_id varchar(64) primary key,
    order_id varchar(64) not null unique,
    amount numeric(12, 2) not null,
    payment_method varchar(64) not null,
    status varchar(32) not null,
    transaction_id varchar(128),
    failure_reason varchar(255),
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table if not exists payment_events (
    id bigserial primary key,
    payment_id varchar(64) not null,
    event_type varchar(64) not null,
    description varchar(255) not null,
    created_at timestamptz not null,
    constraint fk_payment_events_payment
        foreign key (payment_id) references payments(payment_id) on delete cascade
);

create index if not exists idx_payment_events_payment_id on payment_events(payment_id);
