package com.github.lrmiguel.payment_service.application.dto

import java.time.Instant

data class OutboxEventRecord(
    val eventId: String,
    val aggregateType: String,
    val aggregateId: String,
    val eventType: String,
    val payload: String,
    val occurredAt: Instant,
    val correlationId: String?,
    val causationId: String?,
    val schemaVersion: Int
)