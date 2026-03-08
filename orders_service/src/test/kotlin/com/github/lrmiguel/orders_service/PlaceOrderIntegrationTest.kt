package com.github.lrmiguel.orders_service

import com.github.lrmiguel.orders_service.adapters.out.persistence.SpringDataOrderRepository
import com.github.lrmiguel.orders_service.adapters.out.persistence.SpringDataOutboxRepository
import com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand
import com.github.lrmiguel.orders_service.application.port.`in`.ConfirmOrderUseCase
import com.github.lrmiguel.orders_service.application.port.`in`.PlaceOrderUseCase
import com.github.lrmiguel.orders_service.domain.model.OrderStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.math.BigDecimal

@Testcontainers
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PlaceOrderIntegrationTest {

    @Autowired
    private lateinit var placeOrderUseCase: PlaceOrderUseCase

    @Autowired
    private lateinit var orderRepository: SpringDataOrderRepository

    @Autowired
    private lateinit var outboxRepository: SpringDataOutboxRepository

    @Autowired
    private lateinit var confirmOrderUseCase: ConfirmOrderUseCase

    @Test
    fun `should persist order and outbox row`() {
        val orderId = placeOrderUseCase.execute(
            PlaceOrderCommand(
                customerId = "cust-1",
                items = listOf(
                    PlaceOrderCommand.Item(
                        productId = "prod-1",
                        quantity = 2,
                        unitPrice = BigDecimal("10.00")
                    )
                )
            )
        )

        val order = orderRepository.findById(orderId).orElse(null)
        assertNotNull(order)

        val allOutbox = outboxRepository.findAll()
        assertEquals(1, allOutbox.size)
        assertEquals(orderId, allOutbox.first().aggregateId)
    }

    @Test
    fun `should persist order and outbox event in same transaction`() {
        val orderId = placeOrderUseCase.execute(
            PlaceOrderCommand(
                customerId = "cust-1",
                items = listOf(
                    PlaceOrderCommand.Item("prod-1", 2, BigDecimal("10.00"))
                )
            )
        )

        val order = orderRepository.findById(orderId).orElse(null)
        assertNotNull(order)

        val outbox = outboxRepository.findAll()
        assertEquals(1, outbox.size)
        assertEquals(orderId, outbox.first().aggregateId)
        assertEquals("OrderCreated", outbox.first().eventType)
    }

    @Test
    fun `should confirm order when PaymentApproved is handled`() {
        val orderId = placeOrderUseCase.execute(
            PlaceOrderCommand(
                customerId = "cust-1",
                items = listOf(
                    PlaceOrderCommand.Item("prod-1", 2, BigDecimal("10.00"))
                )
            )
        )

        confirmOrderUseCase.execute(orderId, "corr-1", "evt-2")

        val order = orderRepository.findById(orderId).orElseThrow()
        assertEquals(OrderStatus.CONFIRMED, order.status)
    }

    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16")
            .withDatabaseName("orders_db")
            .withUsername("postgres")
            .withPassword("postgres")

        @DynamicPropertySource
        @JvmStatic
        fun overrideProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
            registry.add("spring.jpa.hibernate.ddl-auto") { "validate" }
            registry.add("spring.flyway.enabled") { "true" }
            registry.add("spring.flyway.locations") { "classpath:db/migration" }
        }
    }
}