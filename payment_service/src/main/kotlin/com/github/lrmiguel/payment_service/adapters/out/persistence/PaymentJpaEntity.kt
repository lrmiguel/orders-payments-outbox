package com.github.lrmiguel.payment_service.adapters.out.persistence

import com.github.lrmiguel.payment_service.domain.model.PaymentStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "payments")
data class PaymentJpaEntity (
    @Id
    val id: String,

    @Column(nullable = false)
    val orderId: String,

    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val status: PaymentStatus,

    @Column(nullable = false)
    val createdAt: Instant
)
