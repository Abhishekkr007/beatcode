package com.codetracker.controller;

import com.codetracker.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Backs the "send test message" button on /setup. Lets you confirm a
 * Discord/Slack webhook URL actually works right after pasting it in,
 * instead of waiting for the daily 8pm reminder or an hourly contest check
 * to find out. Intentionally tests the raw URL from the form, not a saved
 * AppUser field, so it works even before you've hit "Save".
 */
@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class WebhookTestController {

    private final WebhookService webhookService;

    @PostMapping("/test")
    public ResponseEntity<Map<String, String>> test(@RequestBody Map<String, String> body) {
        String url = body.get("url");
        if (url == null || url.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", "Paste a webhook URL first."));
        }
        try {
            webhookService.sendTest(url.trim());
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (Exception e) {
            String reason = e.getMessage() == null ? "Request failed" : e.getMessage();
            return ResponseEntity.status(502).body(Map.of("status", "error", "message", reason));
        }
    }
}
