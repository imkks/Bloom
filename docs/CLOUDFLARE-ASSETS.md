# Bloom Media Assets & Cloudflare R2 Offload Guide

All high- and medium-value media assets are currently bundled **locally** in
`app/src/main/assets/media/` so everything works out-of-the-box in local debug
and offline builds, with **zero `INTERNET` permission** required today.

They are intentionally split into two tiers under `BloomMedia`
([BloomMedia.kt](../app/src/main/java/com/maasaathi/app/ui/components/BloomMedia.kt))
so moving the heavy ~22 MB folder to **Cloudflare R2** later takes minutes
and requires zero UI refactors.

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

## 2. How to Push `media/cdn/` to Cloudflare R2

### Step A — Create an R2 bucket & connect a custom domain
1. In the Cloudflare Dashboard → **R2 Object Storage** → **Create bucket** (e.g., `bloom-media`).
2. Under bucket **Settings → Public Access → Custom Domains**, attach e.g. `media.yourdomain.com`.
3. Add a Cloudflare Cache Rule for `media.yourdomain.com/v1/*`:
   - `Cache-Control: public, max-age=31536000, immutable`

### Step B — Upload `app/src/main/assets/media/cdn/` to `/v1/`
**Option 1 — Using `rclone` (fastest for 548 files):**
```bash
# Configure once: rclone config (type: s3, provider: Cloudflare)
rclone copy app/src/main/assets/media/cdn/ r2:bloom-media/v1/ \
  --header-upload "Cache-Control: public, max-age=31536000, immutable" \
  --transfers 16 --progress
```

**Option 2 — Using AWS CLI (S3-compatible endpoint):**
```bash
aws s3 sync app/src/main/assets/media/cdn/ s3://bloom-media/v1/ \
  --endpoint-url "https://<CLOUDFLARE_ACCOUNT_ID>.r2.cloudflarestorage.com" \
  --cache-control "public, max-age=31536000, immutable" \
  --content-type "image/webp"
```

*(Optional bandwidth tip: `media/cdn/days/*.webp` are currently 1200×800.
Downscaling them to 720px wide WebP Q75 before uploading cuts R2 storage &
mobile download bandwidth by ~50% with no visible loss on phone screens.)*

### Step C — Remove local CDN files & flip Bloom to Cloudflare R2
1. Delete the local mirror (~22 MB removed from APK immediately):
   ```bash
   rm -rf app/src/main/assets/media/cdn
   ```
2. In `app/src/main/AndroidManifest.xml`, add:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   ```
   *(Update privacy/store copy to note that internet is used strictly for
   read-only illustration downloads with zero user data or analytics sent.)*
3. In `app/src/main/java/com/maasaathi/app/ui/components/BloomMedia.kt`:
   - Set `const val CDN_BASE_URL: String = "https://media.yourdomain.com/v1"`
   - In `BloomMedia.loadBitmap()`, when `tier == MediaTier.Cdn && CDN_BASE_URL.isNotBlank()`:
     check `File(context.cacheDir, "cdn/$clean")` first; if absent, download from
     `remoteUrl(clean)` via `HttpURLConnection` (or Coil) into `cacheDir`, then
     decode with `decodeSampledFromFile(...)`!
   - Because `BloomMediaImage` already passes `MediaTier.Core` vs `MediaTier.Cdn`
     and provides graceful fallbacks everywhere, **zero screen code needs to change**.
4. Update `RichResourcesTest.kt` to skip the local `media/cdn` file-existence
   check once `assets/media/cdn/` has been deleted.
