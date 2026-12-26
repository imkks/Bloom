---
name: Bloom — Pregnancy Companion
colors:
  background: '#fbf6ef'
  surface: '#fffdf9'
  surface-container-low: '#f7eee6'
  surface-container: '#f3e7dc'
  surface-container-high: '#ecdccf'
  on-surface: '#35202e'
  on-surface-variant: '#6e5a66'
  outline: '#a58b96'
  outline-variant: '#e3d2d8'
  primary: '#8e3b52'
  on-primary: '#ffffff'
  primary-container: '#f6dce2'
  on-primary-container: '#4a1f2d'
  secondary: '#5f7161'
  on-secondary: '#ffffff'
  secondary-container: '#dce5d8'
  on-secondary-container: '#2e3d30'
  tertiary: '#8a6a2f'
  on-tertiary: '#ffffff'
  tertiary-container: '#f7e7c3'
  on-tertiary-container: '#4d3a12'
  error: '#a3262e'
  on-error: '#ffffff'
  error-container: '#f9dedc'
  on-error-container: '#410e0b'
typography:
  display:
    fontFamily: Playfair Display
    fontSize: 44px
    fontWeight: '600'
    lineHeight: 50px
  headline:
    fontFamily: Playfair Display
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 38px
  title:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 27px
  body:
    fontFamily: Plus Jakarta Sans
    fontSize: 17px
    fontWeight: '400'
    lineHeight: 26px
  body-strong:
    fontFamily: Plus Jakarta Sans
    fontSize: 17px
    fontWeight: '700'
    lineHeight: 26px
  label:
    fontFamily: Plus Jakarta Sans
    fontSize: 15px
    fontWeight: '700'
    lineHeight: 21px
  caption:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
rounded:
  sm: 10px
  DEFAULT: 16px
  md: 20px
  lg: 28px
  xl: 36px
  full: 9999px
spacing:
  unit: 4px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  gutter: 16px
  margin-mobile: 22px
---

## Brand and purpose

Bloom is a private pregnancy studio in her pocket: editorial calm, a daily
ritual, and expert care without noise. Working tagline: “Your pregnancy,
beautifully in your pocket.” It is an international, English-first consumer
product women choose for beauty and trust. Every core feature is free, works
offline, and needs no account. It must never feel governmental, clinical,
form-like, or like a pastel template.

Character: luminous, intimate, assured. World: modern maternity editorial,
soft daylight, linen, botanical forms, moon and bloom cycles, journal, water
glass, fruit, flowers, and partner/family warmth without stereotypes.

## Signature: the Bloom ring

A petal and moon-phase progress ring around the current week gradually opens
across trimesters. Small petal markers carry milestones: appointments,
preparation, and birth. The ring encodes real progress and appears on Today,
Care, and Prepare; it is never decoration only. Quiet chrome lets the hero
image, week numeral, and ring carry the richness.

## Visual language

Warm ivory canvas, deep plum ink, rosewood primary actions, blush and apricot
tints, sage for calm completion, muted gold for milestones. Red is reserved
for urgent help, refined rather than alarm-banner. Original diverse
international maternity imagery: varied skin tones, hair, body types, ages,
and family structures, tasteful and non-sexualized. No institutional teal,
government green, purple-blue gradients, glassmorphism, glows, blobs, emoji
icons, stock glamour, or copied competitor assets.

## Typography and language

Elegant editorial serif for display and week numerals; warm humanist sans for
body, labels, and controls. Body starts at 17px, critical labels at 15–20px.
English-first sample copy, localization-ready for Spanish, French,
Portuguese, Arabic, Hindi, Kiswahili and RTL. Long labels and large text must
never clip. Numbers are clear and tabular where compared.

## Layout and interaction

Mobile-first Android, 360–412px wide. Each main screen has one immersive hero
moment, asymmetric editorial composition, one primary ritual or action, and
quiet supporting content in varied-size layered cards. Floating pill bottom
navigation: Today, Learn, Care, Prepare. Help stays distinct and reachable.
Minimum 56px primary targets, 48px elsewhere, 8px between targets. Icon plus
label for navigation and critical actions. Audio controls wherever essential
content appears. Every screen answers in three seconds: Where am I? What is
my next gentle step? How do I get help?

## Components and states

Primary buttons are generous pills; secondary actions are quiet text or
outlined pills. Checklist rows feel like a calm ritual, with large check
targets, words for state, and progress shown in words and numbers, never
colour alone. Inputs have visible labels, examples, inline help, and an
“I don’t know” path where relevant. Offline reassurance is quiet:
“Saved on this phone” and “Works without internet.” Motion is slow, soft,
and reduced-motion safe. No ads, paywalls, premium badges, shopping,
community feeds, account prompts, or marketing popups.

## Safety and privacy

Warning-sign screens are beautiful but unmistakable: call actions first,
pictograms with plain labels, emergency summary last. Never diagnose, score
risk, or imply guaranteed safety. Notifications are discreet by default.
Generic international terms only: midwife, doctor, clinic, hospital, birth
partner, emergency services.

---

## Lane E elevation (2026-12-26) — implemented tokens

The audit (`bloom-analysis/03-ux-redesign-audit.md`) found the system
designed but unfinished. This pass implemented it; the rules below are
now enforced in code, not just claimed here.

### Typography — bundled
Playfair Display (Medium/SemiBold) + Plus Jakarta Sans
(Regular/Medium/Bold) ship in `res/font/` as static instances cut from
the Google Fonts variable TTFs, SIL OFL 1.1 (licences in
`assets/licenses/`). Neither carries Devanagari; Compose falls back
per-glyph for Hindi. Body 17sp, labels 15–17sp, display 32–44sp serif.

### Colour semantics — enforced
Rosewood = action/selection/elapsed. **Sage = done only. Gold =
current week/milestone only.** Blush = baby. Red = urgent only.
Tint-cycling by list index is deleted. Components read
`MaterialTheme.colorScheme` roles, never raw light hexes, so dark
applies. Interactive outline darkened to #96707F (3.97:1).

### Plum-night dark theme
Background #1E1219, surface steps #2A1A24→#483140, ink #F7EAF0,
rosewood lightened #E8A0B4, sage #A9BFA6, gold #E3C078. Every text
pair ≥4.5:1 in both schemes (locked by `DesignTokensTest`). Follows
the system by default; Settings → Appearance pins System/Light/Dark
(profile `themeMode`). The red help pill stays red with white text at
night — same door, always.

### Spacing, radius, elevation
4dp grid (`BloomSpacing`): section header 32 above / 12 below, sibling
rows 12, card padding 20, unlike blocks 24; 22dp screen margin is the
one deliberate exception. Radius hierarchy (`BloomRadii`): hero 32,
card 28, row 24, inner/chip 16, control 12, pill only for buttons,
nav, and real state words; nested radius = outer − padding. Cards
flat with hairline borders; one 8dp shadow token for floating chrome
(nav + help pill) only.

### Motion language
One easing `CubicBezier(0.2, 0, 0, 1)`; 150ms feedback / 250ms enter /
400ms hero. Route crossfade + 8dp rise (tabs fade only, back
reverses), press scale 0.98 + ripple on every custom surface
(`Modifier.bloomClickable`), Bloom ring petals open in sequence on
Today, nav pill crossfades, checklist completion haptic tick. No
loops, no bounce. **All gated by the profile reduced-motion
preference** via `LocalReducedMotion` — the Settings toggle is real.

### Icons
34 hand-drawn outline icons (`ui/components/Icons.kt`), 24dp grid,
1.9 stroke (2.0 check/warning), round caps. Today = sunrise (Calendar
is its own glyph again); kick, contraction, weight, heart-pulse,
drop, symptom, ultrasound, meal, names, transport, partner, share,
moon/sun, search, camera, kegel, pill, journal, widget, clock, water
each have their own. Leaf means body/nature only.

### Signature reuse
The ring's petal language carries progress everywhere: Learn's
trimester journey (sage = weeks lived, gold = this week, state in
words), Prepare's readiness bloom (one petal per preparation item),
Care's vertical thread as hero, empty states. Richness lives in one
moment per screen; below it, quiet rows and hairlines.
