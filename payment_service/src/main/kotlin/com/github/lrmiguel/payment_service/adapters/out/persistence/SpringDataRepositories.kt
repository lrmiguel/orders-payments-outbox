package com.github.lrmiguel.payment_service.adapters.out.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataPaymentRepository : JpaRepository<PaymentJpaEntity, String> {
    fun findByOrderId(orderId: String): List<PaymentJpaEntity>
}
interface SpringDataOutboxRepository : JpaRepository<OutboxJpaEntity, String>
