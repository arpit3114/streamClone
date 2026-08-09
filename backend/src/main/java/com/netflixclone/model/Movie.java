package com.netflixclone.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    @Column(name = "backdrop_url", length = 500)
    private String backdropUrl;

    @Column(name = "video_url", length = 500)
    private String videoUrl;

    /** Row grouping shown on the home page, e.g. Trending Now, Action, Comedy */
    @Column(nullable = false, length = 100)
    private String category;

    @Column(length = 100)
    private String genre;

    @Column(name = "release_year")
    private Integer releaseYear;

    private Double rating;

    /** Duration in minutes */
    private Integer duration;

    @Column(name = "maturity_rating", length = 10)
    private String maturityRating;

    @Builder.Default
    private Boolean featured = false;
}
