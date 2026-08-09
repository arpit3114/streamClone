package com.netflixclone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiRecommendResponse {
    /** Claude's conversational explanation of why it picked these titles */
    private String message;
    /** Full movie details for the recommended titles, in Claude's chosen order */
    private List<MovieDto> recommendations;
}
