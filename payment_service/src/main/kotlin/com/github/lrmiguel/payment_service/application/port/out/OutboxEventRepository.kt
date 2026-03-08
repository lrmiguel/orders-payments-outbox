package com.github.lrmiguel.payment_service.application.port.out

import com.github.lrmiguel.payment_service.application.dto.OutboxEventRecord

interface OutboxEventRepository {
    fun save(record: OutboxEventRecord)
}