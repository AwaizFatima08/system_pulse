# Privacy Policy — System Pulse

**Developer:** HomiLabs
**Contact:** homilabs.smc@gmail.com
**Effective date:** 8 October 2026

System Pulse is an Android app that measures the speed and quality of your internet connection and helps you tell whether a slow connection is caused by your Wi‑Fi or by your internet provider. This policy explains what the app collects, why, and what happens to it.

## What the app collects

| Data | Why | Where it goes |
|---|---|---|
| **Speed test results** (download/upload speed, ping, jitter, loaded latency, quality scores) | To show you your results and keep a history on your phone | Stored on your phone. May be sent, in anonymised form, to our cloud database for the crowd‑sourced coverage map (see below). |
| **Approximate location** (optional) | To tag each test with the area it was run in, so the coverage map can show speeds by area | Before leaving your phone, coordinates are **rounded to roughly a 500 m grid**. Your exact position is never stored or sent. If you deny the location permission, tests are simply saved without a location. |
| **Public IP address and internet provider name** (looked up through ip‑api.com) | To show which provider the test was run on | Shown in the app and kept in your local history. The IP address is **removed** before anything is sent to our cloud database. |
| **Wi‑Fi details** (network name, router address, signal strength, link speed) | To work out whether your Wi‑Fi is the bottleneck | Kept on your phone only. The network name and router address are **removed** before anything is sent to our cloud database. |
| **Advertising ID and ad‑related device data** | To show ads (Google AdMob), which keep the app free | Handled by Google. See Google's policy below. |

The app does **not** collect your name, email address, contacts, photos, or any account information. There is no sign‑up.

## Crowd‑sourced coverage map

To build a map of connection quality by area, the app may upload anonymised test results (speed, latency, provider name, and the rounded ~500 m location) to a cloud database run by HomiLabs on Google Firebase. Uploaded results contain no IP address, Wi‑Fi network name, router address, or any identifier linked to you or your device.

## Third‑party services

The app connects to these services while running a test:

- **Cloudflare** (speed.cloudflare.com, 1.1.1.1) — downloads and uploads test data to measure speed and latency. Cloudflare sees your IP address, as any website would. [Cloudflare privacy policy](https://www.cloudflare.com/privacypolicy/)
- **ip‑api.com** — returns the name of your internet provider from your IP address. [ip‑api privacy policy](https://ip-api.com/docs/legal)
- **Google AdMob** — shows ads. Google may use your advertising ID to personalise ads, which you can limit or reset in your phone's settings under *Google → Ads*. [How Google uses data from apps that use its services](https://policies.google.com/technologies/partner-sites)
- **Google Firebase** — hosts the anonymised coverage database. [Firebase privacy](https://firebase.google.com/support/privacy)
- **Google Maps** (if enabled in a future version) — displays the coverage map.

## Storage and deletion

Your test history is stored only on your phone. Uninstalling the app deletes it. Anonymised results already uploaded to the coverage map cannot be traced back to you and are therefore not individually deletable.

## Children

System Pulse is not directed at children under 13 and does not knowingly collect data from them.

## Changes

If this policy changes, the new version will be published at the same address and the effective date updated.

## Questions

Email **homilabs.smc@gmail.com**.
