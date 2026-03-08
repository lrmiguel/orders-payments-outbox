alter table payments
    add constraint uq_payments_order_id unique (order_id);