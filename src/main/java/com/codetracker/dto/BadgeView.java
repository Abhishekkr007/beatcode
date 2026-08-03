package com.codetracker.dto;

public record BadgeView(
        String code,
        String name,
        String icon,
        boolean earned
) {
}
