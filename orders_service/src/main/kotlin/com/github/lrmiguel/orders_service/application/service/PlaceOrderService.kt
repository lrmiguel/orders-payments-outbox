package com.github.lrmiguel.orders_service.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.orders_service.application.dto.OutboxEventRecord
import com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand
import com.github.lrmiguel.orders_service.application.port.`in`.PlaceOrderUseCase
import com.github.lrmiguel.orders_service.application.port.out.OrderRepository
import com.github.lrmiguel.orders_service.application.port.out.OutboxEventRepository
import com.github.lrmiguel.contracts.OrderCreated
import com.github.lrmiguel.orders_service.domain.model.Order
import com.github.lrmiguel.orders_service.domain.model.OrderId
import com.github.lrmiguel.orders_service.domain.model.OrderItem
import java.time.Instant
import java.util.UUID

class PlaceOrderService(
    private val orderRepository: OrderRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val objectMapper: ObjectMapper
): PlaceOrderUseCase {

    override fun execute(command: PlaceOrderCommand): String {
        val now = Instant.now()
        val orderId = UUID.randomUUID().toString()
        val correlationId = UUID.randomUUID().toString()

        val order = Order.create(
            id = OrderId(orderId),
            customerId = command.customerId,
            items = command.items.map {
                OrderItem(
                    productId = it.productId,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice
                )
            },
            createdAt = now
        )

        val saved = orderRepository.save(order)

        val event = OrderCreated(
            eventId = UUID.randomUUID().toString(),
            aggregateId = saved.id.value,
            occurredAt = now,
            correlationId = correlationId,
            causationId = null,
            customerId = saved.customerId,
            totalAmount = saved.totalAmount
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
                schemaVersion = event.schemaVersion
            )
        )

        return saved.id.value
    }
}