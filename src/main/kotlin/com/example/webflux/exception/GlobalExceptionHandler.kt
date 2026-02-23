package com.example.webflux.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException::class)
    fun handleIllegalArgumentException(ex: NotFoundException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.message ?: "알 수 없는 에러")
        return ResponseEntity(body, HttpStatus.NOT_FOUND)
    }
}

data class ErrorResponse (
    val code: Int,
    val error: String
)
