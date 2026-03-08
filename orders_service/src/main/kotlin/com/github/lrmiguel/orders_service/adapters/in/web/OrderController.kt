package com.github.lrmiguel.orders_service.adapters.`in`.web

import com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand
import com.github.lrmiguel.orders_service.application.port.`in`.GetOrderUseCase
import com.github.lrmiguel.orders_service.application.port.`in`.PlaceOrderUseCase
import com.github.lrmiguel.orders_service.application.service.PlaceOrderService
import com.github.lrmiguel.orders_service.domain.model.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/orders")
class OrderController(
    private val placeOrderUseCase: com.github.lrmiguel.orders_service.application.port.`in`.PlaceOrderUseCase,
    private val getOrderUseCase: com.github.lrmiguel.orders_service.application.port.`in`.GetOrderUseCase
) {

    @PostMapping
    fun placeOrder(@RequestBody request: com.github.lrmiguel.orders_service.adapters.`in`.web.PlaceOrderRequest): ResponseEntity<com.github.lrmiguel.orders_service.adapters.`in`.web.PlaceOrderResponse> {
        val orderId = placeOrderUseCase.execute(
            _root_ide_package_.com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand(
                customerId = request.customerId,
                items = request.items.map {
                    _root_ide_package_.com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand.Item(
                        productId = it.productId,
                        quantity = it.quantity,
                        unitPrice = it.unitPrice
                    )
                }
            )
        )

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(_root_ide_package_.com.github.lrmiguel.orders_service.adapters.`in`.web.PlaceOrderResponse(orderId))
    }

    @GetMapping("/{orderId}")
    fun getOrder(@PathVariable orderId: String): ResponseEntity<Any> {
        val order = getOrderUseCase.execute(orderId) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }
}

data class PlaceOrderRequest(
    val customerId: String,
    val items: List<com.github.lrmiguel.orders_service.adapters.`in`.web.PlaceOrderItemRequest>
)

data class PlaceOrderItemRequest(
    val productId: String,
    val quantity: Int,
    val unitPrice: java.math.BigDecimal
)

data class PlaceOrderResponse(
    val orderId: String
)