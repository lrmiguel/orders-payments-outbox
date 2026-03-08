package com.github.lrmiguel.orders_service.adapters.out.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataOrderRepository : JpaRepository<OrderJpaEntity, String>
interface SpringDataOrderItemRepository : JpaRepository<OrderItemJpaEntity, String> {
    fun findAllByOrderId(orderId: String): List<OrderItemJpaEntity>
    fun deleteAllByOrderId(orderId: String)
}
interface SpringDataOutboxRepository : JpaRepository<OutboxJpaEntity, String>
