package com.netflixclone.service;

import com.netflixclone.dto.MovieDto;
import com.netflixclone.model.Movie;
import com.netflixclone.model.User;
import com.netflixclone.repository.MovieRepository;
import com.netflixclone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Map<String, List<MovieDto>> getMoviesByCategory(String username) {
        Set<Long> watchlistIds = watchlistIdsFor(username);

        List<Movie> all = movieRepository.findAll();
        Map<String, List<MovieDto>> grouped = new LinkedHashMap<>();

        for (Movie m : all) {
            grouped.computeIfAbsent(m.getCategory(), k -> new java.util.ArrayList<>())
                   .add(toDto(m, watchlistIds));
        }
        return grouped;
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getFeatured(String username) {
        Set<Long> watchlistIds = watchlistIdsFor(username);
        return movieRepository.findByFeaturedTrue().stream()
                .map(m -> toDto(m, watchlistIds))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MovieDto getById(Long id, String username) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        return toDto(movie, watchlistIdsFor(username));
    }

    @Transactional(readOnly = true)
    public List<MovieDto> search(String query, String username) {
        Set<Long> watchlistIds = watchlistIdsFor(username);
        return movieRepository
                .findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(query, query).stream()
                .map(m -> toDto(m, watchlistIds))
                .collect(Collectors.toList());
    }

    private Set<Long> watchlistIdsFor(String username) {
        if (username == null) return Set.of();
        return userRepository.findByUsername(username)
                .map(u -> u.getWatchlist().stream().map(Movie::getId).collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    private MovieDto toDto(Movie m, Set<Long> watchlistIds) {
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
                .inWatchlist(watchlistIds.contains(m.getId()))
                .build();
    }
}
