package com.springBootKotlin.snapTalk.controller



import com.springBootKotlin.snapTalk.DTO.CallRequestDto
import com.springBootKotlin.snapTalk.DTO.CallResponseDto
import com.springBootKotlin.snapTalk.DTO.SignalMessageDTO
import com.springBootKotlin.snapTalk.service.CallService
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.handler.annotation.SendTo
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/calls")
class CallController(
    private val callService: CallService
) {

    // Start a new call (Audio/Video)
    @PostMapping("/start")
    fun startCall(@RequestBody request: CallRequestDto): CallResponseDto {
        return callService.startCall(request)
    }

    // End a call by callId
    @PostMapping("/end/{callId}")
    fun endCall(@PathVariable callId: String): CallResponseDto {
        return callService.endCall(callId)
    }

    // Mark a call as missed
    @PostMapping("/missed/{callId}")
    fun missedCall(@PathVariable callId: String): CallResponseDto {
        return callService.markMissedCall(callId)
    }

    // Get full call history of a user (caller or receiver)
    @GetMapping("/history/{userId}")
    fun getHistory(@PathVariable userId: String): List<CallResponseDto> {
        return callService.getUserCallHistory(userId)
    }

    @MessageMapping("/call") // Receives from /app/call
    @SendTo("/topic/call/{to}") // Forward to receiver
    fun signal(@Payload message: SignalMessageDTO): SignalMessageDTO {
        return message
    }
}
