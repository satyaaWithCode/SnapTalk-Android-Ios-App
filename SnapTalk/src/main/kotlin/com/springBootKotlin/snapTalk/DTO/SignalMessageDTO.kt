package com.springBootKotlin.snapTalk.DTO

data class SignalMessageDTO(

    val type: String,  // SDP_OFFER / SDP_ANSWER / ICE_CANDIDATE
    val from: String,
    val to: String,
    val sdp: String? = null,
    val candidate: String? = null
)
