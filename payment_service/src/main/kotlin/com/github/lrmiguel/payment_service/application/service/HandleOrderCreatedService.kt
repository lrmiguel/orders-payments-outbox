package com.github.lrmiguel.payment_service.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.contracts.DomainEvent
import com.github.lrmiguel.contracts.OrderCreated
import com.github.lrmiguel.contracts.PaymentApproved
import com.github.lrmiguel.contracts.PaymentRejected
import com.github.lrmiguel.payment_service.application.dto.OutboxEventRecord
import com.github.lrmiguel.payment_service.application.port.`in`.HandleOrderCreatedUseCase
import com.github.lrmiguel.payment_service.application.port.out.OutboxEventRepository
import com.github.lrmiguel.payment_service.application.port.out.PaymentRepository
import com.github.lrmiguel.payment_service.application.port.out.ProcessedMessageRepository
import com.github.lrmiguel.payment_service.domain.model.Payment
import com.github.lrmiguel.payment_service.domain.model.PaymentId
import com.github.lrmiguel.payment_service.domain.model.PaymentStatus
import java.time.Instant
import java.util.*

class HandleOrderCreatedService(
    private val processedMessageRepository: ProcessedMessageRepository,
    private val paymentRepository: PaymentRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val objectMapper: ObjectMapper
) : HandleOrderCreatedUseCase {

    override fun execute(event: OrderCreated) {
        val orderId = event.aggregateId

        // Idempotency checks
        if (processedMessageRepository.exists(event.eventId)) {
            return
        }

        val existingPayment = paymentRepository.findByOrderId(orderId)
        if (existingPayment.isNotEmpty()) {
            processedMessageRepository.save(event.eventId)

            // already handled previously; do not emit again
            return
        }

        val amount = event.totalAmount ?: return

        val approved = amount.toInt() % 2 == 0

        val payment = Payment(
            id = PaymentId(UUID.randomUUID().toString()),
            orderId = orderId,
            amount = amount,
            status = if (approved) PaymentStatus.APPROVED else PaymentStatus.REJECTED,
            createdAt = Instant.now()
        )

        paymentRepository.save(payment)
        processedMessageRepository.save(event.eventId)

        val outgoing: DomainEvent = if (approved) {
            PaymentApproved(
                eventId = UUID.randomUUID().toString(),
                aggregateId = payment.id.value,
                occurredAt = Instant.now(),
                correlationId = event.correlationId,
                causationId = event.eventId,
                orderId = orderId
            )
        } else {
            PaymentRejected(
                eventId = UUID.randomUUID().toString(),
                aggregateId = payment.id.value,
                occurredAt = Instant.now(),
                correlationId = event.correlationId,
                causationId = event.eventId,
                orderId = orderId
            )
        }

        outboxEventRepository.save(
            OutboxEventRecord(
                eventId = outgoing.eventId,
                aggregateType = outgoing.aggregateType,
                aggregateId = outgoing.aggregateId,
                eventType = outgoing.eventType,
                payload = objectMapper.writeValueAsString(outgoing),
                occurredAt = outgoing.occurredAt,
                correlationId = outgoing.correlationId,
                causationId = outgoing.causationId,
                schemaVersion = outgoing.schemaVersion
            )
        )
    }

}