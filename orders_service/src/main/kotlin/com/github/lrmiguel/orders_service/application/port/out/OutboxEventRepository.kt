package com.github.lrmiguel.orders_service.application.port.out

import com.github.lrmiguel.orders_service.application.dto.OutboxEventRecord

interface OutboxEventRepository {
    fun save(record: OutboxEventRecord)
}