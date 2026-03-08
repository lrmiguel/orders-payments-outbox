package com.github.lrmiguel.orders_service.adapters.out.persistence

import com.github.lrmiguel.orders_service.domain.model.OrderStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "orders")
data class OrderJpaEntity(
    @Id
    val id: String,

    @Column(nullable = false)
    val customerId: String,

    @Column(nullable = false, precision = 19, scale = 2)
    val totalAmount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: OrderStatus,

    @Column(nullable = false)
    val createdAt: Instant
)

@Entity
@Table(name = "order_items")
data class OrderItemJpaEntity(
    @Id
    val id: String,

    @Column(nullable = false)
    val orderId: String,

    @Column(nullable = false)
    val productId: String,

    @Column(nullable = false)
    val quantity: Int,

    @Column(nullable = false, precision = 19, scale = 2)
    val unitPrice: BigDecimal
)