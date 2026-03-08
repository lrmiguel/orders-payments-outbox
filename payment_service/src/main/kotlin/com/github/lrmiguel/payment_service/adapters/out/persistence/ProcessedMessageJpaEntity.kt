package com.github.lrmiguel.payment_service.adapters.out.persistence

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "processed_message")
class ProcessedMessageJpaEntity (
    @Id
    val eventId: String,
    val processedAt: Instant
)