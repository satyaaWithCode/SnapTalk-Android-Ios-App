package com.springBootKotlin.snapTalk.DTO

data class ApiResponseDTO<T>(

    val timestamp: String,
    val success: Boolean,
    val message: String,
    val data: T? = null
)