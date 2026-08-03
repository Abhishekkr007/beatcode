package com.codetracker.service;

import com.codetracker.dto.DashboardView;
import com.codetracker.model.AppUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Posts the daily nudge to a Discord (or Slack) incoming webhook the user
 * configured in /setup. This is an OUTBOUND webhook - us calling out to
 * Discord/Slack's URL - not an inbound one. Worth being precise about that
 * distinction: Codeforces/LeetCode/clist.by don't offer webhooks themselves
 * (no way for them to push events to us), which is exactly why
 * ReminderScheduler polls on a cron instead of reacting to a push. This class
 * is the one genuine webhook in the system, and it flows the other way.
 *
 * Discord's incoming-webhook payload is {"content": "..."}; Slack's is
 * {"text": "..."}. Discord URLs contain "discord.com/api/webhooks", so we
 * branch on that to pick the right key - if you're using something else,
 * adjust buildPayload().
 */
@Slf4j
@Service
public class WebhookService {

    private final RestTemplate restTemplate;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void notify(AppUser user, DashboardView view) {
        notifyPlain(user, buildMessage(user, view));
    }

    /** Generic send, used by anything that isn't tied to a DashboardView (e.g. contest reminders). */
    public void notifyPlain(AppUser user, String message) {
        String url = user.getDiscordWebhookUrl();
        if (url == null || url.isBlank()) {
            return;
        }
        try {
            Map<String, Object> payload = buildPayload(url, message);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            restTemplate.postForEntity(url, new HttpEntity<>(payload, headers), String.class);
        } catch (Exception e) {
            log.warn("Failed to post webhook for {}: {}", user.getUsername(), e.getMessage());
        }
    }

    /**
     * Fires a one-off test message at whatever URL is passed in - used by the
     * "send test message" button on /setup so you can confirm a webhook is
     * wired up correctly without waiting for the 8pm cron. Deliberately takes
     * a raw URL rather than an AppUser, since the point is to test the value
     * sitting in the form field before it's even been saved. Unlike
     * notifyPlain, this does NOT swallow exceptions - the caller needs to
     * know if it failed so it can show that in the UI.
     */
    public void sendTest(String url) {
        Map<String, Object> payload = buildPayload(url, "🔔 Test notification from CodeStreak — your webhook is connected!");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        restTemplate.postForEntity(url, new HttpEntity<>(payload, headers), String.class);
    }

    private Map<String, Object> buildPayload(String url, String message) {
        if (url.contains("discord.com/api/webhooks")) {
            return Map.of("content", message);
        }
        // Slack (and most Slack-compatible webhook receivers) use "text".
        return Map.of("text", message);
    }

    private String buildMessage(AppUser user, DashboardView view) {
        return String.format("**%s** - %d/%d solved today. %s (streak: %d 🔥)",
                user.getUsername(), view.solvedToday(), view.goal(), view.motivationMessage(), view.currentStreak());
    }
}
