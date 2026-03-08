package com.github.lrmiguel.orders_service.application.dto

import java.math.BigDecimal

data class PlaceOrderCommand(
    val customerId: String,
    val items: List<Item>
) {
    data class Item(
        val productId: String,
        val quantity: Int,
        val unitPrice: BigDecimal
    )
}
