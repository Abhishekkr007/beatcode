package com.codetracker.dto;

import com.codetracker.model.Platform;
import com.codetracker.model.Topic;

import java.time.LocalDateTime;

/**
 * Platform-agnostic shape both fetch services normalize into, before it gets
 * persisted as a ProblemSolved row.
 */
public record FetchedProblem(
        Platform platform,
        String problemKey,
        String problemName,
        Topic primaryTopic,
        String rawTags,
        LocalDateTime solvedAt
) {
}
