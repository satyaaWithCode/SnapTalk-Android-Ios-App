package com.springBootKotlin.snapTalk.repository

import com.springBootKotlin.snapTalk.entity.Story
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface StoryRepository : MongoRepository<Story, String> {

    // Fetch all active stories after a given time
    fun findByExpiresAtAfter(now: LocalDateTime): List<Story>

    // Fetch stories for multiple owners that haven't expired, ordered by timestamp desc
    fun findByOwnerPhoneInAndExpiresAtAfterOrderByTimestampDesc(
        ownerPhones: Collection<String>,
        now: LocalDateTime
    ): List<Story>

    // Fetch stories for a single owner that haven't expired, ordered by timestamp desc
    fun findByOwnerPhoneAndExpiresAtAfterOrderByTimestampDesc(
        ownerPhone: String,
        now: LocalDateTime
    ): List<Story>

    // Fetch expired stories (for cleanup)
    fun findByExpiresAtBefore(now: LocalDateTime): List<Story>
}
