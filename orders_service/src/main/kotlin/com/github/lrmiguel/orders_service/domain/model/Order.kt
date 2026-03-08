package com.github.lrmiguel.orders_service.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Order(
    val id: OrderId,
    val customerId: String,
    val items: List<OrderItem>,
    val totalAmount: BigDecimal,
    val status: OrderStatus,
    val createdAt: Instant
) {
    init {
        require(customerId.isNotBlank()) { "customerId cannot be blank" }
        require(items.isNotEmpty()) { "order must contain at least one item" }
        require(totalAmount >= BigDecimal.ZERO) { "totalAmount cannot be negative" }
    }

    fun confirm(): Order {
        require(status == OrderStatus.PENDING_PAYMENT) { "only pending orders can be confirmed" }
        return copy(status = OrderStatus.CONFIRMED)
    }

    fun reject(): Order {
        require(status == OrderStatus.PENDING_PAYMENT) { "only pending orders can be rejected" }
        return copy(status = OrderStatus.REJECTED)
    }

    companion object {
        fun create(
            id: OrderId,
            customerId: String,
            items: List<OrderItem>,
            createdAt: Instant
        ): Order {
            val total = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.lineTotal()}

            return Order(
                id = id,
                customerId = customerId,
                items = items,
                totalAmount = total,
                status = OrderStatus.PENDING_PAYMENT,
                createdAt = createdAt
            )
        }
    }
}
