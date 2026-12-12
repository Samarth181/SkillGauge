package com.skillgauge.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgauge.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Sends the resume and job description to Google Gemini and reads the JSON result back.
@Service
public class GeminiService {

    // Gemini can return a small list for each field. The schema makes the response predictable.
    private static final String RESPONSE_SCHEMA = """
            {
              "type": "OBJECT",
              "properties": {
                "readinessScore": { "type": "INTEGER" },
                "matchedSkills": { "type": "ARRAY", "items": { "type": "STRING" } },
                "missingSkills": { "type": "ARRAY", "items": { "type": "STRING" } },
                "skillsToLearn": { "type": "ARRAY", "items": { "type": "STRING" } },
                "recommendations": { "type": "ARRAY", "items": { "type": "STRING" } }
              },
              "required": ["readinessScore", "matchedSkills", "missingSkills",
                           "skillsToLearn", "recommendations"]
            }
            """;

    private final RestClient restClient = RestClient.builder().build();
    private final ObjectMapper objectMapper;
    private final JsonNode responseSchema;
    private final String apiKey;
    private final String model;
    private final String baseUrl;

    public GeminiService(ObjectMapper objectMapper,
                         @Value("${gemini.api-key}") String apiKey,
                         @Value("${gemini.model}") String model,
                         @Value("${gemini.base-url}") String baseUrl) {
        this.objectMapper = objectMapper;
        this.responseSchema = readSchema(objectMapper);
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    public GeminiResult analyze(String resumeText, String jobDescription) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Gemini API key is not configured. Set the GEMINI_API_KEY environment variable on the backend.");
        }

        Map<String, Object> request = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", buildPrompt(resumeText, jobDescription))))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", responseSchema,
                        "temperature", 0.2));

        String url = baseUrl + "/models/" + model + ":generateContent?key=" + apiKey;
        String body;

        try {
            body = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini could not analyze this resume: " + geminiErrorMessage(e));
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Could not reach the Gemini API. Check your internet connection and try again.");
        }

        return readResult(body);
    }

    private GeminiResult readResult(String body) {
        if (body == null || body.isBlank()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini returned an empty response. Please try again.");
        }

        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");

            // Gemini 2.5 can return a "thought" part before the real answer.
            // Join the non-thought text parts, which contain our JSON result.
            StringBuilder answer = new StringBuilder();
            if (parts.isArray()) {
                for (JsonNode part : parts) {
                    if (part.path("thought").asBoolean(false)) continue;
                    String partText = part.path("text").asText("");
                    if (!partText.isBlank()) {
                        if (answer.length() > 0) answer.append("\n");
                        answer.append(partText);
                    }
                }
            }

            if (answer.length() == 0) {
                String blockReason = root.path("promptFeedback").path("blockReason").asText("");
                if (!blockReason.isBlank()) {
                    throw new ApiException(HttpStatus.BAD_GATEWAY,
                            "Gemini blocked this request (" + blockReason + "). Try a different resume or job description.");
                }
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini returned an empty response. Please try again.");
            }

            JsonNode result = objectMapper.readTree(answer.toString());
            if (!result.path("readinessScore").isNumber()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini returned an unexpected response. Please try again.");
            }

            int score = Math.max(0, Math.min(100, result.path("readinessScore").asInt()));
            return new GeminiResult(
                    score,
                    readList(result.path("matchedSkills")),
                    readList(result.path("missingSkills")),
                    readList(result.path("skillsToLearn")),
                    readList(result.path("recommendations")));
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini returned a response we could not read. Please try again.");
        }
    }

    private List<String> readList(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (!node.isArray()) return result;

        for (JsonNode item : node) {
            String value = item.asText("").replaceAll("\\s+", " ").trim();
            if (!value.isEmpty() && !result.contains(value)) {
                result.add(value);
            }
            if (result.size() == 15) break;
        }
        return result;
    }

    private String buildPrompt(String resumeText, String jobDescription) {
        return """
                You are an experienced technical recruiter. Compare the candidate's resume with the job description.
                Give an honest readiness score between 0 and 100 for this specific job.

                Rules:
                - matchedSkills: skills, tools or qualifications clearly present in BOTH texts (max 12).
                - missingSkills: important skills from the job description that are not in the resume (max 12).
                - skillsToLearn: 3 to 6 concrete skills the candidate should learn next, most important first.
                - recommendations: 3 to 5 short, specific, actionable recommendations.
                - Keep each skill short (1 to 4 words). Do not repeat items. Use plain text, no markdown.
                - Base your answer only on the two texts below.

                === RESUME ===
                %s

                === JOB DESCRIPTION ===
                %s
                """.formatted(resumeText, jobDescription);
    }

    private String geminiErrorMessage(RestClientResponseException e) {
        try {
            JsonNode root = objectMapper.readTree(e.getResponseBodyAsString());
            String message = root.path("error").path("message").asText("");
            if (!message.isBlank()) {
                return message.length() > 300 ? message.substring(0, 300) : message;
            }
        } catch (Exception ignored) {
            // Fall through to the HTTP status message.
        }
        return "HTTP " + e.getStatusCode().value();
    }

    private static JsonNode readSchema(ObjectMapper objectMapper) {
        try {
            return objectMapper.readTree(RESPONSE_SCHEMA);
        } catch (Exception e) {
            throw new IllegalStateException("Invalid Gemini response schema", e);
        }
    }

    // The fields Gemini returns for one analysis.
    public record GeminiResult(int readinessScore, List<String> matchedSkills,
                               List<String> missingSkills, List<String> skillsToLearn,
                               List<String> recommendations) {}
}
