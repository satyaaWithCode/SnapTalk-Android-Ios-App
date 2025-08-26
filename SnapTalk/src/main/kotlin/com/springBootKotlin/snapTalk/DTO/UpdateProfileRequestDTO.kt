package com.springBootKotlin.snapTalk.DTO

data class UpdateProfileRequestDTO(

    val username: String? = null,
    val profilePicture: String? = null,
    val lastSeenPrivacy: String? = null  // add this

)
