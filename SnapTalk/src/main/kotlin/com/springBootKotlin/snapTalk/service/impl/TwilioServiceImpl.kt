package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.service.TwilioService
import com.twilio.Twilio
import com.twilio.rest.api.v2010.account.Message
import com.twilio.type.PhoneNumber
import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class TwilioServiceImpl : TwilioService {

    @Value("\${twilio.account.sid}")
    private val accountSid: String? = null // from Twilio

    @Value("\${twilio.auth.token}")
    private val authToken: String? = null // from Twilio

    @Value("\${twilio.phone.number}")
    private val from: String? = null

    @PostConstruct
    fun init() {
        Twilio.init(accountSid, authToken)
    }

    override fun sendOtp(to: String?, otp: String?) {
        val message = "$otp is your One Time Password (OTP) for login/signup at snapTalk. " +
                "This OTP will only be valid for 10 minutes. -snapTalk"

        Message.creator(
            PhoneNumber(to),
            PhoneNumber(from),
            message
        ).create()
    }
}
