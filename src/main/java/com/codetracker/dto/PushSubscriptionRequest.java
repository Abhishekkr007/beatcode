package com.codetracker.dto;

/** Mirrors the shape of the browser's PushSubscription.toJSON() output. */
public record PushSubscriptionRequest(String endpoint, Keys keys) {
    public record Keys(String p256dh, String auth) {
    }
}
