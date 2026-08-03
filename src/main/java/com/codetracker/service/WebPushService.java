package com.codetracker.service;

import com.codetracker.model.PushSubscription;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import nl.martijndwars.webpush.Subscription;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Security;
import java.util.List;

/**
 * Sends to browser Web Push subscriptions stored via PushController. Uses
 * nl.martijndwars:webpush (5.x) for VAPID signing + payload encryption.
 *
 * Heads up: this library's exact API (Notification's constructor signature
 * in particular) has shifted a bit across major versions, and this class was
 * written without being able to compile-check it against the real dependency
 * (this sandbox can reach npm but not Maven Central - see README). If the
 * build fails specifically on this file, check whatever version of
 * nl.martijndwars:webpush actually resolved against its javadoc/README for
 * the current Notification/Subscription constructors - the fix should be
 * localized to this one class, nothing else depends on its internals.
 */
@Slf4j
@Service
public class WebPushService {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    private final boolean configured;
    private PushService pushService;

    public WebPushService(@Value("${app.vapid.public-key:}") String publicKey,
                           @Value("${app.vapid.private-key:}") String privateKey) {
        this.configured = isSet(publicKey) && isSet(privateKey);
        if (configured) {
            try {
                this.pushService = new PushService(publicKey, privateKey);
            } catch (Exception e) {
                log.warn("Failed to initialize web push - check VAPID keys are valid: {}", e.getMessage());
                this.pushService = null;
            }
        } else {
            log.info("Web push is not configured (VAPID_PUBLIC_KEY/VAPID_PRIVATE_KEY unset) - push sends skipped.");
        }
    }

    public void sendToAll(List<PushSubscription> subscriptions, String message) {
        if (!configured || pushService == null) {
            return;
        }
        for (PushSubscription sub : subscriptions) {
            try {
                Subscription.Keys keys = new Subscription.Keys(sub.getP256dh(), sub.getAuth());
                Subscription subscription = new Subscription(sub.getEndpoint(), keys);
                Notification notification = new Notification(subscription, message);
                pushService.send(notification);
            } catch (Exception e) {
                log.warn("Failed to send web push (subscription id {}): {}", sub.getId(), e.getMessage());
            }
        }
    }

    private boolean isSet(String s) {
        return s != null && !s.isBlank();
    }
}
