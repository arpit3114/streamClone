package com.netflixclone.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflixclone.dto.AiRecommendResponse;
import com.netflixclone.dto.MovieDto;
import com.netflixclone.model.Movie;
import com.netflixclone.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * "AI Concierge" — takes a natural-language request (e.g. "something like Inception
 * but under two hours") and asks Claude to pick matching titles from the actual
 * movie catalog, returning full movie details for whatever it recommends.
 *
 * Demonstrates: a third-party LLM API integration on the backend, prompt
 * construction grounded in real application data (so Claude can't recommend
 * titles that don't exist in the catalog), and defensive parsing of a model
 * response that's expected to be JSON but isn't guaranteed to be well-formed.
 */
@Service
@RequiredArgsConstructor
public class AnthropicRecommendationService {

    private final MovieRepository movieRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.ai.anthropic.api-key:}")
    private String apiKey;

    @Value("${app.ai.anthropic.model:claude-sonnet-4-5}")
    private String model;

    @Value("${app.ai.anthropic.base-url:https://api.anthropic.com/v1/messages}")
    private String baseUrl;

    public AiRecommendResponse recommend(String userQuery) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "AI concierge isn't configured. Set the ANTHROPIC_API_KEY environment variable to enable it.");
        }

        List<Movie> catalog = movieRepository.findAll();
        String systemPrompt = buildSystemPrompt(catalog);

        try {
            String requestBody = objectMapper.writeValueAsString(new AnthropicRequest(
                    model,
                    500,
                    systemPrompt,
                    List.of(new AnthropicMessage("user", userQuery))
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .header("Content-Type", "application/json")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException("Claude API returned status " + response.statusCode() + ": " + response.body());
            }

            return parseModelResponse(response.body(), catalog);

        } catch (java.io.IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Failed to reach the Claude API: " + e.getMessage(), e);
        }
    }

    private String buildSystemPrompt(List<Movie> catalog) {
        String catalogListing = catalog.stream()
                .map(m -> String.format("- \"%s\" (%s, %d): %s", m.getTitle(), m.getGenre(), m.getReleaseYear(), m.getDescription()))
                .collect(Collectors.joining("\n"));

        return """
                You are a movie recommendation assistant for a streaming app called Streamlix.
                You may ONLY recommend titles from the catalog below — never invent a title.

                CATALOG:
                %s

                Given the user's request, pick 3 to 6 titles from the catalog that best match.
                If nothing matches well, choose the closest options and say so honestly in your message.

                Respond with ONLY raw JSON (no markdown, no code fences, no commentary outside the JSON)
                in exactly this shape:
                {"message": "<one or two friendly sentences explaining your picks>", "titles": ["Exact Title One", "Exact Title Two"]}
                """.formatted(catalogListing);
    }

    private AiRecommendResponse parseModelResponse(String rawResponseBody, List<Movie> catalog) throws java.io.IOException {
        JsonNode root = objectMapper.readTree(rawResponseBody);
        JsonNode contentArray = root.path("content");

        String text = "";
        for (JsonNode block : contentArray) {
            if ("text".equals(block.path("type").asText())) {
                text = block.path("text").asText();
                break;
            }
        }

        String cleaned = text.trim()
                .replaceAll("^```json", "")
                .replaceAll("^```", "")
                .replaceAll("```$", "")
                .trim();

        JsonNode parsed;
        try {
            parsed = objectMapper.readTree(cleaned);
        } catch (Exception e) {
            // Model didn't return clean JSON — fail gracefully instead of a 500
            return new AiRecommendResponse(
                    "I had trouble understanding that request — try rephrasing it?",
                    List.of());
        }

        String message = parsed.path("message").asText("Here's what I'd suggest:");
        List<String> titles = new ArrayList<>();
        for (JsonNode t : parsed.path("titles")) {
            titles.add(t.asText());
        }

        List<MovieDto> matches = titles.stream()
                .map(title -> findByTitle(catalog, title))
                .filter(java.util.Objects::nonNull)
                .map(this::toDto)
                .collect(Collectors.toList());

        return new AiRecommendResponse(message, matches);
    }

    private Movie findByTitle(List<Movie> catalog, String title) {
        return catalog.stream()
                .filter(m -> m.getTitle().equalsIgnoreCase(title.trim()))
                .findFirst()
                .orElse(null);
    }

    private MovieDto toDto(Movie m) {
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
                .inWatchlist(false)
                .build();
    }

    // --- Minimal request DTOs for the Anthropic Messages API ---

    private record AnthropicRequest(String model, int max_tokens, String system, List<AnthropicMessage> messages) {}

    private record AnthropicMessage(String role, String content) {}
}
