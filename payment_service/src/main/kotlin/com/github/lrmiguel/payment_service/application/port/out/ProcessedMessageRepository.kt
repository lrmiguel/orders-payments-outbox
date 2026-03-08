package com.github.lrmiguel.payment_service.application.port.out

interface ProcessedMessageRepository {
    fun exists(eventId: String): Boolean
    fun save(eventId: String)
}