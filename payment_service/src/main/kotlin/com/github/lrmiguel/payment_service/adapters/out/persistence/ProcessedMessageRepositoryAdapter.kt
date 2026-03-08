package com.github.lrmiguel.payment_service.adapters.out.persistence

import com.github.lrmiguel.payment_service.application.port.out.ProcessedMessageRepository
import java.time.Instant

class ProcessedMessageRepositoryAdapter(
    private val repo: SpringDataProcessedMessageRepository
) : ProcessedMessageRepository {
    override fun exists(eventId: String): Boolean = repo.existsById(eventId)

    override fun save(eventId: String) {
        repo.save(ProcessedMessageJpaEntity(eventId, Instant.now()))
    }
}