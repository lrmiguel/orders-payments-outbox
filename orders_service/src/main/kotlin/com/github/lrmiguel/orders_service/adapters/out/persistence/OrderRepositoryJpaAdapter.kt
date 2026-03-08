package com.github.lrmiguel.orders_service.adapters.out.persistence

import com.github.lrmiguel.orders_service.application.port.out.OrderRepository
import com.github.lrmiguel.orders_service.domain.model.Order
import com.github.lrmiguel.orders_service.domain.model.OrderId
import com.github.lrmiguel.orders_service.domain.model.OrderItem

class OrderRepositoryJpaAdapter(
    private val orderRepository: SpringDataOrderRepository,
    private val orderItemRepository: SpringDataOrderItemRepository
) : OrderRepository {

    override fun save(order: Order): Order {
        orderRepository.save(
            OrderJpaEntity(
                id = order.id.value,
                customerId = order.customerId,
                totalAmount = order.totalAmount,
                status = order.status,
                createdAt = order.createdAt
            )
        )

        orderItemRepository.deleteAllByOrderId(order.id.value)
        val items = order.items.map {
            OrderItemJpaEntity(
                id = "${order.id.value}-${it.productId}",
                orderId = order.id.value,
                productId = it.productId,
                quantity = it.quantity,
                unitPrice = it.unitPrice
            )
        }
        orderItemRepository.saveAll(items)

        return order
    }

    override fun findById(orderId: String): Order? {
        val entity = orderRepository.findById(orderId).orElse(null) ?: return null
        val items = orderItemRepository.findAllByOrderId(entity.id).map {
            OrderItem(
                productId = entity.id,
                quantity = it.quantity,
                unitPrice = it.unitPrice
            )
        }

        return Order(
            id = OrderId(entity.id),
            customerId = entity.customerId,
            items = items,
            totalAmount = entity.totalAmount,
            status = entity.status,
            createdAt = entity.createdAt
        )
    }

}