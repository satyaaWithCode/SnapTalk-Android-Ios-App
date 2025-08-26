package com.springBootKotlin.snapTalk.DTO

import java.time.LocalDateTime

data class StatusInfo(

    var online: Boolean,
    var lastSeen: LocalDateTime? = null
)