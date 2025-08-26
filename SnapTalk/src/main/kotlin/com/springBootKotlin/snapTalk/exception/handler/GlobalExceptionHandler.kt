package com.springBootKotlin.snapTalk.exception.handler


import com.springBootKotlin.snapTalk.DTO.BuilderResponseDTO
import com.springBootKotlin.snapTalk.exception.CallNotFoundException
import com.springBootKotlin.snapTalk.exception.OtpValidationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(OtpValidationException::class)
    fun handleOtpException(ex: OtpValidationException): ResponseEntity<BuilderResponseDTO<Any?>> {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.message ?: "OTP validation failed")
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<BuilderResponseDTO<Any?>> {
        val message = ex.bindingResult.fieldErrors
            .map { it.defaultMessage }
            .firstOrNull() ?: "Validation failed"
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message)
    }

    @ExceptionHandler(CallNotFoundException::class)
    fun handleCallNotFound(ex: CallNotFoundException): ResponseEntity<BuilderResponseDTO<Any?>> {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.message ?: "Call not found")
    }



    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<BuilderResponseDTO<Any?>> {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong: ${ex.message}")
    }

    private fun buildErrorResponse(status: HttpStatus, message: String): ResponseEntity<BuilderResponseDTO<Any?>> {
        val response = BuilderResponseDTO<Any?>(
            timestamp = LocalDateTime.now().toString(),
            status = status.value(),
            error = status.reasonPhrase,
            message = message,
            data = null
        )
        return ResponseEntity.status(status).body(response)
    }
}
