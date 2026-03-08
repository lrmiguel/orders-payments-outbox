package com.github.lrmiguel.payment_service.adapters.out.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataProcessedMessageRepository : JpaRepository<ProcessedMessageJpaEntity, String>