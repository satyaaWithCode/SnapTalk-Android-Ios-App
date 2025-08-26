package com.springBootKotlin.snapTalk.entity


import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "otp")
data class OtpEntity(

    @Id
    var identifier: String = "",

    var otp: String = "",

    var expiry: LocalDateTime = LocalDateTime.now()
)

