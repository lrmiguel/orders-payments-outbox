package com.github.lrmiguel.orders_service.domain.model

import java.math.BigDecimal

data class OrderItem(
    val productId: String,
    val quantity: Int,
    val unitPrice: BigDecimal
) {
    init {
        require(productId.isNotBlank()) { "productId cannot be blank" }
        require(quantity > 0) { "quantity must be positive" }
        require(unitPrice >= BigDecimal.ZERO) { "unitPrice cannot be negative" }
    }

    fun lineTotal(): BigDecimal = unitPrice.multiply(quantity.toBigDecimal())
}
