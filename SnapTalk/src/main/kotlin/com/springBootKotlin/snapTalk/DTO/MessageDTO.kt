package com.springBootKotlin.snapTalk.DTO

import com.springBootKotlin.snapTalk.enum.MessageStatus
import java.time.LocalDateTime

data class MessageDTO(

    val messageId: String,
    val senderPhone: String,
    val receiverPhone: String,
    val content: String,
    val type: String,
    val timestamp: LocalDateTime,

    // New: Track message status for frontend
    val status: MessageStatus
)
