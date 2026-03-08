package com.github.lrmiguel.orders_service.application.port.`in`

import com.github.lrmiguel.orders_service.application.dto.OrderView

interface GetOrderUseCase {
    fun execute(orderId: String): OrderView?
}