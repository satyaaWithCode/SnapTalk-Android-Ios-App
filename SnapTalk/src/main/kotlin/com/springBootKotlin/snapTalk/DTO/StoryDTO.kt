package com.springBootKotlin.snapTalk.DTO

import java.time.LocalDateTime

data class StoryDTO(

    val storyId: String,
    val ownerPhone: String,
    val contentUrl: String,
    val caption: String?,
    val timestamp: LocalDateTime,
    val expiresAt: LocalDateTime,
    val viewersCount: Int,
//    val viewers: Map<String, LocalDateTime> = emptyMap() // phone -> seen time
    var viewers: Map<String, String> = emptyMap()


)
