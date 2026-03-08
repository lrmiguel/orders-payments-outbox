create table if not exists payments (
    id varchar(100) primary key,
    order_id varchar(100) not null,
    amount numeric(19,2) not null,
    status varchar(50) not null,
    created_at timestamptz not null,
    processed_at timestamptz
);

create table if not exists outbox_event (
    id varchar(100) primary key,
    aggregate_type varchar(100) not null,
    aggregate_id varchar(100) not null,
    event_type varchar(100) not null,
    payload text not null,
    occurred_at timestamptz not null,
    correlation_id varchar(100),
    causation_id varchar(100),
    schema_version int not null
);

create index if not exists idx_payments_order_id
    on payments(order_id);

create index if not exists idx_outbox_aggregate_id
    on outbox_event(aggregate_id);

create index if not exists idx_outbox_event_type
    on outbox_event(event_type);