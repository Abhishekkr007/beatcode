package com.codetracker.service;

import com.codetracker.dto.FetchedProblem;
import com.codetracker.model.Platform;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Talks to the official, free Codeforces API (no auth required):
 * https://codeforces.com/api/user.status?handle=X&from=1&count=N
 *
 * We only care about accepted ("OK") submissions, deduplicated per problem
 * (a problem can be submitted many times before it's solved).
 */
@Slf4j
@Service
public class CodeforcesService {

    private static final String STATUS_URL = "https://codeforces.com/api/user.status?handle=%s&from=1&count=%d";
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Kolkata");

    private final RestTemplate restTemplate;

    public CodeforcesService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Fetches recent accepted submissions for a handle. Returns an empty list
     * (rather than throwing) if the handle is invalid or Codeforces is unreachable,
     * so a flaky/renamed handle doesn't take down the whole dashboard sync.
     */
    public List<FetchedProblem> fetchRecentAccepted(String handle, int count) {
        if (handle == null || handle.isBlank()) {
            return List.of();
        }
        try {
            String url = String.format(STATUS_URL, handle.trim(), count);
            JsonNode root = restTemplate.getForObject(url, JsonNode.class);
            if (root == null || !"OK".equals(root.path("status").asText())) {
                log.warn("Codeforces API returned non-OK status for handle {}: {}", handle, root);
                return List.of();
            }

            // Keep only the first (earliest-seen-in-this-page) accepted submission per problem.
            Map<String, FetchedProblem> byProblem = new LinkedHashMap<>();
            for (JsonNode submission : root.path("result")) {
                if (!"OK".equals(submission.path("verdict").asText())) {
                    continue;
                }
                JsonNode problem = submission.path("problem");
                String problemKey = problem.path("contestId").asText() + problem.path("index").asText();
                String name = problem.path("name").asText();

                StringBuilder tags = new StringBuilder();
                for (JsonNode tag : problem.path("tags")) {
                    if (!tags.isEmpty()) tags.append(",");
                    tags.append(tag.asText());
                }
                String rawTags = tags.toString();
                var primaryTopic = TagNormalizer.normalize(rawTags.isBlank() ? null : rawTags.split(",")[0]);

                long epochSeconds = submission.path("creationTimeSeconds").asLong();
                LocalDateTime solvedAt = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), APP_ZONE);

                byProblem.putIfAbsent(problemKey, new FetchedProblem(
                        Platform.CODEFORCES, problemKey, name, primaryTopic, rawTags, solvedAt));
            }
            return new ArrayList<>(byProblem.values());
        } catch (Exception e) {
            log.warn("Failed to fetch Codeforces submissions for handle {}: {}", handle, e.getMessage());
            return List.of();
        }
    }
}
