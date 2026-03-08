package com.github.lrmiguel.contracts

import java.math.BigDecimal
import java.time.Instant

data class OrderCreated(
    override val eventId: String,
    override val aggregateType: String = "Order",
    override val aggregateId: String,
    override val eventType: String = "OrderCreated",
    override val occurredAt: Instant,
    override val correlationId: String?,
    override val causationId: String?,
    override val schemaVersion: Int = 1,
    val customerId: String,
    val totalAmount: BigDecimal?
): DomainEvent