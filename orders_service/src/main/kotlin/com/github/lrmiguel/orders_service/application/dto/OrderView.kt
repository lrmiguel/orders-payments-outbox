package com.github.lrmiguel.orders_service.application.dto

import com.github.lrmiguel.orders_service.domain.model.OrderStatus
import java.math.BigDecimal
import java.time.Instant

data class OrderView(
    val orderId: String,
    val customerId: String,
    val totalAmount: BigDecimal,
    val status: OrderStatus,
    val createdAt: Instant
)
