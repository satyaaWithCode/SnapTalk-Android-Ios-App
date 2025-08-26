package com.springBootKotlin.snapTalk.DTO

import com.springBootKotlin.snapTalk.enum.StoryPrivacy

data class StoryCreateRequestDTO(

    val ownerPhone: String,
    val contentUrl: String,
    val caption: String? = null,
    val privacy: StoryPrivacy = StoryPrivacy.MY_CONTACTS,
    val customRecipients: Set<String>? = null
)
