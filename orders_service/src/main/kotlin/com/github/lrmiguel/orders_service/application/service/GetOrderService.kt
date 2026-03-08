package com.github.lrmiguel.orders_service.application.service

import com.github.lrmiguel.orders_service.application.dto.OrderView
import com.github.lrmiguel.orders_service.application.port.`in`.GetOrderUseCase
import com.github.lrmiguel.orders_service.application.port.out.OrderRepository

class GetOrderService(
    private val orderRepository: OrderRepository
): GetOrderUseCase {

    override fun execute(orderId: String): OrderView? {
        val order = orderRepository.findById(orderId) ?: return null

        return OrderView(
            orderId = order.id.value,
            customerId = order.customerId,
            totalAmount = order.totalAmount,
            status = order.status,
            createdAt = order.createdAt
        )
    }

}