package com.springBootKotlin.snapTalk.entity


import com.springBootKotlin.snapTalk.enum.CallStatus
import com.springBootKotlin.snapTalk.enum.CallType
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "calls")
data class CallEntity(
    @Id
    val id: String? = null,
    val callerId: String,        // who made the call
    val receiverId: String,      // who received the call
    val callType: CallType,      // AUDIO / VIDEO
    var status: CallStatus,      // ONGOING / MISSED / COMPLETED
    var startedAt: LocalDateTime = LocalDateTime.now(),
    var endedAt: LocalDateTime? = null,
    var durationInSeconds: Long? = null,
    var missedCount: Int = 0     // how many times missed
)