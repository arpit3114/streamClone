package com.netflixclone.controller;

import com.netflixclone.dto.ErrorResponse;
import com.netflixclone.dto.MovieDto;
import com.netflixclone.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public ResponseEntity<Map<String, List<MovieDto>>> getAllGrouped(Authentication auth) {
        return ResponseEntity.ok(movieService.getMoviesByCategory(usernameOf(auth)));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<MovieDto>> getFeatured(Authentication auth) {
        return ResponseEntity.ok(movieService.getFeatured(usernameOf(auth)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id, Authentication auth) {
        try {
            return ResponseEntity.ok(movieService.getById(id, usernameOf(auth)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<MovieDto>> search(@RequestParam String q, Authentication auth) {
        return ResponseEntity.ok(movieService.search(q, usernameOf(auth)));
    }

    private String usernameOf(Authentication auth) {
        return auth != null ? auth.getName() : null;
    }
}
