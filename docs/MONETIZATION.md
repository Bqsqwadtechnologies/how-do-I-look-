# Monetization

## Ads (Google AdMob)
| Format | Where | Rules |
|---|---|---|
| Banner (adaptive) | Inside Home and Lookbook (never on camera or results) | Hidden for Premium / Remove Ads |
| Interstitial | After a rating result | At most every 2nd rating, never more than once per 2 minutes, never on the first rating |
| Rewarded | "Watch a short ad" | Unlocks one Pro-mode try or one Deep Report |

Consent is collected with Google UMP before ads load; users can change it in **Me → Ad privacy choices**.

The code ships with Google's **test** ad IDs. For real income, create an AdMob app + 3 ad units and add these GitHub repository secrets (Settings → Secrets and variables → Actions):

`HDIL_ADMOB_APP_ID`, `HDIL_ADMOB_BANNER_ID`, `HDIL_ADMOB_INTERSTITIAL_ID`, `HDIL_ADMOB_REWARDED_ID`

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
