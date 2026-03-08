package com.github.lrmiguel.orders_service.domain.events

import com.github.lrmiguel.contracts.DomainEvent
import java.time.Instant

data class OrderConfirmed(
    override val eventId: String,
    override val aggregateType: String = "Order",
    override val aggregateId: String,
    override val eventType: String = "OrderConfirmed",
    override val occurredAt: Instant,
    override val correlationId: String?,
    override val causationId: String?,
    override val schemaVersion: Int = 1,
): DomainEvent
