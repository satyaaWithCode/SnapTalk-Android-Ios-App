package com.springBootKotlin.snapTalk.entity

import com.springBootKotlin.snapTalk.enum.MessageStatus
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime
import java.util.UUID

@Document(collection = "messages")
data class Message(

    // sender, receiver , message ,time , etc..

    @Id
    var messageId: String = UUID.randomUUID().toString(),

    var senderPhone: String,
    var receiverPhone: String,
    var content: String,
    var type: String = "TEXT",  // TEXT, IMAGE, VIDEO, AUDIO
    var timestamp: LocalDateTime = LocalDateTime.now(),

    // New: Track message status
    var status: MessageStatus = MessageStatus.SENT
)
