# How Do I Look? ✨

**Your pocket stylist.** Snap a selfie or outfit and get an instant, kind style rating out of 10 — with a six-area breakdown, a vibe title, colour pairings and real tips to glow up.

© 2026 BQ Sqwad Technologies. All rights reserved.

| | |
|---|---|
| Package | `com.bqsqwad.howdoilook` |
| Stack | Kotlin · Jetpack Compose · Material 3 · ML Kit (on-device) · DataStore · AdMob + UMP · Google Play Billing 7 · Amazon Appstore SDK |
| Min / target SDK | 26 / 36 |
| Stores | `google` flavor (Play, `.aab`) and `amazon` flavor (Appstore, `.apk`) |

## Features
- **14 rating modes** — Selfie, Outfit, Hair, Makeup, Grooming, Casual, Formal, Interview, Party, Gym, plus Pro modes Date Night, Wedding Guest, Traditional/Owambe, Streetwear (unlock with Premium or a free rewarded-ad trial).
- **On-device analysis** — ML Kit face detection & image labelling plus pixel analysis (light, clarity, colour, framing). Photos never leave the phone.
- **Always encouraging** — scores 7.0–9.8, a vibe title, strengths, "glow-up" tips. Never harsh.
- **Deep Style Report** (paid) — 7-day glow-up plan, colour pairings, accessory and pose advice.
- **Lookbook** with filters, favourites, progress chart, streaks, 10 badges.
- **Compare looks** head-to-head, area by area.
- **Style Studio** — style-personality quiz, colour/undertone finder, dress-code guides (Interview, Owambe, Wedding, Date Night…).
- **Share cards** (with or without your photo), daily tip, challenge and affirmation, daily reminder.
- No login, no account. Delete all data in one tap.

## Money
See [docs/MONETIZATION.md](docs/MONETIZATION.md) — AdMob banner/interstitial/rewarded with consent, and four in-app products.

## Build
```bash
./gradlew assembleGoogleDebug          # debug APK
./gradlew testGoogleDebugUnitTest      # tests
./gradlew recordRoborazziGoogleDebug   # re-render app/screenshots
```
Releases: GitHub → **Actions** → *Release – Google Play* or *Release – Amazon Appstore* → **Run workflow** → enter version name & version code. See [docs/RELEASE.md](docs/RELEASE.md).

## Screenshots
| | | | |
|---|---|---|---|
| ![](app/screenshots/01_onboarding.png) | ![](app/screenshots/02_home.png) | ![](app/screenshots/04_result.png) | ![](app/screenshots/06_studio.png) |
| ![](app/screenshots/07_lookbook.png) | ![](app/screenshots/08_profile.png) | ![](app/screenshots/09_premium.png) | ![](app/screenshots/10_compare_looks.png) |

Privacy policy: https://bqsqwadtechnologies.github.io/privacy-policy-/how-do-i-look.html · Support: bqsqwadtechnologies@bqsqwadai.com
