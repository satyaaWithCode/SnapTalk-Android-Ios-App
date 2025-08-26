package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.DTO.CallRequestDto
import com.springBootKotlin.snapTalk.DTO.CallResponseDto
import com.springBootKotlin.snapTalk.entity.CallEntity
import com.springBootKotlin.snapTalk.enum.CallStatus
import com.springBootKotlin.snapTalk.exception.CallNotFoundException
import com.springBootKotlin.snapTalk.repository.CallRepository
import com.springBootKotlin.snapTalk.service.CallService
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.Duration

@Service
class CallServiceImpl(
    private val callRepository: CallRepository
) : CallService {

    override fun startCall(request: CallRequestDto): CallResponseDto {
        val call = CallEntity(
            callerId = request.callerId,
            receiverId = request.receiverId,
            callType = request.callType,
            status = CallStatus.ONGOING,
            startedAt = LocalDateTime.now()
        )
        val saved = callRepository.save(call)
        return saved.toDto()
    }

    override fun endCall(callId: String): CallResponseDto {
        val call = callRepository.findById(callId).orElseThrow {
            CallNotFoundException("Call not found with ID: $callId")
        }

        if (call.status != CallStatus.ONGOING) {
            throw IllegalStateException("Call already ended or missed") // optional: can create another custom exception
        }

        val endTime = LocalDateTime.now()
        val duration = Duration.between(call.startedAt, endTime).seconds

        call.endedAt = endTime
        call.durationInSeconds = duration
        call.status = CallStatus.COMPLETED

        val updated = callRepository.save(call)
        return updated.toDto()
    }


    override fun markMissedCall(callId: String): CallResponseDto {
        val call = callRepository.findById(callId).orElseThrow {
            RuntimeException("Call not found with ID: $callId")
        }

        call.status = CallStatus.MISSED
        call.endedAt = LocalDateTime.now()
        call.durationInSeconds = 0
        call.missedCount += 1

        val updated = callRepository.save(call)
        return updated.toDto()
    }

//    override fun getUserCallHistory(userId: String): List<CallResponseDto> {
//        val calls = callRepository.findByCallerIdOrReceiverId(userId, userId)
//        return calls.map { it.toDto() }
//    }

    override fun getUserCallHistory(userId: String): List<CallResponseDto> {
        val calls = callRepository.findByUserId(userId)
            .sortedByDescending { it.startedAt } // optional: newest first
        return calls.map { it.toDto() }
    }


    // helper mapper
    private fun CallEntity.toDto(): CallResponseDto {
        return CallResponseDto(
            id = this.id,
            callerId = this.callerId,
            receiverId = this.receiverId,
            callType = this.callType,
            status = this.status,
            startedAt = this.startedAt,
            endedAt = this.endedAt,
            durationInSeconds = this.durationInSeconds,
            missedCount = this.missedCount
        )
    }
}
