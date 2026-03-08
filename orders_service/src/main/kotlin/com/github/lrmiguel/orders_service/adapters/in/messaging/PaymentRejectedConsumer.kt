package com.github.lrmiguel.orders_service.adapters.`in`.messaging

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.orders_service.application.port.`in`.RejectOrderUseCase
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class PaymentRejectedConsumer(
    private val rejectOrderUseCase: RejectOrderUseCase,
    private val objectMapper: ObjectMapper
) {
    @KafkaListener(topics = ["Payment.events"], groupId = "order-service")
    fun consume(payload: String) {
        val root = objectMapper.readTree(payload)
        val orderId = root["orderId"].asText()
        val correlationId = root["correlationId"].asText()
        val causationId = root["causationId"].asText()

        rejectOrderUseCase.execute(orderId, correlationId, causationId)
    }

}