package com.springBootKotlin.snapTalk.service

import com.springBootKotlin.snapTalk.DTO.UpdateProfileRequestDTO
import com.springBootKotlin.snapTalk.DTO.UserProfileResponseDTO
import com.springBootKotlin.snapTalk.entity.User

interface UserService {

    //After verifying otp data will store  who user use this WhatsAap
    fun createUserIfNotExists(phone: String): User
    fun getByPhone(phone: String): User?

    //for Profile photo,image ,lastSeen, isOnline

    fun getUserProfile(phone: String): UserProfileResponseDTO?
    fun updateUserProfile(phone: String, request: UpdateProfileRequestDTO): UserProfileResponseDTO

    fun getContacts(phone: String): List<String>
    fun getAllUsers(): List<String>


}