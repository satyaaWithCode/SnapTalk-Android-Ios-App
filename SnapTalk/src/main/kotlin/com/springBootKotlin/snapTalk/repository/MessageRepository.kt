package com.springBootKotlin.snapTalk.repository

import com.springBootKotlin.snapTalk.entity.Message
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface MessageRepository : MongoRepository<Message , String> {

    // You can fetch chat history between two users using senderPhone & receiverPhone.

    fun findBySenderPhoneAndReceiverPhoneOrderByTimestampAsc(sender: String, receiver: String): List<Message>
    fun findByReceiverPhoneOrderByTimestampAsc(receiver: String): List<Message>
}