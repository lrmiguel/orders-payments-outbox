package com.github.lrmiguel.orders_service.application.port.`in`

interface ConfirmOrderUseCase {
    fun execute(orderId: String, correlationId: String?, causationId: String?)
}