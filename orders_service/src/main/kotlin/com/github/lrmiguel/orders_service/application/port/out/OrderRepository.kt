package com.github.lrmiguel.orders_service.application.port.out

import com.github.lrmiguel.orders_service.domain.model.Order

interface OrderRepository {
    fun save(order: Order): Order
    fun findById(orderId: String): Order?
}