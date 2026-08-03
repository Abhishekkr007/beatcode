package com.codetracker.service;

import com.codetracker.dto.DashboardView;
import com.codetracker.model.AppUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Plain SMTP email via Spring's JavaMailSender - see README "Setting up email
 * reminders" for how to get SMTP credentials (Gmail app password or a
 * transactional-email provider like SendGrid/Mailgun both work fine here).
 *
 * This is deliberately the notification channel that's fully wired end to
 * end: unlike phone push, it needs no app store, no service worker, and no
 * crypto library - just SMTP credentials - so it's the one that actually
 * reaches your phone today via your email app's own notifications.
 */
@Slf4j
@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;
    private final boolean configured;

    public EmailNotificationService(JavaMailSender mailSender,
                                     @Value("${spring.mail.username:}") String mailUsername) {
        this.mailSender = mailSender;
        this.configured = mailUsername != null && !mailUsername.isBlank();
        if (!configured) {
            log.info("Email reminders are not configured (MAIL_USERNAME unset) - reminder emails will be skipped.");
        }
    }

    public void sendDailyReminder(AppUser user, DashboardView view) {
        if (!configured) {
            return;
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject(subjectFor(view));
            message.setText(bodyFor(user, view));
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send reminder email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    private String subjectFor(DashboardView view) {
        if (view.goalMet()) {
            return "✅ Goal smashed, " + view.currentStreak() + " day streak going";
        }
        return "🔥 " + view.solvedToday() + "/" + view.goal() + " today - keep the streak alive";
    }

    private String bodyFor(AppUser user, DashboardView view) {
        return view.motivationMessage() + "\n\n"
                + "Today: " + view.solvedToday() + " / " + view.goal() + " solved\n"
                + "Current streak: " + view.currentStreak() + " days (best: " + view.longestStreak() + ")\n"
                + "Level " + view.levelInfo().level() + " - " + view.levelInfo().title() + "\n\n"
                + "Open CodeStreak to sync and keep it going.";
    }
}
