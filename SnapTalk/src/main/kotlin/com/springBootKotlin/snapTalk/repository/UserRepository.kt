package com.springBootKotlin.snapTalk.repository

import com.springBootKotlin.snapTalk.entity.User
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface UserRepository : MongoRepository<User, String>{

    fun findByPhone(phone: String): Optional<User>
    fun existsByPhone(phone: String): Boolean
    fun existsByUsername(username: String): Boolean
}