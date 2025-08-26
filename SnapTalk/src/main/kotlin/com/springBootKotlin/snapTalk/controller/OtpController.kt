//package com.springBootKotlin.snapTalk.controller
//
//
//
//import com.springBootKotlin.snapTalk.DTO.ApiResponseDTO
//import com.springBootKotlin.snapTalk.DTO.OtpVerifyRequestDTO
//import com.springBootKotlin.snapTalk.DTO.PhoneOtpRequestDTO
//import com.springBootKotlin.snapTalk.service.OtpService
//import org.springframework.http.HttpStatus
//import org.springframework.http.ResponseEntity
//import org.springframework.web.bind.annotation.*
//import java.time.LocalDateTime
//
//@RestController
//@RequestMapping("/api/otp")
//class OtpController(private val otpService: OtpService) {
//
//    @PostMapping("/send")
//    fun sendOtp(@RequestBody request: PhoneOtpRequestDTO): ResponseEntity<ApiResponseDTO<String>> {
//        otpService.sendPhoneOtp(request.phoneNumber)  // service throws exception if phone invalid
//
//        val response: ApiResponseDTO<String> = ApiResponseDTO(
//            timestamp = LocalDateTime.now().toString(),
//            success = true,
//            message = "OTP sent successfully",
//            data = null
//        )
//
//        return ResponseEntity.ok(response)   // explicitly typed, no red line
//    }
//
//
//    @PostMapping("/verify")
//    fun verifyOtp(@RequestBody request: OtpVerifyRequestDTO): ResponseEntity<ApiResponseDTO<String>> {
//        return try {
//            val result = otpService.verifyOtp(request.identifier, request.otp)
//            val response: ApiResponseDTO<String> = if (result != null) {
//                ApiResponseDTO(
//                    timestamp = LocalDateTime.now().toString(),
//                    success = true,
//                    message = result,
//                    data = null
//                )
//            } else {
//                ApiResponseDTO(
//                    timestamp = LocalDateTime.now().toString(),
//                    success = false,
//                    message = "Invalid or expired OTP",
//                    data = null
//                )
//            }
//            ResponseEntity.ok(response)
//        } catch (ex: Exception) {
//            val response: ApiResponseDTO<String> = ApiResponseDTO(
//                timestamp = LocalDateTime.now().toString(),
//                success = false,
//                message = "Error verifying OTP: ${ex.message}",
//                data = null
//            )
//            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response)
//        }
//    }
//}






package com.springBootKotlin.snapTalk.controller

import com.springBootKotlin.snapTalk.DTO.ApiResponseDTO
import com.springBootKotlin.snapTalk.DTO.OtpVerifyRequestDTO
import com.springBootKotlin.snapTalk.DTO.PhoneOtpRequestDTO
import com.springBootKotlin.snapTalk.entity.User
import com.springBootKotlin.snapTalk.service.OtpService
import com.springBootKotlin.snapTalk.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/otp")
class OtpController(
    private val otpService: OtpService,
    private val userService: UserService
) {

    @PostMapping("/send")
    fun sendOtp(@RequestBody request: PhoneOtpRequestDTO): ResponseEntity<ApiResponseDTO<String>> {
        otpService.sendPhoneOtp(request.phoneNumber)  // service throws exception if phone invalid

        val response: ApiResponseDTO<String> = ApiResponseDTO(
            timestamp = LocalDateTime.now().toString(),
            success = true,
            message = "OTP sent successfully",
            data = null
        )

        return ResponseEntity.ok<ApiResponseDTO<String>>(response)
    }

    @PostMapping("/verify")
    fun verifyOtp(@RequestBody request: OtpVerifyRequestDTO): ResponseEntity<ApiResponseDTO<User>> {
        return try {
            // Verify OTP (throws exception if invalid or expired)
            otpService.verifyOtp(request.identifier, request.otp)

            // Normalize phone exactly like in OtpServiceImpl
            val normalizedPhone = request.identifier.replace("[^0-9]".toRegex(), "")

            // Create user if not exists or fetch existing
            val user: User = userService.createUserIfNotExists(normalizedPhone)

            val response = ApiResponseDTO(
                timestamp = LocalDateTime.now().toString(),
                success = true,
                message = "OTP verified & user stored successfully",
                data = user
            )

            ResponseEntity.ok(response)

        } catch (ex: Exception) {
            val response = ApiResponseDTO<User>(
                timestamp = LocalDateTime.now().toString(),
                success = false,
                message = "Error verifying OTP: ${ex.message}",
                data = null
            )

            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response)
        }
    }
}
