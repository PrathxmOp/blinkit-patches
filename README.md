<h1 align="center">Blinkit Patches (Reseam)</h1>

<p align="center">
  Reseam patch bundle for <strong>Blinkit</strong> (<code>com.grofers.customerapp.lit</code>) with an in-app <strong>Prathxm Menu</strong> settings screen.
</p>

## Features

- **Feed & Ads**
  - Hide sponsored banners, monetized product cards, and search ads
  - Hide cart upsells & donation prompts (Feeding India, Ambulance donation)
- **Privacy & Telemetry**
  - **Ghost Mode (Incognito)**: hides order history & search history, blocks saving new searches, and pauses Jumbo analytics
  - **Battery Spoofing**: Off (real), Random (`80%–100%`), or Fixed (`5%–100%`)
  - Redact hardware & device tier telemetry (`cpu_level`, `memory_level`, `storage_level`, IMEI, serial)
  - Hide VPN status & disable background P2P asset seeding
- **Experience & Cart**
  - Disable auto-play product videos
  - Keep selected address on launch (skip GPS & location permission popups)
  - Disable notification permission & app rating prompts
  - Clear pre-selected default tip amount
  - Hide `Bought earlier` & low-stock FOMO (`1 left`) badges
  - Show calculated price per `100g` / `100ml` & real `% OFF` discount detector
  - Unlock order history search & disable Print Studio compression
  - Skip server-pushed promo splash screens
- **Security & Developer**
  - Bypass root detection in PaymentKit
  - Disable mandatory & optional update prompts
  - Unlock Blinkit Developer options & bypass login gate for Location Mocker

## Patches

<!-- patches:start -->

### `com.grofers.customerapp.lit` 18.43.0

| Patch | What it does |
|---|---|
| Bypass root detection | Disables su binary checks in Zomato PaymentKit. |
| Clear default tip amount | Prevents pre-selected default tips in the checkout tip widget. |
| Disable P2P seeder | Stops Blinkit's background P2P asset seeding service from running. |
| Disable update prompts | Blocks mandatory and optional in-app update bottom sheets. |
| Experience & video tweaks | Disables auto-playing product videos, rating prompts, and launch address resets. |
| Hide ads & sponsored banners | Filters monetized banners and ad-tagged snippets from Blinkit. |
| Spoof battery, hardware & VPN telemetry | Randomizes/fixes battery level, hides VPN state, and redacts hardware telemetry. |
| Unlock Developer options | Exposes Blinkit's built-in Developer options (Location Mocker, Env switcher) in Profile. |

<!-- patches:end -->

## Public Key

```text
1fc58d32a677183d97045fd008245f58c7555c6d96c1a9eef91870c652f4e740
```

## Build & Patch Locally

```shell
./gradlew bundle
reseam patch 18.43.0-default.apk \
  --bundle build/reseam/blinkit-patches.reseam \
  --trust 1fc58d32a677183d97045fd008245f58c7555c6d96c1a9eef91870c652f4e740 \
  --output blinkit-patched.apk
```

## Release

Push a `v*` tag (with `BUNDLE_SIGNING_KEY_B64` configured in GitHub repository secrets) to build, sign, and publish `patches.json` + `.reseam` via `.github/workflows/release.yml`.

## License

AGPL-3.0-or-later.
