package com.codetracker.scheduler;

import com.codetracker.dto.DashboardView;
import com.codetracker.model.AppUser;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.repository.PushSubscriptionRepository;
import com.codetracker.service.EmailNotificationService;
import com.codetracker.service.GoalService;
import com.codetracker.service.WebPushService;
import com.codetracker.service.WebhookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * The daily nudge: sync everyone's submissions, recompute their dashboard,
 * then fan out to whichever channels they've configured (email, Discord/Slack
 * webhook, browser web push). All three no-op safely if unconfigured/unset
 * for a given user, so this loop doesn't need to branch on who has what set up.
 *
 * Native app push (FCM/APNs) still needs an actual mobile app to register a
 * device token, so it isn't here - see README.
 *
 * Cron below fires at 20:00 IST daily - change to taste. A per-user custom
 * reminder time is a natural phase-2 addition (store it on AppUser, loop and
 * check "is it this user's reminder hour right now" instead of one global cron).
 */
@Slf4j
@Component
public class ReminderScheduler {

    private final AppUserRepository userRepository;
    private final GoalService goalService;
    private final EmailNotificationService emailNotificationService;
    private final WebhookService webhookService;
    private final WebPushService webPushService;
    private final PushSubscriptionRepository pushSubscriptionRepository;

    public ReminderScheduler(AppUserRepository userRepository, GoalService goalService,
                              EmailNotificationService emailNotificationService, WebhookService webhookService,
                              WebPushService webPushService, PushSubscriptionRepository pushSubscriptionRepository) {
        this.userRepository = userRepository;
        this.goalService = goalService;
        this.emailNotificationService = emailNotificationService;
        this.webhookService = webhookService;
        this.webPushService = webPushService;
        this.pushSubscriptionRepository = pushSubscriptionRepository;
    }

    @Scheduled(cron = "0 0 20 * * *", zone = "Asia/Kolkata")
    public void sendDailyReminders() {
        for (AppUser user : userRepository.findAll()) {
            try {
                goalService.syncSubmissions(user);
                userRepository.save(user);
                DashboardView view = goalService.buildDashboard(user);

                log.info("[reminder] {} -> {}/{} solved today. \"{}\" (streak: {})",
                        user.getUsername(), view.solvedToday(), view.goal(),
                        view.motivationMessage(), view.currentStreak());

                emailNotificationService.sendDailyReminder(user, view);
                webhookService.notify(user, view);
                webPushService.sendToAll(pushSubscriptionRepository.findByUser(user), view.motivationMessage());
            } catch (Exception e) {
                log.warn("Reminder job failed for user {}: {}", user.getUsername(), e.getMessage());
            }
        }
    }
}
