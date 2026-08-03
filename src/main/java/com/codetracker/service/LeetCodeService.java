package com.codetracker.service;

import com.codetracker.dto.FetchedProblem;
import com.codetracker.model.Platform;
import com.codetracker.model.Topic;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * LeetCode has no official public API. This uses the same unofficial GraphQL
 * endpoint LeetCode's own site calls (leetcode.com/graphql) - it works, but it's
 * not a contract they guarantee, so treat failures as "no data" rather than fatal,
 * same as CodeforcesService. If this endpoint ever breaks, swapping in a
 * community wrapper (e.g. alfa-leetcode-api) only requires changing this class.
 *
 * Note: the recentAcSubmissionList query doesn't return topic tags, so everything
 * here lands in Topic.OTHER for now. Enriching each submission with tags would need
 * a second per-problem query (questionData) - worth adding later but skipped in
 * this scaffold to avoid hammering LeetCode with N extra requests per sync.
 */
@Slf4j
@Service
public class LeetCodeService {

    private static final String GRAPHQL_URL = "https://leetcode.com/graphql";
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Kolkata");

    private static final String QUERY = """
            query recentAcSubmissions($username: String!, $limit: Int!) {
              recentAcSubmissionList(username: $username, limit: $limit) {
                id
                title
                titleSlug
                timestamp
              }
            }
            """;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public LeetCodeService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public List<FetchedProblem> fetchRecentAccepted(String username, int limit) {
        if (username == null || username.isBlank()) {
            return List.of();
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Referer", "https://leetcode.com/" + username.trim() + "/");
            headers.set("User-Agent", "coding-goal-tracker/0.1 (personal habit tracker)");

            Map<String, Object> body = Map.of(
                    "query", QUERY,
                    "variables", Map.of("username", username.trim(), "limit", limit)
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            JsonNode response = restTemplate.postForObject(GRAPHQL_URL, request, JsonNode.class);
            if (response == null || response.has("errors")) {
                log.warn("LeetCode GraphQL returned an error for {}: {}", username, response);
                return List.of();
            }

            List<FetchedProblem> results = new ArrayList<>();
            for (JsonNode sub : response.path("data").path("recentAcSubmissionList")) {
                String slug = sub.path("titleSlug").asText();
                String title = sub.path("title").asText();
                long epochSeconds = sub.path("timestamp").asLong();
                LocalDateTime solvedAt = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), APP_ZONE);

                results.add(new FetchedProblem(Platform.LEETCODE, slug, title, Topic.OTHER, "", solvedAt));
            }
            return results;
        } catch (Exception e) {
            log.warn("Failed to fetch LeetCode submissions for {}: {}", username, e.getMessage());
            return List.of();
        }
    }
}
