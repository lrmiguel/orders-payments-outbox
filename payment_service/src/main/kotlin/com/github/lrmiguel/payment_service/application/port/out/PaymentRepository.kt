package com.github.lrmiguel.payment_service.application.port.out

import com.fasterxml.jackson.databind.JsonNode
import com.github.lrmiguel.payment_service.domain.model.Payment

interface PaymentRepository {
    fun save(payment: Payment): Payment
    fun findByOrderId(orderId: String): List<Payment>
}