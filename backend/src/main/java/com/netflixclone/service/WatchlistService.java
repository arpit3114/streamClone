package com.netflixclone.service;

import com.netflixclone.dto.MovieDto;
import com.netflixclone.model.Movie;
import com.netflixclone.model.User;
import com.netflixclone.repository.MovieRepository;
import com.netflixclone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    @Transactional(readOnly = true)
    public List<MovieDto> getWatchlist(String username) {
        User user = getUser(username);
        return user.getWatchlist().stream()
                .map(m -> toDto(m, true))
                .collect(Collectors.toList());
    }

    @Transactional
    public void addToWatchlist(String username, Long movieId) {
        User user = getUser(username);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        user.getWatchlist().add(movie);
        userRepository.save(user);
    }

    @Transactional
    public void removeFromWatchlist(String username, Long movieId) {
        User user = getUser(username);
        user.getWatchlist().removeIf(m -> m.getId().equals(movieId));
        userRepository.save(user);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private MovieDto toDto(Movie m, boolean inWatchlist) {
        return MovieDto.builder()
                .id(m.getId())
                .title(m.getTitle())
                .description(m.getDescription())
                .posterUrl(m.getPosterUrl())
                .backdropUrl(m.getBackdropUrl())
                .videoUrl(m.getVideoUrl())
                .category(m.getCategory())
                .genre(m.getGenre())
                .releaseYear(m.getReleaseYear())
                .rating(m.getRating())
                .duration(m.getDuration())
                .maturityRating(m.getMaturityRating())
                .featured(m.getFeatured())
                .inWatchlist(inWatchlist)
                .build();
    }
}
