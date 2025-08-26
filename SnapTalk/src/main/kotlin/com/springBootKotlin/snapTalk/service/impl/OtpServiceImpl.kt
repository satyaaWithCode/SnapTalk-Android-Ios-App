package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.entity.OtpEntity
import com.springBootKotlin.snapTalk.exception.OtpValidationException
import com.springBootKotlin.snapTalk.repository.OtpRepository
import com.springBootKotlin.snapTalk.service.OtpService
import com.springBootKotlin.snapTalk.service.TwilioService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import kotlin.random.Random

@Service
class OtpServiceImpl(

    @Autowired
    val otpRepository: OtpRepository,

    @Autowired
    val twilioService: TwilioService

) : OtpService {

    override fun sendPhoneOtp(phone: String?) {
        if (phone.isNullOrBlank()) {
            throw IllegalArgumentException("Phone number must not be null or blank")
        }

        val cleanPhone = normalizePhone(phone)
        val otp = generateOtp()

        val otpEntity = otpRepository.findById(cleanPhone).orElse(OtpEntity())

        otpEntity.identifier = cleanPhone
        otpEntity.otp = otp
        otpEntity.expiry = LocalDateTime.now().plusMinutes(10)

        otpRepository.save(otpEntity)

        // Uncomment if you want to send via Twilio
        // twilioService.sendOtp(cleanPhone, otp)
        println("Generated OTP for phone $cleanPhone: $otp")
    }

    override fun verifyOtp(identifier: String?, otp: String?): String {
        if (identifier.isNullOrBlank() || otp.isNullOrBlank()) {
            throw IllegalArgumentException("Identifier and OTP must not be null or blank")
        }

        val cleanIdentifier = normalizePhone(identifier)
        val entity = otpRepository.findById(cleanIdentifier)
            .orElseThrow { OtpValidationException("OTP not found.") }

        if (entity.expiry.isBefore(LocalDateTime.now())) {
            otpRepository.deleteById(cleanIdentifier)
            throw OtpValidationException("OTP expired.")
        }

        if (entity.otp != otp) {
            throw OtpValidationException("Invalid OTP.")
        }

        // Delete OTP after successful verification
        otpRepository.deleteById(cleanIdentifier)
        return "OTP verified successfully!"
    }

    private fun generateOtp(): String {
        return Random.nextInt(100000, 999999).toString()
    }

    private fun normalizePhone(phone: String): String {
        // Remove all non-digit characters (e.g., +91, spaces)
        return phone.replace("[^0-9]".toRegex(), "")
    }
}
