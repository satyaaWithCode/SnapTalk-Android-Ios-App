package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.DTO.UpdateProfileRequestDTO
import com.springBootKotlin.snapTalk.DTO.UserProfileResponseDTO
import com.springBootKotlin.snapTalk.entity.User
import com.springBootKotlin.snapTalk.repository.UserRepository
import com.springBootKotlin.snapTalk.service.UserService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import kotlin.random.Random

@Service
class UserServiceImpl(

    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder

) : UserService {

    override fun createUserIfNotExists(phone: String): User {
        // Check if user already exists
        val existingUser = userRepository.findByPhone(phone)
        if (existingUser.isPresent) {
            return existingUser.get()
        }

        // Generate a unique username
        var username = "SnapUser${Random.nextInt(1000, 9999)}"
        var attempts = 0
        while (userRepository.existsByUsername(username) && attempts < 5) {
            username = "SnapUser${Random.nextInt(1000, 9999)}"
            attempts++
        }

        // Dummy encoded password
        val encodedPassword = passwordEncoder.encode(
            "pwd-${System.currentTimeMillis()}-${Random.nextInt(100000, 999999)}"
        )

        // Create new user
        val user = User(
            phone = phone,
            username = username,
            password = encodedPassword,
            role = "ROLE_USER"
        )

        return userRepository.save(user)
    }

    override fun getByPhone(phone: String): User? {
        return userRepository.findByPhone(phone).orElse(null)
    }


    //Profile Work

    override fun getUserProfile(phone: String): UserProfileResponseDTO? {
        val user = userRepository.findByPhone(phone).orElse(null) ?: return null
        return UserProfileResponseDTO(
            userId = user.userId,
            phone = user.phone,
            username = user.username,
            profilePicture = user.profilePicture,
        )
    }


    override fun updateUserProfile(phone: String, request: UpdateProfileRequestDTO): UserProfileResponseDTO {
        val user = userRepository.findByPhone(phone)

            .orElseThrow { IllegalArgumentException("User not found with phone: $phone") }

        request.username?.let { user.username = it }
        request.profilePicture?.let { user.profilePicture = it }
        request.lastSeenPrivacy?.let { user.lastSeenPrivacy = it }

        val updatedUser = userRepository.save(user)

        return UserProfileResponseDTO(
            userId = updatedUser.userId,
            phone = updatedUser.phone,
            username = updatedUser.username,
            profilePicture = updatedUser.profilePicture,
            lastSeenPrivacy = updatedUser.lastSeenPrivacy
        )
    }

    override fun getContacts(phone: String): List<String> {
        val user = userRepository.findByPhone(phone).orElse(null) ?: return emptyList()
        return user.contacts ?: emptyList()
    }

    // In UserServiceImpl
    override fun getAllUsers(): List<String> {
        // Assuming you have a UserRepository
        return userRepository.findAll().map { it.phone }
    }



}
