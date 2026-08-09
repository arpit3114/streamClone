package com.netflixclone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieDto {
    private Long id;
    private String title;
    private String description;
    private String posterUrl;
    private String backdropUrl;
    private String videoUrl;
    private String category;
    private String genre;
    private Integer releaseYear;
    private Double rating;
    private Integer duration;
    private String maturityRating;
    private Boolean featured;
    private boolean inWatchlist;
}
