# Releasing

Two workflows, run by hand from **GitHub → Actions**:

- **Release – Google Play** → signed `.aab` for Play Console
- **Release – Amazon Appstore** → signed `.apk` for Amazon

Tap the workflow → **Run workflow** → enter **Version name** (e.g. `1.0.1`) and **Version code** (whole number, higher than the last one uploaded to *that* store). The file appears under the run's *Artifacts* and as a GitHub Release.

## Required secrets
| Secret | Purpose |
|---|---|
| `HDIL_KEYSTORE_BASE64` | Release keystore, Base64 |
| `HDIL_KEYSTORE_PASSWORD` / `HDIL_KEY_PASSWORD` | Keystore and key passwords |
| `HDIL_KEY_ALIAS` | Key alias |
| `HDIL_ADMOB_*` (4) | Real AdMob IDs (optional — test ads otherwise) |
| `HDIL_AMAZON_KEY_PEM` | Amazon IAP key (Amazon workflow only) |

The keystore is **never** committed to this public repository. Keep your private backup safe — Play App Signing lets Google keep the app-signing key, and the upload key can be reset through Play support if lost.
