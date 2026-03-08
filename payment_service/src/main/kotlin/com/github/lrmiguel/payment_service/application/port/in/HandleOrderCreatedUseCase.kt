package com.github.lrmiguel.payment_service.application.port.`in`

import com.github.lrmiguel.contracts.OrderCreated

interface HandleOrderCreatedUseCase {
    fun execute(event: OrderCreated)
}