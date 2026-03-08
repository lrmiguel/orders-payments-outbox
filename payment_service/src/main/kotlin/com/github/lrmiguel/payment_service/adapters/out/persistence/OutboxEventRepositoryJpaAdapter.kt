package com.github.lrmiguel.payment_service.adapters.out.persistence

import com.github.lrmiguel.payment_service.application.dto.OutboxEventRecord
import com.github.lrmiguel.payment_service.application.port.out.OutboxEventRepository

class OutboxEventRepositoryJpaAdapter(
    private val outboxEventRepository: SpringDataOutboxRepository
) : OutboxEventRepository {

    override fun save(record: OutboxEventRecord) {
        outboxEventRepository.save(
            OutboxJpaEntity(
                id = record.eventId,
                aggregateType = record.aggregateType,
                aggregateId = record.aggregateId,
                eventType = record.eventType,
                payload = record.payload,
                occurredAt = record.occurredAt,
                correlationId = record.correlationId,
                causationId = record.causationId,
                schemaVersion = record.schemaVersion,
            )
        )
    }

}