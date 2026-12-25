# Bloom V2 — International Redesign + Android: Delivery Report

**Date:** 25 December 2026 · **Working brand:** Bloom — Pregnancy Companion
(trademark/domain check still required)
**Tagline:** Your pregnancy, beautifully in your pocket.
**Creative sentence:** A private pregnancy studio in her pocket: editorial
calm, a daily ritual, and expert care without noise.

Bilauta rejected the V1 Hindi-first, teal/cream, ASHA/PHC/MCP direction as
looking like a government app. V2 keeps offline / no-paywall / no-account /
no-ads and accessibility, but is English-first, international, and designed
as a beautiful women-centred consumer product. Accessibility is built in
invisibly: contrast, 48/56dp targets, audio, plain language, icon+label,
large text, reduced-motion respect.

## 1. Google Stitch V2

- **Project:** “Bloom — Pregnancy Companion (International)” (PRIVATE)
- **Project ID:** `595673440788072388`
- **Link:** https://stitch.withgoogle.com/projects/595673440788072388
- **V1 preserved:** project `15545466511713746365` was not overwritten/deleted.
- **Design system:** Bloom, asset `assets/e8501b3c308f4bbf80ae849816a0ba77`
  - Playfair Display display + Plus Jakarta Sans body/labels,
    `ROUND_TWELVE`, ivory `#FBF6EF`, plum ink `#35202E`, rosewood `#8E3B52`,
    sage `#5F7161`, muted gold `#8A6A2F`, urgent red `#A3262E` only for help.
  - Signature **Bloom ring**: 40 petal ticks around the current week,
    opening across trimesters, petal markers for milestones.

### Anchor screens (downloaded + visually audited)

| # | Screen | Screen ID | Screenshot |
|---|--------|-----------|------------|
| 01 | Welcome + language | `eda47ab041f24191878560e6bd6b6522` | `bloom-v2/screenshots/01-welcome.png` |
| 02 | Due-date setup | `3440871790c842e88e5504cf0eb8f1e3` | `bloom-v2/screenshots/02-due-date.png` |
| 03 | Today — Week 24 ⭐ | `6333fbd7a07f487fa4cf5545879a4cd6` | `bloom-v2/screenshots/03-today.png` |
| 04 | Week 24 guide | `21861484fb16438b86a9c0eaa065e630` | `bloom-v2/screenshots/04-week-guide.png` |
| 05 | Care + appointments | `717cb06148ca4c559e1fe8ae8ff2ed52` | `bloom-v2/screenshots/05-care.png` |
| 06 | Prepare / birth plan | `e454835763b84a2a88e108f3184cd97d` | `bloom-v2/screenshots/06-prepare.png` |
| 07 | Get help now | `b45f6536c6c949fd849284b954760f27` | `bloom-v2/screenshots/07-help.png` |

### Today variants and recommendation

| Variant | Screen ID | Screenshot |
|---------|-----------|------------|
| A: Editorial Portrait | `7b4fa070fc8c4255b328d12474f49ec0` | `03-today-variant-a.png` |
| B: Bloom-Ring Ritual | `4301974406ca46abbf670780bdc233f1` | `03-today-variant-b.png` |
| C: Baby-Development Story | `90a3e0c1005d4ab3bfff46d122f6d622` | `03-today-variant-c.png` |

**Recommendation: ship the anchor 03 Today** — asymmetric Bloom ring +
editorial portrait passes beauty and the 3-second test (week, due date,
ritual, appointment, help). Variant B is the ritual-focused alternative.
Variant A is beautiful but drops week/due-date, so it fails orientation.

### Audit fixes made

- 01 Welcome: headline originally overlapped the woman; first edit put a
  panel over her face (rejected); second edit recomposed text left / woman
  right with high contrast. Verified by re-downloaded screenshot.
- 07 Help: generation invented a doctor name, phone numbers, hospital and
  blood group; edited to generic saved-contact wording and verified
  visually. Stitch HTML still contains a hidden `tel:` link from
  generation — it is not shipped; Android never hard-codes numbers.
- No screen shows account/paywall/ads, Hindi-first copy, ASHA/PHC/MCP or
  other India-programme terms. Language picker is global with listen
  affordances; English is selected by default.

Metadata: `hidden_files/bloom-v2/metadata.json`. Prompts:
`files/bloom-v2/stitch-prompts.md`. Design system: `files/bloom-v2/DESIGN.md`.

## 2. Android V2 (Kotlin + Jetpack Compose)


### Implemented

- Project: `android-app/BloomAndroid/` (label **Bloom**, version
  `2.0.0-bloom`, versionCode 2; `applicationId` remains
  `com.maasaathi.app` internally — documented migration decision)
- Source ZIP: `files/BloomAndroid-source.zip` (162 KB, 78 files)
- Debug APK: `files/Bloom-debug.apk` (17,238,942 bytes,
  sha256 `bbd1bf882d410338d6f23333fad8b9b80905b004775cd1e8524f76265227e5e9`)
- English default, Hindi optional, other global languages listed as
  coming soon until reviewed; generic international care content;
  units kg/lb + cm/in, country/emergency-number settings, locale dates,
  RTL-ready; Bloom theme/components/ring/hero/floating nav; all V1
  offline features preserved (onboarding, Today, Learn weeks 4–42 +
  topics/search/save/TTS, Care/records/questions/trackers, Prepare/
  hospital bag/contacts, Help/warning signs/call intents,
  settings/privacy/export/import/delete).
- Grep of Android source: no ASHA/ANM/PHC/MCP/PMSMA/VHSND/JSY/JSSK/
  Maa Saathi/mother-child-card terms remain.

### Parity audit (code vs Stitch screenshots)

| Stitch | Android | Gap |
|--------|---------|-----|
| 01 Welcome | Wordmark, serif tagline, arch hero, English first, coming-soon locales, Continue | Hero is flat vector, not photographic |
| 02 Due date | Lotus step dashes, serif question, choice cards, I-don't-know path | — |
| 03 Today ⭐ | Asymmetric BloomRing + portrait card, ritual, baby, appointment, supplement, help pill, floating nav | Portrait is vector illustration |
| 04 Week guide | Arch artwork, trimester eyebrow, Listen/Save, icon-badged sections, prev/next | — |
| 05 Care | Mini-ring, next appointment, timeline Done/Next/Upcoming, gentle tracking | — |
| 06 Prepare | Readiness count + dots, Where/Who/Getting-there, bag progress, partner note | — |
| 07 Help | Calls first, warning grid, summary, non-diagnosis note | — |

No emulator/device/Paparazzi/Roborazzi rendering path exists in this VM,
so Android screenshots were **not** captured; on-device visual check is
still required (small heights, 200% text, TalkBack, sunlight). Compile
success is not claimed as visual verification.

### Build verification

- `:app:assembleDebug` — **BUILD SUCCESSFUL** (2m 17s)
- `:app:lintDebug` — **BUILD SUCCESSFUL**, 0 errors, 3 warnings
  (ModifierParameter, DataExtractionRules, ObsoleteSdkInt)
- Unit tests: Gradle `testDebugUnitTest` executor NPEs in this VM
  (pre-existing V1 bug; test sources compile); JUnitCore on compiled
  classes — **OK (26 tests)**
- `aapt2 dump permissions`: **no INTERNET** (POST_NOTIFICATIONS, VIBRATE
  + WorkManager-merged WAKE_LOCK/ACCESS_NETWORK_STATE/
  RECEIVE_BOOT_COMPLETED/FOREGROUND_SERVICE)
- `aapt2 dump badging`: label `Bloom`, versionCode 2,
  versionName `2.0.0-bloom`, minSdk 26, target/compileSdk 35

## 3. Limitations and next steps

1. Clinical + per-language native review before release; only English
   and Hindi are enabled, other languages must not ship unreviewed.
2. “Bloom” trademark/domain/store checks; final applicationId decision.
3. On-device visual/accessibility QA; entry-level phone + airplane mode.
4. Pregnancy-loss and postpartum pathways; PIN/app-lock if desired.
5. Signed release build, privacy policy, data-safety form; shrink APK.
6. Generated Stitch imagery production rights must be confirmed if ever
   used beyond design reference; Android artwork is original vector.
