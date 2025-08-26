package com.springBootKotlin.snapTalk.DTO


data class UserProfileResponseDTO(

    val userId: String,
    val phone: String,
    val username: String,
    val profilePicture: String?,
    val lastSeenPrivacy: String = "EVERYONE" // default
)
