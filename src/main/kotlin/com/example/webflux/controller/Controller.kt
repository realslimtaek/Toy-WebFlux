package com.example.webflux.controller

import com.example.webflux.dto.MessageRequest
import com.example.webflux.dto.MessageResponse
import com.example.webflux.service.SMSService
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

@RequestMapping
@RestController
class SMSController(
    private val service: SMSService
){

    @GetMapping("/{id}")
    suspend fun getSmsById(
        @PathVariable id: String
    ): MessageResponse {
        return service.getMessageById(id)
    }

    @GetMapping("/phone/{phone}")
    fun getSmsByPhone(
        @PathVariable phone: String
    ): Flow<MessageResponse> {
        return service.getMessageByPhone(phone)
    }

    @GetMapping("/phone/{phone}/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun getSmsByPhoneStream(
        @PathVariable phone: String
    ): Flow<MessageResponse> {
        return service.getMessageByPhone(phone)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun sendSms(
        @RequestBody request: MessageRequest
    ): MessageResponse {
        return service.createMessage(request)
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    fun sendBulkSms(
        @RequestBody requests: Flow<MessageRequest>
    ): Flow<MessageResponse> {
        return service.createBulkMessage(requests)
    }

    @PatchMapping("/{id}")
    suspend fun updateSmsResult(
        @PathVariable id: String,
        @RequestParam result: String
    ): MessageResponse {
        return service.updateMessageResult(id, result)
    }
}
