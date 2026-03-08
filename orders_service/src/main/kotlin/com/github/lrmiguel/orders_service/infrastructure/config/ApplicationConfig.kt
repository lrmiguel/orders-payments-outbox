package com.github.lrmiguel.orders_service.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.lrmiguel.orders_service.adapters.out.persistence.OrderRepositoryJpaAdapter
import com.github.lrmiguel.orders_service.adapters.out.persistence.OutboxEventRepositoryJpaAdapter
import com.github.lrmiguel.orders_service.adapters.out.persistence.SpringDataOrderItemRepository
import com.github.lrmiguel.orders_service.adapters.out.persistence.SpringDataOrderRepository
import com.github.lrmiguel.orders_service.adapters.out.persistence.SpringDataOutboxRepository
import com.github.lrmiguel.orders_service.application.dto.PlaceOrderCommand
import com.github.lrmiguel.orders_service.application.port.`in`.ConfirmOrderUseCase
import com.github.lrmiguel.orders_service.application.port.`in`.GetOrderUseCase
import com.github.lrmiguel.orders_service.application.port.`in`.PlaceOrderUseCase
import com.github.lrmiguel.orders_service.application.port.`in`.RejectOrderUseCase
import com.github.lrmiguel.orders_service.application.port.out.OrderRepository
import com.github.lrmiguel.orders_service.application.port.out.OutboxEventRepository
import com.github.lrmiguel.orders_service.application.service.ConfirmOrderService
import com.github.lrmiguel.orders_service.application.service.GetOrderService
import com.github.lrmiguel.orders_service.application.service.PlaceOrderService
import com.github.lrmiguel.orders_service.application.service.RejectOrderService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

@Configuration
class ApplicationConfig {

    @Bean
    fun orderRepository(
        orderRepository: SpringDataOrderRepository,
        orderItemRepository: SpringDataOrderItemRepository
    ): OrderRepository =
        OrderRepositoryJpaAdapter(orderRepository, orderItemRepository)

    @Bean
    fun outboxEventRepository(
        outboxRepository: SpringDataOutboxRepository
    ): OutboxEventRepository =
        OutboxEventRepositoryJpaAdapter(outboxRepository)

    @Bean
    fun placeOrderService(
        orderRepository: OrderRepository,
        outboxEventRepository: OutboxEventRepository,
        objectMapper: ObjectMapper
    ): PlaceOrderService =
        PlaceOrderService(orderRepository, outboxEventRepository, objectMapper)

    @Bean
    fun getOrderService(
        orderRepository: OrderRepository
    ): GetOrderService =
        GetOrderService(orderRepository)

    @Bean
    fun confirmOrderService(
        orderRepository: OrderRepository,
        outboxEventRepository: OutboxEventRepository,
        objectMapper: ObjectMapper
    ): ConfirmOrderService =
        ConfirmOrderService(orderRepository, outboxEventRepository, objectMapper)

    @Bean
    fun rejectOrderService(
        orderRepository: OrderRepository,
        outboxEventRepository: OutboxEventRepository,
        objectMapper: ObjectMapper
    ): RejectOrderService =
        RejectOrderService(orderRepository, outboxEventRepository, objectMapper)

    @Bean
    fun placeOrderUseCase(
        service: PlaceOrderService,
        txManager: PlatformTransactionManager
    ): PlaceOrderUseCase =
        TransactionalPlaceOrderUseCase(service, TransactionTemplate(txManager))

    @Bean
    fun getOrderUseCase(service: GetOrderService): GetOrderUseCase = service

    @Bean
    fun confirmOrderUseCase(
        service: ConfirmOrderService,
        txManager: PlatformTransactionManager
    ): ConfirmOrderUseCase =
        TransactionalConfirmOrderUseCase(service, TransactionTemplate(txManager))

    @Bean
    fun rejectOrderUseCase(
        service: RejectOrderService,
        txManager: PlatformTransactionManager
    ): RejectOrderUseCase =
        TransactionalRejectOrderUseCase(service, TransactionTemplate(txManager))
}

private class TransactionalPlaceOrderUseCase(
    private val delegate: PlaceOrderService,
    private val tx: TransactionTemplate
) : PlaceOrderUseCase {
    override fun execute(command: PlaceOrderCommand): String =
        tx.execute { delegate.execute(command) }!!
}

private class TransactionalConfirmOrderUseCase(
    private val delegate: ConfirmOrderService,
    private val tx: TransactionTemplate
) : ConfirmOrderUseCase {
    override fun execute(orderId: String, correlationId: String?, causationId: String?) {
        tx.executeWithoutResult { delegate.execute(orderId, correlationId, causationId) }
    }
}

private class TransactionalRejectOrderUseCase(
    private val delegate: RejectOrderService,
    private val tx: TransactionTemplate
) : RejectOrderUseCase {
    override fun execute(orderId: String, correlationId: String?, causationId: String?) {
        tx.executeWithoutResult { delegate.execute(orderId, correlationId, causationId) }
    }
}