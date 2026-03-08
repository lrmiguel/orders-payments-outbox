package com.github.lrmiguel.payment_service.adapters.out.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "outbox_event")
data class OutboxJpaEntity(
    @Id
    val id: String,

    @Column(nullable = false)
    val aggregateType: String,

    @Column(nullable = false)
    val aggregateId: String,

    @Column(nullable = false)
    val eventType: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val payload: String,

    @Column(nullable = false)
    val occurredAt: Instant,

    @Column
    val correlationId: String?,

    @Column
    val causationId: String?,

    @Column(nullable = false)
    val schemaVersion: Int
)
