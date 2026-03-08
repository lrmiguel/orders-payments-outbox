package com.github.lrmiguel.orders_service.application.port.`in`

interface RejectOrderUseCase {
    fun execute(orderId: String, correlationId: String?, causationId: String?)
}