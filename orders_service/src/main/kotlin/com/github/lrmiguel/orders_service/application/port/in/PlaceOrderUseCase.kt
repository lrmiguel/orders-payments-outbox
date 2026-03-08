package com.github.lrmiguel.orders_service.application.port.`in`

import com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand

interface PlaceOrderUseCase {
    fun execute(command: PlaceOrderCommand): String
}