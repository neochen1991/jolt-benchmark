create table if not exists payment_snapshots (
    payment_id varchar(128) not null,
    amount numeric(19, 2),
    created_at timestamp
);
