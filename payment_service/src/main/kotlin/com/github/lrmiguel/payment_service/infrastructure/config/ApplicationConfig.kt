package com.github.lrmiguel.payment_service.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.contracts.OrderCreated
import com.github.lrmiguel.payment_service.adapters.out.persistence.OutboxEventRepositoryJpaAdapter
import com.github.lrmiguel.payment_service.adapters.out.persistence.PaymentRepositoryJpaAdapter
import com.github.lrmiguel.payment_service.adapters.out.persistence.ProcessedMessageRepositoryAdapter
import com.github.lrmiguel.payment_service.adapters.out.persistence.SpringDataOutboxRepository
import com.github.lrmiguel.payment_service.adapters.out.persistence.SpringDataPaymentRepository
import com.github.lrmiguel.payment_service.adapters.out.persistence.SpringDataProcessedMessageRepository
import com.github.lrmiguel.payment_service.application.port.`in`.HandleOrderCreatedUseCase
import com.github.lrmiguel.payment_service.application.port.out.OutboxEventRepository
import com.github.lrmiguel.payment_service.application.port.out.PaymentRepository
import com.github.lrmiguel.payment_service.application.port.out.ProcessedMessageRepository
import com.github.lrmiguel.payment_service.application.service.HandleOrderCreatedService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

@Configuration
class ApplicationConfig {

    @Bean
    fun paymentRepository(
        springDataPaymentRepository: SpringDataPaymentRepository
    ): PaymentRepository =
        PaymentRepositoryJpaAdapter(springDataPaymentRepository)

    @Bean
    fun processedMessageRepository(
        springDataProcessedMessageRepository: SpringDataProcessedMessageRepository
    ): ProcessedMessageRepository =
        ProcessedMessageRepositoryAdapter(springDataProcessedMessageRepository)

    @Bean
    fun outboxEventRepository(
        springDataOutboxRepository: SpringDataOutboxRepository
    ): OutboxEventRepository =
        OutboxEventRepositoryJpaAdapter(springDataOutboxRepository)

    @Bean
    fun handleOrderCreatedService(
        processedMessageRepository: ProcessedMessageRepository,
        paymentRepository: PaymentRepository,
        outboxEventRepository: OutboxEventRepository,
        objectMapper: ObjectMapper
    ): HandleOrderCreatedService =
        HandleOrderCreatedService(
            processedMessageRepository = processedMessageRepository,
            paymentRepository = paymentRepository,
            outboxEventRepository = outboxEventRepository,
            objectMapper = objectMapper
        )

    @Bean
    fun handleOrderCreatedUseCase(
        service: HandleOrderCreatedService,
        txManager: PlatformTransactionManager
    ): HandleOrderCreatedUseCase =
        TransactionalHandleOrderCreatedUseCase(
            delegate = service,
            tx = TransactionTemplate(txManager)
        )
}

private class TransactionalHandleOrderCreatedUseCase(
    private val delegate: HandleOrderCreatedService,
    private val tx: TransactionTemplate
) : HandleOrderCreatedUseCase {

    override fun execute(event: OrderCreated) {
        tx.executeWithoutResult {
            delegate.execute(event)
        }
    }
}