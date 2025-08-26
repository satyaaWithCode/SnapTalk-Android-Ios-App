package com.springBootKotlin.snapTalk.entity

import com.springBootKotlin.snapTalk.enum.StoryPrivacy
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime
import java.util.UUID


@Document(collection = "stories")
data class Story(

    @Id
    val storyId: String = UUID.randomUUID().toString(),

    // Owner identity (we stay consistent with your phone-primary model)
    val ownerPhone: String,

    // Media
    val contentUrl: String,          // image/video URL
    val caption: String? = null,

    // Times
    val timestamp: LocalDateTime = LocalDateTime.now(),
    @Indexed
    val expiresAt: LocalDateTime = timestamp.plusHours(24),

    // Who has viewed (phones). Keep as a set to avoid duplicates.
//    val viewers: MutableSet<String> = mutableSetOf()
//    val viewers: MutableMap<String, LocalDateTime> = mutableMapOf(),
    var viewers: MutableMap<String, String> = mutableMapOf() ,// phone -> seen time as string


    val privacy: StoryPrivacy = StoryPrivacy.MY_CONTACTS, // default
    val customRecipients: Set<String> = emptySet()         // only used if privacy = CUSTOM

)
