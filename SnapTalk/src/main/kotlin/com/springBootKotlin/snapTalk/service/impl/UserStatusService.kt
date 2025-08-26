package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.DTO.StatusInfo
import com.springBootKotlin.snapTalk.DTO.MessageDTO
import com.springBootKotlin.snapTalk.service.MessageService
import com.springBootKotlin.snapTalk.service.UserService
import org.springframework.context.annotation.Lazy
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap

@Service
class UserStatusService(
    private val messagingTemplate: SimpMessagingTemplate,
    @Lazy private val messageService: MessageService,
    private val userService: UserService
) {

    // Thread-safe map to store user status
    private val userStatusMap = ConcurrentHashMap<String, StatusInfo>()

    /** Set user online and deliver pending messages */

    fun setOnline(phone: String) {
        val status = userStatusMap.getOrDefault(phone, StatusInfo(false))
        status.online = true
        status.lastSeen = null
        userStatusMap[phone] = status

        // Broadcast online status to everyone
        broadcastStatus(phone, true, null)

        // Deliver pending messages (SENT → DELIVERED)
        deliverPendingMessages(phone)
    }

    /** Set user offline and update last seen */

    fun setOffline(phone: String) {
        val status = userStatusMap.getOrDefault(phone, StatusInfo(false))
        status.online = false
        status.lastSeen = LocalDateTime.now()
        userStatusMap[phone] = status

        // Broadcast offline status with last seen
        broadcastStatus(phone, false, status.lastSeen)
    }

    /** Check if user is online */

    fun isOnline(phone: String) = userStatusMap[phone]?.online ?: false

    /** Get last seen time */

    fun getLastSeen(phone: String) = userStatusMap[phone]?.lastSeen

    /** Fetch complete status info */

    fun fetchStatus(phone: String): StatusInfo? = userStatusMap[phone]


    /** Broadcast user status to allowed recipients */

    private fun broadcastStatus(phone: String, online: Boolean, lastSeen: LocalDateTime?) {
        val user = userService.getByPhone(phone) ?: return

        // Determine recipients based on lastSeenPrivacy
        val recipients = when (user.lastSeenPrivacy) {
            "EVERYONE" -> userStatusMap.keys // all online users
            "MY_CONTACTS" -> userStatusMap.keys.filter { isContact(it, phone) } // only contacts
            "NOBODY" -> emptyList() // send to no one
            else -> userStatusMap.keys
        }

        val lastSeenToSend = if (user.lastSeenPrivacy != "NOBODY") lastSeen else null

        val status = mapOf(
            "phone" to phone,
            "online" to online,
            "lastSeen" to lastSeenToSend?.toString()
        )

        // Send status to each recipient individually
        recipients.forEach { recipientPhone ->
            messagingTemplate.convertAndSend("/queue/status/$recipientPhone", status)
        }
    }

    /** Check if recipientPhone has userPhone in their contacts */
    private fun isContact(recipientPhone: String, userPhone: String): Boolean {
        val contacts = userService.getContacts(recipientPhone)
        return userPhone in contacts
    }



    /** Deliver all pending messages to a user and mark as DELIVERED */


    private fun deliverPendingMessages(phone: String) {
        val pendingMessages: List<MessageDTO> = messageService.getPendingMessages(phone)

        pendingMessages.forEach { dto ->
            // Send each message via WebSocket to the private queue for the user
            messagingTemplate.convertAndSend("/queue/messages/$phone", dto)

            // Update message status to DELIVERED
            messageService.markAsDelivered(dto.messageId)
        }
    }




}
