package com.github.lrmiguel.contracts

import java.time.Instant

data class PaymentApproved(
    override val eventId: String,
    override val aggregateType: String = "Payment",
    override val aggregateId: String,
    override val eventType: String = "PaymentApproved",
    override val occurredAt: Instant,
    override val correlationId: String?,
    override val causationId: String?,
    override val schemaVersion: Int = 1,
    val orderId: String
) : DomainEvent
