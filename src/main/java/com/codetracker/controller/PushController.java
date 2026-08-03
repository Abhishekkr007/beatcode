package com.codetracker.controller;

import com.codetracker.dto.PushSubscriptionRequest;
import com.codetracker.model.AppUser;
import com.codetracker.model.PushSubscription;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.repository.PushSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Storage/registration side of Web Push. What's NOT here: actually sending a
 * push to a stored subscription - that needs a VAPID-aware library (e.g.
 * nl.martijndwars:webpush) plus a service worker on the frontend that calls
 * navigator.serviceWorker.register() + pushManager.subscribe() and POSTs the
 * result here. See README "Web push - what's left" for the exact steps.
 */
@RestController
@RequiredArgsConstructor
public class PushController {

    private final AppUserRepository userRepository;
    private final PushSubscriptionRepository pushSubscriptionRepository;

    @Value("${app.demo-username}")
    private String demoUsername;

    @Value("${app.vapid.public-key:}")
    private String vapidPublicKey;

    @GetMapping("/push/vapid-public-key")
    public ResponseEntity<String> vapidPublicKey() {
        return ResponseEntity.ok(vapidPublicKey == null ? "" : vapidPublicKey);
    }

    @PostMapping("/push/subscribe")
    public ResponseEntity<Void> subscribe(@RequestBody PushSubscriptionRequest request) {
        AppUser user = userRepository.findByUsername(demoUsername)
                .orElseThrow(() -> new IllegalStateException("Run /setup first"));

        PushSubscription sub = pushSubscriptionRepository.findByUserAndEndpoint(user, request.endpoint())
                .orElseGet(PushSubscription::new);
        sub.setUser(user);
        sub.setEndpoint(request.endpoint());
        sub.setP256dh(request.keys().p256dh());
        sub.setAuth(request.keys().auth());
        pushSubscriptionRepository.save(sub);

        return ResponseEntity.ok().build();
    }
}
