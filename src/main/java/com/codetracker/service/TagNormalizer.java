package com.codetracker.service;

import com.codetracker.model.Topic;

import java.util.Locale;

/**
 * Maps a platform's free-text tag (Codeforces tags, LeetCode topicTags) onto our
 * coarse Topic enum. Best-effort and intentionally simple - extend the keyword
 * table as you notice tags landing in OTHER that shouldn't.
 */
public final class TagNormalizer {

    private TagNormalizer() {
    }

    public static Topic normalize(String rawTag) {
        if (rawTag == null || rawTag.isBlank()) {
            return Topic.OTHER;
        }
        String tag = rawTag.toLowerCase(Locale.ROOT);

        if (tag.contains("dp") || tag.contains("dynamic programming")) return Topic.DYNAMIC_PROGRAMMING;
        if (tag.contains("graph") || tag.contains("dfs") || tag.contains("bfs") || tag.contains("shortest path")) return Topic.GRAPHS;
        if (tag.contains("tree")) return Topic.TREES;
        if (tag.contains("greedy")) return Topic.GREEDY;
        if (tag.contains("math") || tag.contains("number theory") || tag.contains("combinatorics")) return Topic.MATH;
        if (tag.contains("sort")) return Topic.SORTING;
        if (tag.contains("binary search")) return Topic.BINARY_SEARCH;
        if (tag.contains("two pointer") || tag.contains("sliding window")) return Topic.TWO_POINTERS;
        if (tag.contains("backtrack")) return Topic.BACKTRACKING;
        if (tag.contains("hash")) return Topic.HASHING;
        if (tag.contains("string")) return Topic.STRINGS;
        if (tag.contains("array") || tag.contains("implementation") || tag.contains("brute force")) return Topic.ARRAYS;

        return Topic.OTHER;
    }
}
