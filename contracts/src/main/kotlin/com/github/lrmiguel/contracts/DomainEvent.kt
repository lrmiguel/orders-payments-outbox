package com.github.lrmiguel.contracts

import java.time.Instant

interface DomainEvent {
    val eventId: String
    val aggregateType: String
    val aggregateId: String
    val eventType: String
    val occurredAt: Instant
    val correlationId: String?
    val causationId: String?
    val schemaVersion: Int
}