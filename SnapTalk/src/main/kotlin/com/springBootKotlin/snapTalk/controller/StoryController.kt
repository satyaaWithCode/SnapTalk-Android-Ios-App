package com.springBootKotlin.snapTalk.controller


import com.springBootKotlin.snapTalk.DTO.ApiResponseDTO
import com.springBootKotlin.snapTalk.DTO.StoryCreateRequestDTO
import com.springBootKotlin.snapTalk.DTO.StoryDTO
import com.springBootKotlin.snapTalk.service.StoryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/stories")
class StoryController(
    private val storyService: StoryService
) {

    @PostMapping//owner will add story here
    fun addStory(@RequestBody req: StoryCreateRequestDTO): ResponseEntity<ApiResponseDTO<StoryDTO>> {
        val dto = storyService.addStory(req) //owner will add story here
        return ResponseEntity.ok(
            ApiResponseDTO(
                timestamp = LocalDateTime.now().toString(),
                success = true,
                message = "Story posted",
                data = dto
            )
        )
    }

    @GetMapping("/feed/{viewerPhone}") //in status section user get all status by their contact not seen
    fun getFeed(@PathVariable viewerPhone: String): ResponseEntity<ApiResponseDTO<List<StoryDTO>>> {
        val list = storyService.getFeedForViewer(viewerPhone)
        return ResponseEntity.ok(
            ApiResponseDTO(
                timestamp = LocalDateTime.now().toString(),
                success = true,
                message = "Stories feed fetched",
                data = list
            )
        )
    }

    @GetMapping("/mine/{ownerPhone}") //owner will check who's seen my story with user
    fun myStories(@PathVariable ownerPhone: String): ResponseEntity<ApiResponseDTO<List<StoryDTO>>> {
        val list = storyService.getMyStories(ownerPhone)
        return ResponseEntity.ok(
            ApiResponseDTO(
                timestamp = LocalDateTime.now().toString(),
                success = true,
                message = "My stories fetched",
                data = list
            )
        )
    }

    @PostMapping("/{storyId}/view") //user will view here Perticular story and its fetched
    fun markViewed(
        @PathVariable storyId: String,
        @RequestParam viewerPhone: String
    ): ResponseEntity<ApiResponseDTO<String>> {
        storyService.markViewed(storyId, viewerPhone)
        return ResponseEntity.ok(
            ApiResponseDTO(
                timestamp = LocalDateTime.now().toString(),
                success = true,
                message = "Story view recorded",
                data = "OK"
            )
        )
    }
}
