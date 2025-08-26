package com.springBootKotlin.snapTalk.DTO

import com.springBootKotlin.snapTalk.enum.CallType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CallRequestDto(

    @field:NotBlank val callerId: String,
    @field:NotBlank val receiverId: String,
    @field:NotNull val callType: CallType

)