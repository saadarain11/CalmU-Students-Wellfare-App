# CalmU

CalmU is an Android app that helps students look after their mental wellness. It brings mood tracking, breathing exercises, journaling, meditation and an AI chat companion into one place.

We built it as a group project for our Mobile Application Development module at Taylor's University (April to July 2026).

> CalmU is a student prototype. It is not a replacement for professional help.

## Features

- **Accounts:** sign up and log in, saved on the device
- **Today dashboard:** see your latest mood, sleep and daily activities
- **Breathing:** 4-7-8, box and deep belly breathing, with an animated circle and sessions of 1 to 10 minutes
- **Journal:** write entries with a mood, follow guided prompts, and see your history and average mood
- **Meditation:** six one-minute tracks for sleep, anxiety and relaxing, three of them with sound, plus favourites
- **Aura chat:** an AI companion, with simple built-in replies when there is no internet
- **Patterns:** seven topic screens, such as sleep, mood, journal and consistency
- **Profile:** profile, settings, achievements and challenges screens

## Built with

- Java 11 and XML layouts
- Android Studio and Gradle
- SQLite for accounts and journal entries
- SharedPreferences for mood, sleep and settings
- Android MediaPlayer for meditation sounds
- Pollinations text API for the AI chat

## How to run it

1. Clone the repo:
   ```
   git clone https://github.com/saadarain11/CalmU-Students-Wellfare-App.git
   ```
2. Open the folder in a recent version of Android Studio and let Gradle sync.
3. Choose an emulator or phone with Android 7.0 (API 24) or newer.
4. Press **Run**, then sign up with any email to start.

No API key is needed.

## Team

| Member | What they built |
|---|---|
| Saad Muhammad (team lead) | Wellness hub, breathing, journal with its SQLite storage, and meditation |
| Saimon | Aura AI chat and Patterns |
| Juri | Login, sign up, forgot password, profile, settings, achievements and challenges |
| Bader | Today dashboard, mood tracker and sleep logging |

## Known limits

- Forgot password is only a prototype screen. It does not send an email or reset anything yet.
- Achievements and challenges are empty screens for now.
- Patterns screens show sample content, not the user's own data.
- Passwords are hashed with SHA-256 but without a salt. A real release should use Argon2id or bcrypt.
- Chat messages and the user's name are sent to an outside AI service, so please don't type private information there.
- Data stays on one device. There is no cloud backup.
