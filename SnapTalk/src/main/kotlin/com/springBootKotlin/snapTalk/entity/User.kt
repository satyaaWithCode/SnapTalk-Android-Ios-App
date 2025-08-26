package com.springBootKotlin.snapTalk.entity

import java.util.UUID
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "users")
data class User(

    @Id
    var userId: String = UUID.randomUUID().toString(),

    @Indexed(unique = true)
    var phone: String = "",                  // normalized phone (digits only)

    @Indexed(unique = true)
    var username: String = "",               // auto-generated initially

    var password: String = "",               // dummy encoded password (for future use)
    var role: String = "ROLE_USER",

    // WhatsApp-like profile features

    var profilePicture: String? = null,  // URL or base64

    var lastSeenPrivacy: String = "EVERYONE", // EVERYONE / MY_CONTACTS / NOBODY

    var contacts: List<String>? = emptyList() // list of phone numbers for MY_CONTACTS


)
