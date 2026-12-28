# Continuation notes (for the next developer / AI)

Rebuilt from scratch in Dec 2026 as a single-module Compose app (previous modular implementation replaced; it remains in git history).

## Layout
`app/src/main/java/com/bqsqwad/howdoilook/`
- `analysis/LookAnalyzer.kt` — on-device scoring (ML Kit + pixels) → `Look`
- `data/` — `Models.kt` (Mode, Look, Prefs), `Content.kt` (tips, quizzes, guides, badges), `DeepReport.kt`, `Repository.kt` (DataStore JSON + private photo files)
- `billing/Products.kt` + flavor `BillingManager.kt` (google / amazon)
- `ads/Ads.kt` — UMP consent, banner, interstitial pacing, rewarded
- `ui/` — `AppNav.kt`, `theme/`, `components/`, `screens/*`
- Tests: `app/src/test/.../ScreenshotTest.kt` (Roborazzi)

## Done & verified locally
Compiles both flavors; 11 screenshot tests render; signed release builds produced.

## Not yet verified
- Real purchases (needs Play Console / Amazon products created + licence testers)
- Real ads (needs AdMob IDs in secrets)
- On a physical device: camera capture & ML Kit model download
- GitHub Actions runs (account billing restriction on GitHub must be cleared first)

## Ideas next
Real-photo store screenshots, more languages, widget for daily tip.
