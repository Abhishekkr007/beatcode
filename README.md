# CodeStreak — Coding Goal Tracker

A Spring Boot backend + Thymeleaf UI that pulls your Codeforces and LeetCode
submissions, tracks a daily problem-solving goal, and gives you a Gen
Z-leaning nudge (dark theme, levels, badges, a squad leaderboard, shareable
streak cards) to keep your streak alive. This is a v1 scaffold — see "What's
intentionally stubbed" below for what's next.

## Running it locally

**One-time setup — generate the Gradle wrapper.**
This project was built in a sandboxed environment with no access to
`services.gradle.org`, so `gradlew` / `gradlew.bat` weren't bundled. You almost
certainly already have Gradle installed (same as `rio-commerce-gateway`), so
just run once from the project root:

```
gradle wrapper --gradle-version 8.7
```

That drops in `gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.jar`.
From then on use `./gradlew` like any normal Spring Boot project. (If you'd
rather skip this, just open the folder in IntelliJ IDEA — it bundles its own
Gradle and will import the project without needing a wrapper at all.)

**Run the app:**

```
./gradlew bootRun
```

Then open http://localhost:8080 — first run redirects you to `/setup` to enter
your Codeforces handle, LeetCode username, daily goal, email, and (optional)
Discord/Slack webhook URL.

Data is stored in a local H2 file database at `./data/codetracker.mv.db`
(created automatically, gitignored). Inspect it any time at
http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/codetracker`,
user `sa`, blank password).

On first run, `DemoDataSeeder` also creates three fake teammates
(`priya.codes`, `rohan_dev`, `arjun.exe`) with seeded solve history, purely so
the Squad/leaderboard screen has something to show before real multi-user
signup exists. Delete `config/DemoDataSeeder.java` once you add that.

## How it's organized

```
model/       JPA entities: AppUser, ProblemSolved, DailyProgress, Platform, Topic,
             UserBadge, Squad, SquadMembership, PushSubscription
repository/  Spring Data JPA repositories
service/     CodeforcesService, LeetCodeService (fetch + normalize),
             GoalService (sync + streak + dashboard), MotivationMessageService,
             LevelService, BadgeService, SquadService,
             EmailNotificationService, WebhookService, WebPushService
scheduler/   ReminderScheduler — daily @Scheduled job, fans out to email + webhook + web push
controller/  DashboardController, SetupController, SquadController, ShareController
             (Thymeleaf pages), ApiController (JSON), PushController (Web Push subscribe)
config/      RestClientConfig, DemoDataSeeder
templates/   dashboard.html, setup.html, squad.html, share.html
static/css/  style.css — dark, neon, bento-grid design system
static/      sw.js — service worker for Web Push
```

## What's already working

- Codeforces sync via the official public API (no auth needed).
- LeetCode sync via the unofficial GraphQL endpoint (works, but not a
  contract LeetCode guarantees — see the comment in `LeetCodeService`).
- Daily goal tracking, streak + longest-streak calculation.
- Levels/XP (50 XP per solved problem, 500 XP per level) and 5 badges
  (7-day streak, 30-day streak, Century Club, Night Owl, DP Master).
- A Squad tab: one shared weekly goal + a global leaderboard.
- A `/share` page styled as a 9:16 story card — screenshot-to-share for now
  (see below for what a real downloadable image would need).
- Real email reminders via SMTP (see "Setting up email reminders").
- A real outbound Discord/Slack webhook for the daily nudge (see "Setting up
  a webhook").
- Real browser Web Push notifications (see "Setting up web push") — the one
  piece here that couldn't be compile-checked in the sandbox this was built
  in, flagged clearly below.
- A REST endpoint (`/api/dashboard`) so a future mobile app doesn't need a
  backend rewrite.

## Notifications — what's real vs. scaffolded

Three different things got lumped under "notifications" while building this,
worth being precise about:

**Email (fully working).** `EmailNotificationService` sends via plain SMTP —
no app store, no service worker, no crypto library needed. This is the
channel that actually reaches your phone *today*, via your email app's own
notification. See "Setting up email reminders" below.

**Outbound webhook (fully working).** `WebhookService` posts the daily nudge
to a Discord or Slack incoming-webhook URL you paste into `/setup`. Note the
direction: this is *us* calling out to Discord/Slack, not them calling us.
Codeforces, LeetCode, and clist.by don't expose webhooks themselves — there's
no way for them to push "you have a new submission" or "a contest is
starting" at us — which is exactly why `ReminderScheduler` polls on a cron
instead of reacting to an event. If you were picturing a webhook that fires
*into* CodeStreak from an external source, that's a different, less common
need (a public endpoint others POST to) — doable, but nothing currently needs
it, so it isn't built.

**Real phone push (now fully wired end to end).** `PushSubscription` +
`PushController` (`/push/subscribe`, `/push/vapid-public-key`) store browser
subscriptions; `static/sw.js` receives them; the "🔔 enable push
notifications" button on the dashboard registers the service worker,
requests permission, and subscribes; `WebPushService` (using
`nl.martijndwars:webpush`) sends to every stored subscription from
`ReminderScheduler`. See "Setting up web push" below for the one thing left
to do: generate your own keys.

One honest caveat: `WebPushService` was written without being able to
compile-check it against the real `nl.martijndwars:webpush` dependency (this
sandbox could reach npm to generate VAPID keys, but not Maven Central to pull
the library itself — see the note at the top of that file). Its core API has
been stable across versions, but if the build fails specifically on
`WebPushService.java`, it's a one-file fix — check that library's javadoc for
its current `Notification`/`Subscription` constructors for whatever version
resolves.

Web Push works in Chrome/Edge on Android today, and Safari on iOS 16.4+ *if*
the site has been added to the home screen as a PWA. For a true native app
notification (no PWA requirement), the path is Firebase Cloud Messaging —
same idea, different SDK, needs an actual mobile app to register a device
token in the first place.

### Setting up email reminders

1. If using Gmail: turn on 2-Step Verification, then create an
   [App Password](https://myaccount.google.com/apppasswords).
2. Set env vars before running (or edit `application.yml` directly, but don't
   commit real credentials):
   ```
   export MAIL_USERNAME=you@gmail.com
   export MAIL_PASSWORD=your-16-char-app-password
   ```
3. Enter your email in `/setup`. `EmailNotificationService` skips sending
   entirely (and logs that it's unconfigured) if `MAIL_USERNAME` is unset, so
   nothing breaks if you don't set this up.

### Setting up a webhook

**Discord:** Server Settings → Integrations → Webhooks → New Webhook → Copy
Webhook URL. Paste it into `/setup`.

**Slack:** create an [Incoming Webhook](https://api.slack.com/messaging/webhooks)
for a channel and paste that URL instead — `WebhookService` picks the right
JSON payload shape (`content` vs `text`) based on whether the URL contains
`discord.com/api/webhooks`.

### Setting up web push

Generate your own VAPID keypair (takes a few seconds, no account needed):

```
npx web-push generate-vapid-keys
```

Then set both as env vars before running:

```
export VAPID_PUBLIC_KEY=<public key>
export VAPID_PRIVATE_KEY=<private key>
```

Open the dashboard, click "🔔 enable push notifications", accept the browser
permission prompt, and you're subscribed. Until these env vars are set,
`WebPushService` logs that it's unconfigured and skips sending — nothing
breaks, the button will just say push isn't configured yet.

## What's intentionally stubbed for you to build next

- **LeetCode topic tags.** The `recentAcSubmissionList` query doesn't return
  tags, so LeetCode problems land in topic `OTHER`. A per-problem
  `questionData` query would fix this but adds N extra requests per sync.
- **Multi-user / auth.** Everything is keyed off `AppUser` already, and Squad
  membership/leaderboard code doesn't care how many real users there are —
  but there's no signup/login flow yet, just one auto-created demo user plus
  `DemoDataSeeder`'s fake teammates. Add Spring Security + registration when
  you're ready to open this up to other people, and delete the seeder.
- **Downloadable share images.** `/share` is a styled page, not a generated
  PNG. `html2canvas` (client-side) is the fastest path to an actual
  downloadable image; a server-side Java image library is the alternative if
  you want it generated without JS.
- **Contest reminders.** Not built yet — clist.by's API is the easiest path
  to aggregate Codeforces/LeetCode/AtCoder contest schedules in one feed
  (polling, same reasoning as above — they don't offer webhooks either).
- **1v1 coding battles ("Arena mode").** Discussed but not started — would
  need a sandboxed code execution judge (Judge0/Piston), WebSockets for live
  matchmaking, and an ELO-style rating. The Topic tagging already in place
  is exactly what matchmaking-by-topic would need.
- **Native mobile app / push.** The REST controller (`ApiController`) is
  there so a React Native or native Android/iOS client can consume the same
  backend without a rewrite.

## Config

All of the above lives in `src/main/resources/application.yml` — daily goal
default, demo username, DB location, H2 console toggle, mail SMTP settings,
VAPID keys.
