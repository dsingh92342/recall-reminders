# Recall — Executive Reminders for Android

A refined, **iOS-inspired Android reminder app** designed specifically for busy businesspeople, founders, and freelancers who don't have time to remember everything.

Built with **Kotlin**, **Jetpack Compose**, **Room SQLite**, and **AlarmManager** — 100% offline-first and private.

## Download APK

**[⬇️ Download Recall-v1.0.apk (1.3 MB)](https://github.com/dsingh92342/recall-reminders/raw/main/releases/Recall-v1.0.apk)** — Android 8.0 (API 26)+

1. Download `Recall-v1.0.apk` on your Android phone (`Android 8.0 / API 26+`).
2. Allow **Install unknown apps** if prompted.
3. Open **Recall → Settings → Enable Notifications** to turn on due-time alerts, inline actions, and the daily Morning Brief.

> *Note: The release APK is signed with a local debug keystore for easy sideloading, so Play Protect may show an unrecognized developer prompt.*

## Highlights

### iOS-Inspired Design
- **Light & true OLED Dark mode** following iOS grouped canvas & system color tokens (`#F2F2F7` / `#000000`).
- **Custom iOS-style controls**: `UISwitch` toggles, animated segmented controls, circular colored icon badges, inset grouped cards with `0.5dp` hairlines, and spring-animated checkboxes.
- **Floating frosted bottom tab bar** with **Lists**, **Today** (live badge), centered **`+` Quick Capture**, **Agenda**, and **Search**.
- **Swipe-to-reveal actions** for instant **Snooze**, **Flag**, and **Delete**.

### Built for Businesspeople & Freelancers
- **Natural-Language Quick Capture**: Type `"Send invoice tomorrow 5pm #Clients !high every month for 30m"` and watch date, time, priority, list, tags, recurrence, and duration parse live into preview pills.
- **Executive Morning Brief**: Home banner and optional daily notification summarizing overdue items, today's priorities, and estimated focus time.
- **2×3 Smart Lists**: **Today**, **Scheduled**, **All**, **Flagged**, **Urgent**, and **Completed**, plus pinned lists, custom lists (with color & icon pickers), and live `#tags`.
- **Client & Contact Actions**: Attach a client name, phone number, email, meeting URL, and location — tap **Call**, **Email**, or **Open** directly from the reminder row.
- **Checklist Subtasks**: Track multi-step tasks with inline progress counts (`2/4`).
- **Recurrence & Early Alerts**: `Hourly` through `Yearly` recurrence (auto-spawns the next occurrence on completion) and configurable early pre-alerts (`10m`, `30m`, `1h`, `1 day`).
- **Deep Focus Timer**: Built-in minimal circular countdown (`15m / 25m / 45m / 60m`) attached to any reminder.
- **Executive Templates**: One-tap workflows for invoice follow-ups, proposal check-ins, weekly CEO/freelancer reviews, meeting agendas, tax/GST checkpoints, and contract renewals.
- **7-Day Rolling Agenda**: Calendar strip with dot indicators and daily focus-time totals.
- **Inline Notification Actions**: Mark **Complete**, snooze **+1 Hour**, or defer to **Tomorrow** straight from the notification shade, with reboot persistence via `BootReceiver`.
- **Offline JSON Backup**: Export and share all lists, reminders, and subtasks at any time from Settings.

## Tech Stack
- **Language**: Kotlin 2.0.21
- **UI**: Jetpack Compose (BOM `2024.10.01`), Material 3, Material Icons Extended
- **Persistence**: Room `2.6.1` with KSP + SharedPreferences settings store
- **Scheduling**: `AlarmManager` + `NotificationCompat` + `BroadcastReceiver` (`BOOT_COMPLETED`)
- **Build**: AGP `8.6.1`, Gradle `8.8`, `minSdk 26`, `compileSdk 35`, R8 code & resource shrinking

## Build from Source

```bash
git clone https://github.com/dsingh92342/recall-reminders.git
cd recall-reminders
./gradlew assembleRelease
```

The shrunk release APK is output to `app/build/outputs/apk/release/app-release.apk`.
