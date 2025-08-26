package com.springBootKotlin.snapTalk.repository

import com.springBootKotlin.snapTalk.entity.CallEntity
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query

interface CallRepository : MongoRepository<CallEntity, String> {

//    fun findByCallerIdOrReceiverId(userId: String, userId2: String): List<CallEntity>

    @Query("{ \$or: [ { 'callerId': ?0 }, { 'receiverId': ?0 } ] }")
    fun findByUserId(userId: String): List<CallEntity>
}