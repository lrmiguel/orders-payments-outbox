package com.github.lrmiguel.orders_service.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.orders_service.application.dto.OutboxEventRecord
import com.github.lrmiguel.orders_service.application.port.`in`.ConfirmOrderUseCase
import com.github.lrmiguel.orders_service.application.port.out.OrderRepository
import com.github.lrmiguel.orders_service.application.port.out.OutboxEventRepository
import com.github.lrmiguel.orders_service.domain.events.OrderConfirmed
import java.time.Instant
import java.util.UUID

class ConfirmOrderService(
    private val orderRepository: OrderRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val objectMapper: ObjectMapper
) : ConfirmOrderUseCase {

    override fun execute(orderId: String, correlationId: String?, causationId: String?) {
        val order = orderRepository.findById(orderId) ?: error("Order not found: $orderId")
        val confirmed = order.confirm()
        orderRepository.save(confirmed)

        val event = OrderConfirmed(
            eventId = UUID.randomUUID().toString(),
            aggregateId = orderId,
            occurredAt = Instant.now(),
            correlationId = correlationId,
            causationId = causationId
        )

        outboxEventRepository.save(
            OutboxEventRecord(
                eventId = event.eventId,
                aggregateType = event.aggregateType,
                aggregateId = event.aggregateId,
                eventType = event.eventType,
                payload = objectMapper.writeValueAsString(event),
                occurredAt = event.occurredAt,
                correlationId = event.correlationId,
                causationId = event.causationId,
                schemaVersion = event.schemaVersion,
            )
        )
    }

}