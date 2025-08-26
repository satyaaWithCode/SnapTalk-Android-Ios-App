package com.springBootKotlin.snapTalk.service

interface TwilioService {

    fun sendOtp(toPhone: String?, otp: String?)
}