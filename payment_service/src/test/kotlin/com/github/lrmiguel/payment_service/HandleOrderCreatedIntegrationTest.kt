package com.github.lrmiguel.payment_service

import com.github.lrmiguel.contracts.OrderCreated
import com.github.lrmiguel.payment_service.adapters.out.persistence.SpringDataOutboxRepository
import com.github.lrmiguel.payment_service.adapters.out.persistence.SpringDataPaymentRepository
import com.github.lrmiguel.payment_service.adapters.out.persistence.SpringDataProcessedMessageRepository
import com.github.lrmiguel.payment_service.application.port.`in`.HandleOrderCreatedUseCase
import org.junit.jupiter.api.Assertions.assertEquals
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
import java.time.Instant

@Testcontainers
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class HandleOrderCreatedIntegrationTest {

    @Autowired
    private lateinit var handleOrderCreatedUseCase: HandleOrderCreatedUseCase

    @Autowired
    private lateinit var paymentRepository: SpringDataPaymentRepository

    @Autowired
    private lateinit var processedMessageRepository: SpringDataProcessedMessageRepository

    @Autowired
    private lateinit var outboxRepository: SpringDataOutboxRepository

    @Test
    fun `should ignore duplicate OrderCreated event`() {
        val event = OrderCreated(
            eventId = "evt-1",
            aggregateId = "order-1",
            customerId = "cust-1",
            totalAmount = BigDecimal("20.00"),
            occurredAt = Instant.now(),
            correlationId = "corr-1",
            causationId = null,
            schemaVersion = 1
        )

        handleOrderCreatedUseCase.execute(event)
        handleOrderCreatedUseCase.execute(event)

        assertEquals(1, paymentRepository.findAll().size)
        assertEquals(1, processedMessageRepository.findAll().size)
    }

    @Test
    fun `should not create second payment when payment for order already exists`() {
        handleOrderCreatedUseCase.execute(
            OrderCreated(
                eventId = "evt-1",
                aggregateId = "order-1",
                customerId = "cust-1",
                totalAmount = BigDecimal("20.00"),
                occurredAt = Instant.now(),
                correlationId = "corr-1",
                causationId = null,
                schemaVersion = 1
            )
        )

        handleOrderCreatedUseCase.execute(
            OrderCreated(
                eventId = "evt-2",
                aggregateId = "order-1",
                customerId = "cust-1",
                totalAmount = BigDecimal("20.00"),
                occurredAt = Instant.now(),
                correlationId = "corr-1",
                causationId = null,
                schemaVersion = 1
            )
        )

        assertEquals(1, paymentRepository.findAll().size)
    }

    @Test
    fun `should save PaymentApproved outbox event`() {
        handleOrderCreatedUseCase.execute(
            OrderCreated(
                eventId = "evt-1",
                aggregateId = "order-1",
                customerId = "cust-1",
                totalAmount = BigDecimal("20.00"),
                occurredAt = Instant.now(),
                correlationId = "corr-1",
                causationId = null,
                schemaVersion = 1
            )
        )

        val outbox = outboxRepository.findAll()
        assertEquals(1, outbox.size)
        assertEquals("PaymentApproved", outbox.first().eventType)
    }

    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16")
            .withDatabaseName("payments_db")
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