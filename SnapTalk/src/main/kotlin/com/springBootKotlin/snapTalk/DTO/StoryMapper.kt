package com.springBootKotlin.snapTalk.DTO

import com.springBootKotlin.snapTalk.entity.Story

fun Story.toDTO(): StoryDTO {
    return StoryDTO(
        storyId = this.storyId,
        ownerPhone = this.ownerPhone,
        contentUrl = this.contentUrl,
        caption = this.caption,
        timestamp = this.timestamp,
        expiresAt = this.expiresAt,
        viewersCount = this.viewers.size,
        viewers = this.viewers
    )
}
