package com.netflixclone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiRecommendRequest {
    @NotBlank
    @Size(max = 500)
    private String query;
}
