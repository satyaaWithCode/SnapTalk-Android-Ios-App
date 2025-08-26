package com.springBootKotlin.snapTalk.DTO

data class BuilderResponseDTO<T>(

    val timestamp: String,
    val status: Int,
    val error: String,
    val message: String,
    val data: T? = null
)
