package com.github.lrmiguel.payment_service.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Payment(
    val id: PaymentId,
    val orderId: String,
    val amount: BigDecimal,
    val status: PaymentStatus,
    val createdAt: Instant
)
