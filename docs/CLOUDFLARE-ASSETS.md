# Bloom Media Assets & Cloudflare R2 Architecture

Bloom splits media into two tiers managed by
[BloomMedia.kt](../app/src/main/java/com/maasaathi/app/ui/components/BloomMedia.kt):

- **Core tier (`MediaTier.Core`)** — ~2.1 MB bundled directly in
  `app/src/main/assets/media/core/` so Baby Studio, Week Guide, Ultrasound 2D/3D,
  and Baby Names flags render immediately offline on first launch.
- **CDN tier (`MediaTier.Cdn`)** — 548 WebP files (20.73 MB) hosted on
  **Cloudflare R2** (`https://bloom-media.evertraillabs.in/v1`), fetched on-demand
  via read-only GET requests and cached on-device under `context.cacheDir/bloom_cdn/`
  so viewed images work offline with zero user data leaving the device.

---

## 1. Current Asset Layout & Sizes

### Tier 1 — Always Local in APK (`app/src/main/assets/media/core/`, ~2.1 MB)
Keep these inside the APK so core clinical/developmental visuals render
instantly on first launch even in airplane mode:

| Folder | Files | Size | Used in |
|---|---:|---:|---|
| `media/core/weeks/` | 41 WebPs | 0.82 MB | `BabyStudioScreen`, `WeekGuideScreen` |
| `media/core/ultrasound_2d/` | 40 WebPs | 0.53 MB | `UltrasoundScreen` (2D/3D reference gallery) |
| `media/core/ultrasound_3d/` | 33 WebPs | 0.28 MB | `UltrasoundScreen` (2D/3D reference gallery) |
| `media/core/development/` | 9 WebPs | 0.12 MB | `WeekGuideScreen` (monthly womb stage card) |
| `media/core/flags/` | 27 WebPs | 0.03 MB | `BabyNamesScreen` (origin chip flags) |

### Tier 2 — Structured 1:1 for Cloudflare R2 (`app/src/main/assets/media/cdn/`, ~22 MB)
These paths mirror the exact object keys to upload to your Cloudflare R2 bucket.
Every screen already has a graceful fallback (e.g., Canvas fruit drawing, clean
typography cards) if a CDN asset is unavailable offline:

| Folder | Files | Size | Used in |
|---|---:|---:|---|
| `media/cdn/days/` | 295 WebPs | 8.23 MB | `DayByDayScreen` (daily hero photos, days 1–294) |
| `media/cdn/meal_plan/` | 130 WebPs | 7.62 MB | `MealPlannerScreen` (`25-day photo plan` tab) |
| `media/cdn/guide/` | 48 WebPs | 2.26 MB | `PracticalGuidesScreen` (51 everyday guides) |
| `media/cdn/belly/` | 38 WebPs | 1.38 MB | `BabyStudioScreen` (`Belly` mode) |
| `media/cdn/baby_size/` | 37 WebPs | 1.23 MB | `FruitVisual` (falls back to Canvas fruit drawing) |

### Offline JSON Catalogs (`app/src/main/assets/data/`, ~1.3 MB — Keep in APK)
Keep all structured text catalogs bundled so search, TTS, articles, recipes,
and baby names always work offline:

| File | Size | Contents |
|---|---:|---|
| `data/baby_names.json` | 620 KB | 12,498 curated + regional baby names |
| `data/daily_articles.json` | 490 KB | 294 unique daily articles + daily to-dos |
| `data/meal_plan_25d.json` | 91 KB | 125 recipes across 25 days (5 slots/day) |
| `data/practical_guides.json` | 82 KB | 7 categories, 51 practical pregnancy guides |
| `data/week_media_extras.json` | 47 KB | Weeks 1–42 media paths + twins + analyses |

### Intentionally Skipped from `some resources/` (Low Value)
- `images/app_icon/`, `images/app_ui/`, `images/misc/` (old app branding, splash, `rate_us_2.webp`)
- `graphics/vectors/` & `animations/` (legacy View-system XML shapes/selectors/FAB anims; Bloom uses Compose Material 3 + `MaaIcons` + `Motion.kt`)
- `content/api.json`, `content/original/*.xml`, `content/strings_en.json`

*(Once you've verified your local build, you can also delete the staging folder `./some resources/` from the repo root.)*

---

## 2. Live Cloudflare R2 Bucket (Uploaded & Verified)

All **548 CDN WebP files (20.73 MB)** have already been uploaded to Cloudflare R2
with `Content-Type: image/webp` and `Cache-Control: public, max-age=31536000, immutable`:

- **Bucket:** `bloom-media` (APAC, Standard storage class)
- **Custom Domain (recommended):** `https://bloom-media.evertraillabs.in/v1` (SSL active)
- **Managed `r2.dev` URL:** `https://pub-a955d15569a049f99b39f1fb00b092f4.r2.dev/v1`
- **Verified counts in R2:** `v1/days` (295), `v1/meal_plan` (130), `v1/guide` (48), `v1/belly` (38), `v1/baby_size` (37)

Example live object URL:
`https://bloom-media.evertraillabs.in/v1/days/day1.webp`

### Future re-uploads (optional)
If you add or replace images later, sync `app/src/main/assets/media/cdn/` to `bloom-media/v1/`:
```bash
rclone copy app/src/main/assets/media/cdn/ r2:bloom-media/v1/ \
  --header-upload "Cache-Control: public, max-age=31536000, immutable" \
  --transfers 16 --progress
```

### Cutover Status — Complete
- Local `app/src/main/assets/media/cdn/` mirror removed (~22 MB off APK).
- `BloomMedia.CDN_BASE_URL` set to `https://bloom-media.evertraillabs.in/v1` with
  atomic on-device disk caching (`cacheDir/bloom_cdn/`) and offline fallbacks.
- `android.permission.INTERNET` enabled in `AndroidManifest.xml` strictly for
  read-only static image downloads.
