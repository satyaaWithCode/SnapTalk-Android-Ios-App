package com.springBootKotlin.snapTalk.controller


import com.springBootKotlin.snapTalk.DTO.ApiResponseDTO
import com.springBootKotlin.snapTalk.DTO.UpdateProfileRequestDTO
import com.springBootKotlin.snapTalk.DTO.UserProfileResponseDTO
import com.springBootKotlin.snapTalk.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/user")
class UserController(private val userService: UserService) {

    // Get user profile by phone

    @GetMapping("/profile/{phone}")
    fun getUserProfile(@PathVariable phone: String): ResponseEntity<ApiResponseDTO<UserProfileResponseDTO>> {
        val profile = userService.getUserProfile(phone)
        return if (profile != null) {
            ResponseEntity.ok(
                ApiResponseDTO(
                    timestamp = LocalDateTime.now().toString(),
                    success = true,
                    message = "User profile fetched successfully",
                    data = profile
                )
            )
        } else {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponseDTO(
                    timestamp = LocalDateTime.now().toString(),
                    success = false,
                    message = "User not found",
                    data = null
                )
            )
        }
    }

    // Update user profile

    @PutMapping("/profile/{phone}")
    fun updateUserProfile(
        @PathVariable phone: String,
        @RequestBody request: UpdateProfileRequestDTO
    ): ResponseEntity<ApiResponseDTO<UserProfileResponseDTO>> {
        val updatedProfile = userService.updateUserProfile(phone, request)
        return ResponseEntity.ok(
            ApiResponseDTO(
                timestamp = LocalDateTime.now().toString(),
                success = true,
                message = "User profile updated successfully",
                data = updatedProfile
            )
        )
    }
}
