package com.springBootKotlin.snapTalk.service

import com.springBootKotlin.snapTalk.DTO.StoryCreateRequestDTO
import com.springBootKotlin.snapTalk.DTO.StoryDTO

interface StoryService {

    fun addStory(req: StoryCreateRequestDTO): StoryDTO
    fun getFeedForViewer(viewerPhone: String): List<StoryDTO>
    fun markViewed(storyId: String, viewerPhone: String)
    fun getMyStories(ownerPhone: String): List<StoryDTO>
    fun cleanupExpiredStories()



}