# Monetization

## Ads (Google AdMob)
| Format | Where | Rules |
|---|---|---|
| Banner (adaptive) | Inside Home and Lookbook (never on camera or results) | Hidden for ad-free users |
| Native Advanced | One card on Home, styled like the app, marked "Ad" | Hidden for ad-free users |
| Rewarded | Before a rating, free users choose: watch a video **or** buy the 5-pack / Premium. Also unlocks one Pro-mode try | Always the user's choice |
| Interstitial | Only a fallback when the user chose "watch a video" but no rewarded video is available | — |

Deep Style Reports are **paid only**: a report credit, a single `deep_report` purchase, or Premium. No free video unlock.

**Ad-free users** = Premium, Remove Ads, or anyone with an active pack (report credits or shares left). They skip the video before rating. When a pack runs out, ads come back.

Consent is collected with Google UMP before ads load; users can change it in **Me → Ad privacy choices**.

The code ships with Google's **test** ad IDs. For real income, create an AdMob app + 4 ad units and add these GitHub repository secrets (Settings → Secrets and variables → Actions):

`HDIL_ADMOB_APP_ID`, `HDIL_ADMOB_BANNER_ID`, `HDIL_ADMOB_INTERSTITIAL_ID`, `HDIL_ADMOB_REWARDED_ID`, `HDIL_ADMOB_NATIVE_ID`

Also add `app-ads.txt` to your developer website as AdMob instructs.

## In-app products
Create these with **exactly** these IDs in Google Play Console (*Monetize → In-app products*) and Amazon Developer Console (*In-App Items*):

| Product ID | Type (Play / Amazon) | Suggested price | What it does |
|---|---|---|---|
| `premium_lifetime` | One-time, non-consumable / Entitlement | $9.99 | No ads, all Pro modes, unlimited Deep Reports, unlimited sharing |
| `remove_ads` | One-time, non-consumable / Entitlement | $2.99 | Removes ads only (no sharing, no Pro modes) |
| `deep_report` | Consumable / Consumable | $0.99 | One Deep Style Report + 1 share |
| `report_pack_5` | Consumable / Consumable | $2.99 | Five Deep Report credits + 5 shares |

The app only ever shows the real price you set in each store. While it loads it shows a small loader, never a made-up price. Purchases are acknowledged/consumed in-app and restorable from **Me → Restore purchases**.

Amazon: download the Appstore authentication key (`AppstoreAuthenticationKey.pem`) from the Amazon console and save its contents as the `HDIL_AMAZON_KEY_PEM` secret.
