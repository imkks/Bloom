# Bloom — Pregnancy Companion (V2, international)

*Your pregnancy, beautifully in your pocket.*

A private pregnancy studio in her pocket: editorial calm, a daily ritual,
and expert care without noise. Native Kotlin + Jetpack Compose + Material 3,
English-first and localization-ready, designed as a beautiful women-centred
consumer product with accessibility built in invisibly.

- **No account, no OTP, no login**
- **No paywall, no subscription, no ads, no coupons, no shopping**
- **No `INTERNET` permission** — every core screen works in airplane mode
- English default; Hindi optional; Español/Français/Português/العربية/
  Kiswahili listed as coming soon until clinically + linguistically reviewed
- Signature **Bloom ring**: 40 petal ticks around the current week, opening
  across trimesters, petal markers for milestones
- Generic international care terms: midwife, doctor, clinic, hospital,
  birth partner, emergency services. Emergency number is user-entered,
  never assumed or hard-coded.

> **Content warning:** Week/topic content is original draft material marked
> `DRAFT — clinical review required`. It must be reviewed by a qualified
> maternal-health clinician and native language reviewers before release.
> “Bloom” is a working brand; trademark/domain checks are still required.

## Build & run

Requirements: JDK 17, Android SDK platform 35 + build-tools 35.0.0,
Gradle wrapper included (8.9).

```bash
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

- App label `Bloom`, version `2.1.0-bloom-parity` (versionCode 3)
- `applicationId` remains `com.maasaathi.app` internally for this V2 build
  (documented decision; changing it is a fresh-install/migration choice)
- minSdk 26, target/compileSdk 35, Kotlin 2.0.21, Compose, Room, DataStore,
  WorkManager. No network layer by design.

## Design parity

Stitch project “Bloom — Pregnancy Companion (International)”
(`595673440788072388`), design system `assets/e8501b3c308f4bbf80ae849816a0ba77`.
Android translates tokens/components natively (ivory/plum/rosewood/blush/
sage/apricot-gold, bundled Playfair Display + Plus Jakarta Sans (OFL, in res/font), body 17sp, floating pill
navigation, Bloom ring, original Compose/vector hero artwork). Stitch HTML
is not shipped. Hero imagery is flat vector illustration, not photographic.

## Features

Onboarding (global language + due-date paths incl. “I don’t know”), Today
(Bloom ring, ritual, baby/body, next appointment, supplement, Listen, help),
Learn (weeks 4–42, day-by-day guide with approximate week-anchored baby
size/weight and a daily tip, 25 topics/search/save/TTS, a rotating
daily-focus note, a weekly meal planner over 18 offline meal ideas with
veg/egg/low-cost filters, favourites and an auto grocery list, and a
60-name baby-name browser with meanings and favourites — all original
Bloom content in English + Hindi), Care (appointments, a calendar
timeline with optional device-calendar export via intent, an ultrasound
tracker with scan schedule and records,
visit records, questions, trackers: movements, contractions, weight/BP/
sugar, symptoms), Prepare (birth/transport plan, hospital bag, to-do and
shopping lists with templates, contacts,
emergency card), Get help now (calls first, warning signs, no diagnosis),
Settings/privacy (language, units kg/lb + cm/in, country/emergency number,
text size, reduced motion, discreet notifications, JSON export/import,
delete-all). Calls use `ACTION_DIAL`; no number is invented.

## Accessibility & privacy

48dp minimum / 56dp primary targets, icon+label, semantics/content
descriptions, large-text resilience, non-colour status cues, TTS audio,
RTL-ready layouts (`supportsRtl`), discreet notifications,
`allowBackup=false`, all records in the app sandbox.

## Release checklist

- [ ] Clinical review (named reviewer + date in app) and per-language
      native review before enabling each locale
- [ ] Trademark/domain/store-name checks for “Bloom”
- [ ] On-device visual QA (small heights, 200% text, TalkBack, sunlight)
- [ ] Pregnancy-loss and postpartum pathways
- [ ] Signed release build, privacy policy, data-safety form
- [ ] Decide final applicationId/package and data-migration story

## Parity release (2.1.0-bloom-parity)

Bloom now covers the original Pregnancy app's offline feature set (see
parity report in the project notes): kegel trainer (20 levels, exact
142 day-workouts), bump photo journal with collage, kick/contraction
depth with history and charts, weight BMI + gain band, journal/mood
with search/filters/month calendar, birth/loss/postpartum lifecycle,
user appointments with reminders, legacy `.apt` import/export for
migrating existing users, complete idempotent backup, CSV x5 export,
weekly anniversary notifications, home-screen widgets, 58 recipes with
17-day rotation, exact fruit/dimensions, consent + demo onboarding,
partner page, doctor/family summary and shareable week card. Design:
bundled Playfair Display + Plus Jakarta Sans, plum-night dark theme,
motion language gated by the reduced-motion setting, 34-icon set.
Records stay on the phone: no account/paywall/ads/analytics. INTERNET is used only to download illustrations once (Cloudflare R2), then they work offline.
Content remains original and draft-marked pending clinical review;
locales remain English + Hindi until native/clinical review per language.
