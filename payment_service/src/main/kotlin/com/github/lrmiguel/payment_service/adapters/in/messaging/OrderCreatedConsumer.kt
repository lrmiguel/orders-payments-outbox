package com.github.lrmiguel.payment_service.adapters.`in`.messaging

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.contracts.OrderCreated
import com.github.lrmiguel.payment_service.application.port.`in`.HandleOrderCreatedUseCase
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class OrderCreatedConsumer(
    private val handleOrderCreatedUseCase: HandleOrderCreatedUseCase,
    private val objectMapper: ObjectMapper
) {

    @KafkaListener(topics = ["Order.events"], groupId = "payment-service")
    fun consume(payload: String) {
        val event = objectMapper.readValue(payload, OrderCreated::class.java)
        handleOrderCreatedUseCase.execute(event)
    }
}