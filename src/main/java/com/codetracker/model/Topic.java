package com.codetracker.model;

/**
 * Coarse topic buckets used for weak-topic detection and (later) topic-wise goals.
 * Codeforces/LeetCode tag strings get normalized into one of these via TagNormalizer.
 */
public enum Topic {
    ARRAYS,
    STRINGS,
    DYNAMIC_PROGRAMMING,
    GRAPHS,
    TREES,
    GREEDY,
    MATH,
    SORTING,
    BINARY_SEARCH,
    TWO_POINTERS,
    BACKTRACKING,
    HASHING,
    OTHER
}
