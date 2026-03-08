package com.github.lrmiguel.orders_service.adapters.`in`.messaging

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.orders_service.application.port.`in`.ConfirmOrderUseCase
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class PaymentApprovedConsumer(
    private val confirmOrderUseCase: ConfirmOrderUseCase,
    private val objectMapper: ObjectMapper
) {
    @KafkaListener(topics = ["Payment.events"], groupId = "order-service")
    fun consume(payload: String) {
        val root = objectMapper.readTree(payload)
        val payload = objectMapper.readTree(root["payload"].asText())
        val orderId = payload["orderId"].asText()
        val correlationId = payload["correlationId"].asText()
        val causationId = payload["causationId"].asText()

        confirmOrderUseCase.execute(orderId, correlationId, causationId)
    }
}