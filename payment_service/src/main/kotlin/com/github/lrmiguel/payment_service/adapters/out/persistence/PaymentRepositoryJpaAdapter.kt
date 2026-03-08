package com.github.lrmiguel.payment_service.adapters.out.persistence

import com.github.lrmiguel.payment_service.application.port.out.PaymentRepository
import com.github.lrmiguel.payment_service.domain.model.Payment
import com.github.lrmiguel.payment_service.domain.model.PaymentId

class PaymentRepositoryJpaAdapter(
    private val paymentRepository: SpringDataPaymentRepository,
) : PaymentRepository {

    override fun save(payment: Payment): Payment {
        paymentRepository.save(
            PaymentJpaEntity(
                id = payment.id.value,
                orderId = payment.orderId,
                amount = payment.amount,
                status = payment.status,
                createdAt = payment.createdAt
            )
        )

        return payment
    }

    override fun findByOrderId(orderId: String): List<Payment> {
        return paymentRepository.findByOrderId(orderId).map { entity ->
            Payment(
                id = PaymentId(entity.id),
                orderId = entity.orderId,
                amount = entity.amount,
                status = entity.status,
                createdAt = entity.createdAt
            )
        }
    }

}