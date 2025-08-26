package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.DTO.MessageDTO
import com.springBootKotlin.snapTalk.entity.Message
import com.springBootKotlin.snapTalk.enum.MessageStatus
import com.springBootKotlin.snapTalk.repository.MessageRepository
import com.springBootKotlin.snapTalk.service.MessageService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class MessageServiceImpl(
    @Autowired private val messageRepository: MessageRepository,
    @Autowired private val userStatusService: UserStatusService
) : MessageService {

    override fun saveMessage(dto: MessageDTO): MessageDTO {
        // Determine initial message status based on receiver's online status
        val initialStatus = if (userStatusService.isOnline(dto.receiverPhone)) {
            MessageStatus.DELIVERED
        } else {
            MessageStatus.SENT
        }

        val entity = Message(
            messageId = dto.messageId.ifEmpty { UUID.randomUUID().toString() },
            senderPhone = dto.senderPhone,
            receiverPhone = dto.receiverPhone,
            content = dto.content,
            type = dto.type,
            timestamp = dto.timestamp,
            status = initialStatus
        )

        val saved = messageRepository.save(entity)
        return MessageDTO(
            messageId = saved.messageId,
            senderPhone = saved.senderPhone,
            receiverPhone = saved.receiverPhone,
            content = saved.content,
            type = saved.type,
            timestamp = saved.timestamp,
            status = saved.status
        )
    }

    override fun getConversation(sender: String, receiver: String): List<MessageDTO> {
        val sentMessages = messageRepository.findBySenderPhoneAndReceiverPhoneOrderByTimestampAsc(sender, receiver)
        val receivedMessages = messageRepository.findBySenderPhoneAndReceiverPhoneOrderByTimestampAsc(receiver, sender)
        val allMessages = (sentMessages + receivedMessages).sortedBy { it.timestamp }

        return allMessages.map {
            MessageDTO(
                messageId = it.messageId,
                senderPhone = it.senderPhone,
                receiverPhone = it.receiverPhone,
                content = it.content,
                type = it.type,
                timestamp = it.timestamp,
                status = it.status
            )
        }
    }

    override fun markAsRead(messageId: String): MessageDTO {
        val message = messageRepository.findById(messageId).orElseThrow { RuntimeException("Message not found") }
        message.status = MessageStatus.SEEN
        val saved = messageRepository.save(message)

        return MessageDTO(
            messageId = saved.messageId,
            senderPhone = saved.senderPhone,
            receiverPhone = saved.receiverPhone,
            content = saved.content,
            type = saved.type,
            timestamp = saved.timestamp,
            status = saved.status
        )
    }

    override fun markAsDelivered(messageId: String) {
        val message = messageRepository.findById(messageId).orElseThrow { RuntimeException("Message not found") }
        if (message.status == MessageStatus.SENT) {
            message.status = MessageStatus.DELIVERED
            messageRepository.save(message)
        }
    }

    override fun getPendingMessages(receiverPhone: String): List<MessageDTO> {
        return messageRepository.findByReceiverPhoneOrderByTimestampAsc(receiverPhone)
            .filter { it.status == MessageStatus.SENT }
            .map {
                MessageDTO(
                    messageId = it.messageId,
                    senderPhone = it.senderPhone,
                    receiverPhone = it.receiverPhone,
                    content = it.content,
                    type = it.type,
                    timestamp = it.timestamp,
                    status = it.status
                )
            }
    }

    override fun getMessageById(messageId: String): MessageDTO? {
        val message = messageRepository.findById(messageId).orElse(null) ?: return null
        return MessageDTO(
            messageId = message.messageId,
            senderPhone = message.senderPhone,
            receiverPhone = message.receiverPhone,
            content = message.content,
            type = message.type,
            timestamp = message.timestamp,
            status = message.status
        )
    }

}
