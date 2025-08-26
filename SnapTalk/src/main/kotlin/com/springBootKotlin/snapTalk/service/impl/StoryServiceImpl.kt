package com.springBootKotlin.snapTalk.service.impl

import com.springBootKotlin.snapTalk.DTO.StoryCreateRequestDTO
import com.springBootKotlin.snapTalk.DTO.StoryDTO
import com.springBootKotlin.snapTalk.DTO.StoryRemovedDTO
import com.springBootKotlin.snapTalk.DTO.toDTO
import com.springBootKotlin.snapTalk.entity.Story
import com.springBootKotlin.snapTalk.enum.StoryPrivacy
import com.springBootKotlin.snapTalk.repository.StoryRepository
import com.springBootKotlin.snapTalk.repository.UserRepository
import com.springBootKotlin.snapTalk.service.StoryService
import com.springBootKotlin.snapTalk.service.UserService
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class StoryServiceImpl(

    private val storyRepository: StoryRepository,
    private val userService: UserService,
    private val messagingTemplate: SimpMessagingTemplate,
    private val userRepository: UserRepository
) : StoryService {


    override fun addStory(req: StoryCreateRequestDTO): StoryDTO {
        val story = Story(
            ownerPhone = req.ownerPhone,
            contentUrl = req.contentUrl,
            caption = req.caption,
            privacy = req.privacy,
            customRecipients = req.customRecipients ?: emptySet()
        )
        val saved = storyRepository.save(story)
        val dto = saved.toDTO()

        // Determine recipients based on privacy
        val recipients: Set<String> = when (story.privacy) {
            StoryPrivacy.EVERYONE -> userService.getAllUsers().filter { it != story.ownerPhone }.toSet()
            StoryPrivacy.MY_CONTACTS -> userService.getContacts(story.ownerPhone).toSet()
            StoryPrivacy.NOBODY -> emptySet()
            StoryPrivacy.CUSTOM -> story.customRecipients
        }

        // Real-time push
        recipients.forEach { phone ->
            messagingTemplate.convertAndSend("/queue/stories/$phone", dto)
        }

        // Always push to owner’s own queue
        messagingTemplate.convertAndSend("/queue/stories/${story.ownerPhone}", dto)

        return dto
    }

//
//    override fun getFeedForViewer(viewerPhone: String): List<StoryDTO> {
//        val now = LocalDateTime.now()
//        val allStories = storyRepository.findByExpiresAtAfter(now)
//
//        return allStories.filter { story ->
//            when (story.privacy) {
//                StoryPrivacy.EVERYONE -> true
//                StoryPrivacy.MY_CONTACTS -> userService.getContacts(story.ownerPhone).contains(viewerPhone)
//                StoryPrivacy.NOBODY -> story.ownerPhone == viewerPhone
//                StoryPrivacy.CUSTOM -> story.customRecipients.contains(viewerPhone) || story.ownerPhone == viewerPhone
//            }
//        }.map { it.toDTO() }
//    }

    override fun getFeedForViewer(viewerPhone: String): List<StoryDTO> {
        val now = LocalDateTime.now()
        val allStories = storyRepository.findByExpiresAtAfter(now)

        return allStories.filter { story ->
            when (story.privacy) {
                StoryPrivacy.EVERYONE -> true
                StoryPrivacy.MY_CONTACTS -> {
                    val contacts = userService.getContacts(story.ownerPhone)
                    contacts.contains(viewerPhone) || story.customRecipients.contains(viewerPhone)
                }
                StoryPrivacy.NOBODY -> story.ownerPhone == viewerPhone
                StoryPrivacy.CUSTOM -> story.customRecipients.contains(viewerPhone) || story.ownerPhone == viewerPhone
            }
        }.map { it.toDTO() }
    }


    override fun markViewed(storyId: String, viewerPhone: String) {
        val story = storyRepository.findById(storyId).orElse(null) ?: return

        if (LocalDateTime.now().isAfter(story.expiresAt)) return

        val now = LocalDateTime.now().toString()

        val isNewView = story.viewers.putIfAbsent(viewerPhone, now) == null
        if (isNewView) {
            storyRepository.save(story)

            messagingTemplate.convertAndSend(
                "/queue/story-views/${story.ownerPhone}",
                mapOf(
                    "storyId" to story.storyId,
                    "viewerPhone" to viewerPhone,
                    "viewedAt" to now,
                    "viewsCount" to story.viewers.size
                )
            )
        }
    }




    override fun getMyStories(ownerPhone: String): List<StoryDTO> {
        val now = LocalDateTime.now()
        return storyRepository
            .findByOwnerPhoneAndExpiresAtAfterOrderByTimestampDesc(ownerPhone, now)
            .map { it.toDTO() }
    }


    // Runs every minute to remove expired stories and notify clients
    //The @Scheduled(cron = "0 * * * * *") annotation runs on the server automatically, independent of any frontend call.
    // run every minute automatically

    @Scheduled(cron = "0 * * * * *") // every minute //@Scheduled will helps to automatic delete
    override fun cleanupExpiredStories() {
        val now = LocalDateTime.now()
        val expired = storyRepository.findByExpiresAtBefore(now)
        if (expired.isEmpty()) return

        expired.forEach { story ->
            val removal = StoryRemovedDTO(story.storyId, story.ownerPhone)

            // Notify owner + all their contacts that this story is gone

            val recipients = userService.getContacts(story.ownerPhone)
            (recipients + story.ownerPhone).forEach { phone ->
                messagingTemplate.convertAndSend("/queue/stories-removed/$phone", removal)
            }
        }

        storyRepository.deleteAll(expired)
    }

}