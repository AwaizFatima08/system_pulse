# Play Store listing — System Pulse

Everything below can be pasted into Play Console. Character limits are Google's.

## App details

| Field | Value |
|---|---|
| App name (≤30) | `System Pulse: Net Speed Test` |
| Default language | English (United States) |
| App or game | App |
| Free or paid | Free |
| Category | Tools |
| Email | homilabs.smc@gmail.com |
| Privacy policy URL | *(host `docs/privacy-policy.md` and paste the URL)* |

## Short description (≤80 chars)

```
Speed test that tells you if slow internet is your Wi-Fi or your ISP's fault.
```

## Full description (≤4000 chars)

```
System Pulse is a fast, honest internet speed test that goes one step further than the usual download/upload numbers: it tells you WHERE the slowdown is.

WI-FI OR ISP?
Every test measures two hops separately — the ping to your own router and the ping to the internet. If your router answers slowly or your Wi-Fi signal is weak, System Pulse says so. If your Wi-Fi is fine but the internet is slow, that's your provider. No more guessing.

WHAT YOU GET IN ~25 SECONDS
• Download and upload speed (multi-stream, measured against Cloudflare's global network)
• Idle ping and jitter
• Loaded latency — your ping while the line is busy — and a Bufferbloat grade from A+ to F
• A live throughput graph of the whole test

QUALITY-OF-EXPERIENCE SCORES
Raw Mbps doesn't tell you whether a video call will stutter. System Pulse turns your results into three practical scores:
• 4K streaming
• Online gaming
• Video calls and VoIP

COVERAGE MAP
Each test is saved with your Wi-Fi band, provider and a rounded (~500 m) location, so you can see how your connection behaves at home, at work or on the move. Location is optional.

PRIVACY FIRST
• No account, no sign-up
• Your exact location is never stored — coordinates are rounded to a 500 m grid before anything is saved
• IP address and Wi-Fi network name never leave your phone
• History stays on your device

System Pulse is free and supported by ads.

Works on Wi-Fi and mobile data. Requires Android 8.0 or newer.
```

## Graphics

| Asset | File | Spec |
|---|---|---|
| App icon | `graphics/play_store_icon_512.png` | 512×512 PNG ✓ |
| Feature graphic | `graphics/feature_graphic_1024x500.png` | 1024×500 ✓ |
| Phone screenshots (2–8) | `graphics/screenshots/01…05.png` | 1080×2160, 16:9–2:1 ✓ |

## Content rating questionnaire (IARC)

Category: **Utility, Productivity, Communication, or Other**. Answer **No** to every content question (violence, sexuality, language, controlled substances, gambling, user interaction, sharing location with other users, purchases). Expected rating: **Everyone / PEGI 3**.

Note: "Does the app share the user's current location with other users?" → **No**. The coverage map shows only anonymised, rounded locations, never a user's current position.

## Target audience and content

- Target age group: **18 and over** (keeps the app out of the Families policy; ads are shown)
- Appeal to children: **No**

## Ads

- Contains ads: **Yes**

## Data safety form

**Does your app collect or share any of the required user data types?** Yes

| Data type | Collected | Shared | Purpose | Optional | Encrypted in transit |
|---|---|---|---|---|---|
| Location → **Approximate location** | Yes | No | App functionality, Analytics | Yes (permission can be denied) | Yes |
| Personal info → **Other info** (ISP name) | Yes | No | App functionality | No | Yes |
| App activity → **Other user-generated content** (speed test results) | Yes | No | App functionality, Analytics | No | Yes |
| Device or other IDs → **Device or other IDs** (advertising ID, via AdMob) | Yes | Yes (Google AdMob) | Advertising or marketing | No | Yes |

- Precise location: **not collected** (coordinates are rounded to ~500 m before storage)
- Data is **not** processed ephemerally only (results are saved to history)
- Users can request deletion: **No** in-app mechanism; uninstalling deletes local data. Choose "No" and explain that uploaded data is anonymised.
- Data is encrypted in transit: **Yes** (HTTPS; the single exception, the ip-api.com lookup, is HTTP — see *Known gaps* below)
- Independent security review: No

### Known gaps to fix before answering "encrypted in transit: Yes" honestly

`IspResolver` ~~ip-api.com over plain HTTP~~ — fixed: ISP lookup now uses `https://ipwho.is` (HTTPS, free for commercial use), with Cloudflare trace as fallback. All traffic is now HTTPS/TLS.

## Government apps / Financial features / Health

All **No**.

## Release notes (first release)

```
First release.
• Download, upload, ping, jitter and loaded-latency test
• Wi-Fi vs ISP bottleneck diagnosis
• Bufferbloat grade and streaming / gaming / video-call scores
• Private, rounded-location coverage history
```
