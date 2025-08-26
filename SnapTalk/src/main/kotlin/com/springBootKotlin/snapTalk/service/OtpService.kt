package com.springBootKotlin.snapTalk.service

interface OtpService {

    fun sendPhoneOtp(phone: String?)
    fun verifyOtp(identifier: String?, otp: String?): String?

}