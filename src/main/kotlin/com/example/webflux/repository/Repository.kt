package com.example.webflux.repository

import com.example.webflux.entity.MessageData
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository

interface MessageRepository: CoroutineCrudRepository<MessageData, String> {

    fun findByPhone(phone: String): Flow<MessageData>
}
