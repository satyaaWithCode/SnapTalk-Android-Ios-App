package com.springBootKotlin.snapTalk.service

import com.springBootKotlin.snapTalk.DTO.CallRequestDto
import com.springBootKotlin.snapTalk.DTO.CallResponseDto

interface CallService {

    fun startCall(request: CallRequestDto): CallResponseDto
    fun endCall(callId: String): CallResponseDto
    fun markMissedCall(callId: String): CallResponseDto
    fun getUserCallHistory(userId: String): List<CallResponseDto>
}