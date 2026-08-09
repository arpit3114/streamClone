package com.netflixclone.controller;

import com.netflixclone.dto.ErrorResponse;
import com.netflixclone.dto.MovieDto;
import com.netflixclone.service.WatchlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
public class WatchlistController {

    private final WatchlistService watchlistService;

    @GetMapping
    public ResponseEntity<List<MovieDto>> getWatchlist(Authentication auth) {
        return ResponseEntity.ok(watchlistService.getWatchlist(auth.getName()));
    }

    @PostMapping("/{movieId}")
    public ResponseEntity<?> add(@PathVariable Long movieId, Authentication auth) {
        try {
            watchlistService.addToWatchlist(auth.getName(), movieId);
            return ResponseEntity.ok(Map.of("message", "Added to watchlist"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{movieId}")
    public ResponseEntity<?> remove(@PathVariable Long movieId, Authentication auth) {
        watchlistService.removeFromWatchlist(auth.getName(), movieId);
        return ResponseEntity.ok(Map.of("message", "Removed from watchlist"));
    }
}
