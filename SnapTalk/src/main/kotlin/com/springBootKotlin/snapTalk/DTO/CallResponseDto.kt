package com.springBootKotlin.snapTalk.DTO

import com.springBootKotlin.snapTalk.enum.CallStatus
import com.springBootKotlin.snapTalk.enum.CallType
import java.time.LocalDateTime

data class CallResponseDto(

    val id: String?,
    val callerId: String,
    val receiverId: String,
    val callType: CallType,
    val status: CallStatus,
    val startedAt: LocalDateTime,
    val endedAt: LocalDateTime?,
    val durationInSeconds: Long?,
    val missedCount: Int
)
