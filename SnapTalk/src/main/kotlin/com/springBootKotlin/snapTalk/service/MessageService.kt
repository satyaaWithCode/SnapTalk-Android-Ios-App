package com.springBootKotlin.snapTalk.service

import com.springBootKotlin.snapTalk.DTO.MessageDTO


interface MessageService {


    fun saveMessage(dto: MessageDTO): MessageDTO
    fun getConversation(sender: String, receiver: String): List<MessageDTO>
    fun markAsRead(messageId: String): MessageDTO

    // NEW methods
    fun getPendingMessages(receiverPhone: String): List<MessageDTO>
    fun markAsDelivered(messageId: String)

    fun getMessageById(messageId: String): MessageDTO?

}