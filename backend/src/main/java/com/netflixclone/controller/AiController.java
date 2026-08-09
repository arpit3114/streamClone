package com.netflixclone.controller;

import com.netflixclone.dto.AiRecommendRequest;
import com.netflixclone.dto.ErrorResponse;
import com.netflixclone.service.AnthropicRecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AnthropicRecommendationService recommendationService;

    @PostMapping("/recommend")
    public ResponseEntity<?> recommend(@Valid @RequestBody AiRecommendRequest request) {
        try {
            return ResponseEntity.ok(recommendationService.recommend(request.getQuery()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(503).body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse("Something went wrong asking the AI concierge."));
        }
    }
}
