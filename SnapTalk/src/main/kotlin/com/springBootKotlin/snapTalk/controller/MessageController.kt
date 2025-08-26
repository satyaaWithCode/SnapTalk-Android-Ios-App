package com.springBootKotlin.snapTalk.controller

import com.springBootKotlin.snapTalk.DTO.ApiResponseDTO
import com.springBootKotlin.snapTalk.DTO.MessageDTO
import com.springBootKotlin.snapTalk.DTO.TypingDTO
import com.springBootKotlin.snapTalk.enum.MessageStatus
import com.springBootKotlin.snapTalk.service.MessageService
import com.springBootKotlin.snapTalk.service.impl.UserStatusService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.SendTo
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime


@RestController
@RequestMapping("/api/messages")
class MessageController(
    private val messageService: MessageService,
    private val userStatusService: UserStatusService
) {


    /** REST: Send message */
    @PostMapping("/send")
    fun sendMessage(@RequestBody dto: MessageDTO): ResponseEntity<ApiResponseDTO<MessageDTO>> {
        val savedMessage = messageService.saveMessage(dto)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponseDTO(
                LocalDateTime.now().toString(),
                true,
                "Message sent successfully",
                savedMessage
            )
        )
    }

    /** REST: Send message via params */

    @PostMapping("/send/params")
    fun sendMessageParams(
        @RequestParam from: String,
        @RequestParam to: String,
        @RequestParam content: String
    ): ResponseEntity<ApiResponseDTO<MessageDTO>> {
        val dto = MessageDTO(
            messageId = "",
            senderPhone = from,
            receiverPhone = to,
            content = content,
            type = "TEXT",
            timestamp = LocalDateTime.now(),
            status = MessageStatus.SENT
        )
        val savedMessage = messageService.saveMessage(dto)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponseDTO(
                LocalDateTime.now().toString(),
                true,
                "Message sent successfully",
                savedMessage
            )
        )
    }

    /** REST: Get conversation between two users */

    @GetMapping("/conversation/{sender}/{receiver}")
    fun getConversation(
        @PathVariable sender: String,
        @PathVariable receiver: String
    ): ResponseEntity<ApiResponseDTO<List<MessageDTO>>> {
        val messages = messageService.getConversation(sender, receiver)
        return ResponseEntity.ok(
            ApiResponseDTO(
                LocalDateTime.now().toString(),
                true,
                "Conversation fetched successfully",
                messages
            )
        )
    }

    /** REST: Mark message as delivered */
    @PostMapping("/delivered/{id}")
    fun markDelivered(@PathVariable id: String): ResponseEntity<String> {
        messageService.markAsDelivered(id)
        return ResponseEntity.ok("Message $id marked as ✓✓ DELIVERED")
    }

    /** REST: Mark message as seen */
    @PostMapping("/seen/{id}")
    fun markSeen(@PathVariable id: String): ResponseEntity<MessageDTO> {
        val updated = messageService.markAsRead(id)
        return ResponseEntity.ok(updated)
    }

    /** REST: Get message by ID (optional) */
    @GetMapping("/message/{id}")
    fun getMessageStatus(@PathVariable id: String): ResponseEntity<MessageDTO?> {
        val message = messageService.getMessageById(id)
        return ResponseEntity.ok(message)
    }


    /** WebSocket: Send message */
    @MessageMapping("/chat.send")
    @SendTo("/queue/messages")
    fun sendWsMessage(dto: MessageDTO): MessageDTO {
        return messageService.saveMessage(dto)
    }

    /** WebSocket: Mark message as seen */
    @MessageMapping("/chat.seen")
    @SendTo("/queue/seen")
    fun messageSeen(dto: MessageDTO): MessageDTO {
        return messageService.markAsRead(dto.messageId)
    }

    /** WebSocket: Broadcast message */
    @MessageMapping("/chat.broadcast")
    @SendTo("/topic/broadcast")
    fun broadcastMessage(dto: MessageDTO): MessageDTO {
        return messageService.saveMessage(dto)
    }

    @MessageMapping("/chat.typing")
    @SendTo("/queue/typing")
    fun userTyping(dto: TypingDTO): TypingDTO {
        return dto
    }


    /** REST: Set user online/offline */
    @PostMapping("/status")
    fun setStatus(@RequestParam phone: String, @RequestParam online: Boolean): String {
        if (online) userStatusService.setOnline(phone)
        else userStatusService.setOffline(phone)
        return "$phone is now ${if (online) "online" else "offline"}"
    }

    /** REST: Get user status */
    @GetMapping("/status/{phone}")
    fun getStatus(@PathVariable phone: String): Map<String, Any?> {
        val status = userStatusService.fetchStatus(phone)
        return mapOf(
            "phone" to phone,
            "online" to (status?.online ?: false),
            "lastSeen" to status?.lastSeen
        )
    }
}
