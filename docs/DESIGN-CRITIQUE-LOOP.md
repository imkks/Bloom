# Bloom design critique loop

## Round 1 — distill clutter, legal to privacy/terms (2026-12-28)

Base: `587f7c6` on `impeccable/polish-2026-12-28`. Four read-only audit
lanes (A: Today/DayByDay/BabyStudio/Onboarding/AppLock; B: Learn/Explore/
Library/Meal/Recipe/WeekCard; C: Care/Trackers/Danger/Kegel/Weight/Bump/
Journal/Ultrasound/Appointments; D: Prepare/Lists/BirthPlan/Partner/
Timeline/Settings/ShareCards/Lifecycle), then four implement lanes in the
same split. Method: impeccable critique rubric (Nielsen heuristics /40) +
native audit dimensions (/20), distill/clarify, unslop. Direction: clutter
and verbose copy down, say less do more, no decision fatigue, magic/IP
hidden, legal warnings to privacy/terms, urgent safety stays 1-tap,
visual-first.

**Honest limits:** code audit only. No device, screenshot, TalkBack or
detector-engine pass was run in this round; hierarchy, contrast, motion and
accessibility claims are code-inferred, and no post-round score is claimed.
Re-scoring needs a device pass (Round 2).

### Baseline scores and word counts (pre-round)

Word counts are EN chrome copy in code (all states/branches summed, Hindi
not counted), so they are inventory size, not one rendered screen. Methods
differ slightly per lane; treat as ±15%.

| Lane | Critique /40 | Audit /20 | EN chrome words (baseline) |
|---|---|---|---|
| A | 21–34 by screen (Today-active 26, DayByDay 21, BabyStudio 25, consent 24, AppLock 34) | 13–16 by screen | ~918 (Today 247, DayByDay 227, OnboardingExtras 172, Onboarding ~146, BabyStudio 106, AppLock ~45) |
| B | 25 | 12 | Per-screen chrome 11–238; worst full-scroll: practical guides ~920, meal Week tab ~430, FAQ closed list ~385, week guide ~380 (incl. ~110 duplicate week cards), names ~120 chrome before first name |
| C | 25 | 13 | ~2,574 in-file + ~1,400 rendered content ≈ 3,970 (Trackers 548, Care 425 + 886 questions library, Ultrasound 319 + ~490 guide) |
| D | 23 | 13 | 1,676 (Lifecycle 409, Settings 389, Prepare 345, Timeline 154, Lists 133, Partner 116, BirthPlan 82, ShareCards 48), plus content banks behind them (71 wishes, 65 bag items, 148 to-dos) |

Aggregate baseline: **critique ≈25/40, audit ≈13/20**. Cognitive load was
high in every lane (4–6 of 8 checklist items failing). Headline finding,
all lanes: the prose was already short; the clutter was structural —
duplicate doors to the same job, the same content rendered 2–3 times,
inventory counts as subtitles, filter walls before content, and the same
legal/offline lines repeated on every screen.

### What was removed / merged

- **Repeated legal/offline chrome:** `OfflineLine` references cut from 55
  (15 files) to 3 (component definition + Bump). Disclaimer paragraphs and
  "general information" footers removed from feature screens; where a
  number/range is shown, a short chip ("General information", "Draft ·
  review pending", offline chip) replaces the paragraph.
- **Duplicate content/doors:** Today's quick-tips swipe section removed
  (week cards stay; tips were half reprints of the week guide). Care hub:
  the Trackers-hub door (a second Care hub) replaced by the one unique
  destination, Symptom log; duplicate VisitForm/DoctorSummary/Timeline
  doors demoted/merged. Quick tips narrowed to the 3 original tips.
- **Headers and pills:** wordmark dropped from sub-screen headers
  (back + title suffices); Explore/Library headers lost their subtitle
  parameter (counts and category lists that restated the chips below);
  category/status pills that only restated titles or the active filter
  removed or demoted; recipe/meta pill stacks merged toward one
  decision-relevant line.
- **Decision walls:** filter/chip rows and always-expanded forms demoted
  behind single doors or collapsed groups across Learn/Library/Meal,
  Journal, Lists, BirthPlan (starter wishes as tap cards, catalogue
  behind "More") and Settings (regrouped; backup/format jargon —
  JSON/.apt/CSV — out of the main scroll).
- **Copy:** subtitles and explainers shortened to benefit lines; jargon
  plain-ised (BP systolic/diastolic → top/bottom number); inventory counts
  ("12,498 names", "51 guides · 294 days…") removed from chrome. Content
  itself was not deleted — libraries and guides moved behind one tap.

### Legal move

- New `docs/privacy.html` and `docs/terms.html` carry the full text:
  records-on-device + honest download-only note (illustration downloads
  from `bloom-media.evertraillabs.in` are visible to the CDN; records
  never leave), medical-information section, "how the numbers work"
  methodology (estimates/averages, scan windows, clinician wins), backups
  and sharing. ~450–550 EN words of repeated disclaimer/privacy copy
  leave the UI.
- In-app: one **Settings → Privacy & terms** row; consent gate keeps a
  short form (privacy 1 line + urgent medical core + Privacy/Terms link,
  consent still recorded in-app). The hosted URL is still a TODO
  placeholder, so the row falls back to the in-app About text, which
  stays until the pages are published — legal copy was not deleted before
  its new home is live.
- TODOs before publishing (marked in both pages): effective date, legal
  developer name, support email, hosted URL, Hindi version. Play Data
  Safety must match (download-only INTERNET).

### Guardrails kept

- Urgent safety stays in UI, 1-tap: Help/Danger door, danger signs,
  reduced-movement and contraction "do not use to decide hospital"
  warnings, self-harm line, stop-if-hurts — shortened at most, never
  moved to legal pages.
- Point-of-risk warnings stay: share-warning dialog, destructive-delete
  confirms with counts, PIN warning, backup plaintext warning at export,
  recipient-facing line in shared payloads.
- "Draft · clinical review pending" shrinks to a chip; it is deleted
  only after clinical review actually happens.
- Loss/paused/postpartum fencing and restraint untouched except noted
  demotions; no fake stats, no guilt/dark patterns; counts that help her
  act (favourites, grocery done/total) kept.

### Integration evidence

Sequential Gradle runs (lane-local `GRADLE_USER_HOME`, `-Xmx1536m`,
`--max-workers=1`), 2026-12-28:

- `:app:compileDebugKotlin` — BUILD SUCCESSFUL (3m23s; only pre-existing
  `Theme.kt` status/navigation-bar deprecation warnings).
- `:app:testDebugUnitTest` — BUILD SUCCESSFUL (3m); **188 tests, 0
  failures/errors/skipped**.
- `:app:lintDebug` — BUILD SUCCESSFUL (8m57s); **0 errors, 47 warnings**
  (33 GradleDependency, 4 UnusedAttribute, 3 HardcodedText, 3
  AndroidGradlePluginVersion, 1 OldTargetApi, 1 ObsoleteSdkInt).
- `:app:assembleDebug` — BUILD SUCCESSFUL (4m41s); `app-debug.apk` 20M.

Compile fix during integration (only one): `Trackers.kt` HealthLogs
subtitle Hindi string was left syntactically broken by the lane edit
(dangling fragment after the removed weight-chart clause); trimmed to
match the shortened English line. No other code changes in integration.

Local commit only — not pushed.

## Round 2 — fewer decisions, safety paths (2026-12-28/29)

Base: `3996e47` (Round 1) on `impeccable/polish-2026-12-28`. Four
read-only re-critique lanes in the Round 1 split, then four implement
lanes against their P1 lists, integrated as one local commit. Same
method and limits as Round 1: code audit only, no device, screenshot,
TalkBack or detector-engine pass; hierarchy/contrast/motion claims are
code-inferred.

### Re-critique scores and word counts (of the Round 1 head)

These scores describe `3996e47` **before** this round's changes — they
are the Round 2 baseline, not a post-round claim. Word counts are EN
chrome copy in code (all states/branches summed, Hindi not counted;
methods differ slightly per lane, ±15%), recounted identically at both
heads within each lane, so the deltas are the comparable number.

| Lane | Critique /40 | Audit /20 | EN chrome words (Round 1 head) |
|---|---|---|---|
| A | Today-active **30**, DayByDay **27**, BabyStudio **29** (consent 29, date 29, language 33, notify 34, AppLock 35) | Today 15, DayByDay 14, BabyStudio 14 | Today 225, DayByDay 136, BabyStudio 59, Onboarding 98, OnboardingExtras 184 in code (visible consent ~70), AppLock ~37 |
| B | **28** (was 25) | **12** (flat — distill did not touch virtualisation/adaptivity) | Lane total 725 → **523** (−28%) |
| C | **28** (was 25) | **13** (flat) | Lane total 2,326 → **2,069** (−11%; first-viewport words fell far more) |
| D | **27** (was 23) | **14** (was 13) | Lane total 1,984 → **1,583** (−20%); privacy.html ~960, terms.html ~887 |

Headline: Round 1 removed words and doors honestly and kept urgent
safety visible; what remained was second-order structure — equal-weight
control bands, duplicate selectors/writers, decision walls that return
when "More" opens, hand-typed dates, and safety paths that dead-end
(no saved number, low mood, Help hidden under the keyboard).

### What changed

- **Lane A (Today/DayByDay/Studio/Onboarding):** Today header is Listen
  only (Settings gear out); the weekly task no longer asks "+ Add" in
  the daily card — Today only reflects it once added in Prepare/Lists;
  check-up card is one whole-card tap with Doctor questions as a quiet
  text link. DayByDay control band collapsed: Save is a header bookmark,
  Jump is a text link beside prev/next, week Listen is a circle by the
  first heading (before the text it reads) with the spoken day/week/size
  intro restored, and "More this week" resets per day. BabyStudio lens
  card (third copy of size, second lens selector) is one quiet
  phrase+dims line in the lens chosen on Today; Share is the screen's
  one filled action; wordmark and Guide link out; hardcoded white stage
  → theme surface; Listen is the circle pattern. Onboarding date methods
  5 → 4 (conception folds in as a secondary link, same stored method),
  cycle stepper behind an expander (default 28, "Cycle-adjusted" jargon
  gone). Consent checkbox removed — "I agree, continue" alone is the
  consent, timestamp still stored; wordmarks off consent/notify/About.
- **Lane B (Learn/Explore/Library/Meal/Recipe/WeekCard):** Learn week
  ribbon (trimester chips + 10–15 week chips) behind one "Other weeks"
  door that opens scrolled to her week; hero image+caption are one door
  to the guide; Quick tips regains one quiet door (it was orphaned,
  reachable only from mismatched search rows). FAQ default view is one
  top question per category for her stage, category chips behind a
  Filters expander with a "Filter on" pill; Practical guides default to
  saved-first short list, not all 51 cards. Search is ranked (title >
  body, hub-landing sections penalised) and capped at ~12 rows total
  instead of 12 sections / ~71 equal rows. Content with no Hindi text
  yet (practical guides, photo menu, twins/tests extras, some search
  results) now says so in Hindi instead of switching silently; name
  meanings/search rows use Hindi where it exists; Plan25 "min · serves"
  and meal-slot pills are Hindi-paired. "Favourites" → "Saved"
  everywhere; name-row save state is a visible bookmark with semantics,
  not tone alone; the wrong "Downloads once" chip is off Baby names
  (bundled catalogue). Grocery label now reflects week offset + active
  diet/low-cost instead of always claiming "this week's plan"; the
  diluting "General information only —" prefix is off the meal/recipe
  food-safety lines (the safety line itself stays). Recipe detail gains
  a meal illustration and a quiet Share row; WeekCardView save is a
  small bookmark pill + share icon, not a full-width button per card.
- **Lane C (Care/Trackers/Danger/Kegel/Weight/Journal):** Help bar no
  longer hides under the keyboard — it rides the IME inset, so 1-tap
  Help survives text entry. Hand-typed dates/times are gone: Movement
  manual-add and Weight log use the existing date/time pickers (Weight
  defaults to today). Low-mood selection (Journal quick-mood, SymptomLog)
  now offers a gentle support route — trusted person/clinician plus the
  Help screen; no helpline number is shown, because none is
  verified/approved for this build. Danger with no saved number says so
  plainly in the sign dialog ("ask someone nearby to take you for care")
  with an honest "Add a number in Prepare" action, and call rows label
  the missing number instead of implying a call. Care groups
  Journal/Scans/Kegel/Bump/Symptoms behind one "More for you" row
  (13 → 10 default destinations); doctor-question starters stay until
  dismissed or all added. Journal editor type comes from the entry
  point (no type/subtype chip walls, no duplicate appointment type).
  Kegel draft line restored to "Draft pending clinical review. These
  exercises do not replace medical care." at the top of the home card.
- **Lane D (Prepare/Lists/Partner/Settings/Share/Lifecycle/legal):**
  Fabricated due dates killed — Partner, DoctorSummary, Lists weekly
  tasks and ShareCards show an add-your-date state (or omit the lines)
  instead of silently inventing `today + 16 weeks`. Prepare plan/contact
  fields autosave (debounced) with a Saving…/✓ Saved tick, no per-field
  Save buttons; duplicate bag-essentials CTA hidden once items exist;
  Emergency card with no number gets an "Add an emergency number"
  primary. Settings: text size/appearance/units behind "More choices",
  blood group is a chip picker (legacy free-text values stay selectable),
  backup door labelled "Show · save or restore a copy", duplicate About
  row removed, share-chooser titles in plain words (no `.apt`/`CSV`),
  delete-all dialog lists real per-type record counts before consent,
  and delete-all also clears cached illustrations + the shared
  week-card image. Share failures surface ("Sharing did not work…")
  instead of silent catches. Stop-tracking copy now names what actually
  survives (incl. kegel records). Legal pages gain `noindex` until
  TODOs are filled, no-cloud-backup and CDN log-retention lines, honest
  PIN wording, stop-tracking survivors, widget-visibility note, and
  terms age/discontinuation lines.
- **Integration fix (noted gap):** consent short form and About full
  form in `OnboardingExtras.kt` now carry both hard disclosures in
  Hindi-paired copy — pictures download as needed from a CDN that can
  see IP address, device user-agent, file requested and time (never
  records), and "Draft pending clinical review" — and the inaccurate
  "Illustrations download once" / "Nothing leaves unless you share"
  wording is removed. Settings carries the same two lines until the
  hosted pages are live. The hosted URL is still the TODO placeholder
  with the in-app About fallback; legal copy was not deleted before its
  new home is live.

### Still open (not claimed done)

Meal 5-tab/3-system merge (only the grocery-label correctness fix
landed), Hindi translation of practical guides / photo menu / twins
content (labelled honestly, not translated), legal hosting + TODO
identity fields + Hindi pages, undo on item deletes, ShareCards
preview-vs-bitmap WYSIWYG, duplicate writers (weight/BP/mood homes),
orphaned Trackers hub route, lazy lists and adaptivity (audit
dimensions B/C stayed flat for exactly these), and any device verdict.
Urgent safety copy, loss/postpartum fencing and the draft-review
disclosure were protected, not traded for score.

### Integration evidence

Sequential single-task Gradle runs (lane-local `GRADLE_USER_HOME` under
`~/workspace/projects/bloom-loop/`, `-Xmx1536m`, `--max-workers=1`),
2026-12-28/29:

- `:app:compileDebugKotlin` — BUILD SUCCESSFUL (2m54s; only pre-existing
  `Theme.kt` status/navigation-bar deprecation warnings). No compile
  fix was needed in integration.
- `:app:testDebugUnitTest` — BUILD SUCCESSFUL (1m19s); **188 tests, 0
  failures/errors/skipped**.
- `:app:lintDebug` — BUILD SUCCESSFUL (1m51s); **0 errors, 47 warnings**
  (33 GradleDependency, 4 UnusedAttribute, 3 HardcodedText, 3
  AndroidGradlePluginVersion, 2 ModifierParameter, 1 OldTargetApi, 1
  ObsoleteSdkInt) + 14 information.
- `:app:assembleDebug` — BUILD SUCCESSFUL (19s); `app-debug.apk`
  22,025,319 bytes.

Local commit only — not pushed.

## Round 3 — primary above the fold, no invented week, undo (2026-12-29)

Base: `4f93eb1` (Round 2) on `impeccable/polish-2026-12-28`. Four
read-only re-critique lanes in the Round 1 split (`audit-*-r3.md`),
then four implement lanes against their P1 lists, integrated as one
local commit. Same method and limits as Rounds 1–2: code audit only,
no device, screenshot, TalkBack or detector-engine pass;
hierarchy/contrast/motion claims are code-inferred.

### Re-critique scores and word counts (of the Round 2 head)

These scores describe `4f93eb1` **before** this round's changes — the
Round 3 baseline, not a post-round claim. Word counts are EN chrome
copy in code (all states/branches summed, Hindi not counted; methods
differ slightly per lane, ±15%), recounted identically at both heads
within each lane, so the deltas are the comparable number. Chrome
inventory rose in B/C/D while visible default-state words fell: the
increase is conditional honesty/state copy (English-only pills,
truthful labels, unsaved-number and support copy) that renders one
branch at a time.

| Lane | Critique /40 | Audit /20 | EN chrome words (Round 2 head) |
|---|---|---|---|
| A | Today-active **31**, DayByDay **28**, BabyStudio **30** (consent 30, date 31, language 33, notify 35, AppLock 35) | Today 15, DayByDay 15, BabyStudio 15 | Today 231, DayByDay 146, BabyStudio 57, Onboarding 108, OnboardingExtras 249 in code (visible consent ~90), AppLock ~37 |
| B | **30** (was 28) | **12** (flat third round — virtualisation/adaptivity untouched) | Lane total 537 → **603** (+66 honesty/state copy; visible defaults fell: FAQ ~285→~70, search ~380→~75, practical ~95→~50) |
| C | **30** (was 28) | **14** (was 13) | Lane total 2,281 → **2,388** (+107, mostly support/unsaved-number honesty copy) |
| D | **30** (was 27) | **14** (flat) | Lane total 1,455 → **1,656** (+201 honesty/no-date/share copy) |

Headline: Round 2 landed nearly the whole implement list; what
remained was hierarchy altitude (primary below the fold), invented
state (a fabricated week where no due date exists), dead ends
(no undo, duplicate writers, an orphaned hub), and honesty copy
that had regrown into walls.

### What changed

- **Lane A (Today/DayByDay/Studio/Onboarding):** Today's primary
  ("Read the week N guide") sits directly under the hero, above the
  fold and before the size block; week is no longer stated four
  times (headline carries it, hero is image-in-place); shortcut
  chips are the two clinical 1-taps only (Kicks/Contractions —
  Journal chip out); the check-up "Doctor questions" link is a
  sibling of the card tap target, never nested inside it, so
  TalkBack reaches it as its own stop. No due date = one honest
  add-your-date ask, no invented week/size/countdown. BabyStudio
  Share is the filled primary in the header, not below the fold,
  and the lens choice comes after the magic, not before it.
  Consent gate is visual-first: three icon rows, ~45 visible words;
  the full CDN sentence (IP / user-agent / file / time) lives
  behind "Privacy and terms" in About, while the urgent medical
  core and the draft-review line stay on the gate verbatim in both
  languages.
- **Lane B (Learn/Explore/Library/Meal/Recipe/WeekCard):** the
  5-tab / 3-system meal merge landed — photo menu folds into Today
  behind one door and the grocery list is a section of the week it
  is built from, so its controls are no longer on another tab;
  legacy saved tab names map onto the merge (Plan25/Today17 →
  Today, Grocery → Week) so nothing is lost. No trimester chips
  when the due date sets it, and a restored manual override cannot
  contradict her week. Search results render in rank order, each
  row labelled with its section, with tappable Hindi suggestions
  that match real content. Recipe illustration is mapped by meal
  kind and captioned as generic — never presented as this dish
  (the v2 meal set is all vegetarian thalis, so it cannot imply
  egg/meat for a Veg recipe). Week-specific surfaces (tips, FAQ
  stage order, Explore) show an add-date state instead of an
  invented week when no due date is saved.
- **Lane C (Care/Trackers/Danger/Kegel/Weight/Journal):** the
  orphaned Trackers hub screen is deleted — nothing navigated to
  it, Care's tiles are the doors — and integration removed the
  now-dead `Route.Trackers` enum value, its `NavigationModel`
  owner-tab entry and the MainActivity branch (saved-state restore
  parses routes with `runCatching { Route.valueOf }`, so a restored
  "Trackers" name safely falls back instead of crashing; no test
  referenced it). Duplicate weight writer closed: HealthLogs
  writes BP and sugar only, Weight (chart + date picker) is the
  one weight door, with a quiet cross-link and coercion of any
  restored pre-R3 `kind="weight"` state. Danger's reduced-movement
  sign is first and full-width — the sign a mother notices at
  home no longer sits last below the fold. Low-mood support card
  is dismissible for the day (support at tap time, not a banner
  on a shared phone by evening).
- **Lane D (Prepare/Lists/Partner/Settings/Share/Lifecycle/legal):**
  undo landed — Lists, Hospital Bag and Birth Plan deletes offer
  an Undo snackbar restoring the exact row/selection. ShareCards
  is WYSIWYG: the preview is the actual shared bitmap rendered
  smaller (drawn in 1080×1350 coordinates at any output size).
  Prepare readiness uses a stable denominator, so the ring moves
  only when the packed proportion does; phone contacts are cards
  when filled and collapse behind one Add button when empty;
  autosave ticks also after clearing a field to empty. Settings
  results surface as a snackbar over the current scroll position,
  blood-group chips save on tap like every other instant setting,
  and delete-all clears the whole app cache (current + legacy
  illustration caches, shared week-card image, temporary bump
  photo files). `docs/privacy.html` updated to match (exact-image
  share preview, whole-cache deletion). No-due-date states in
  Care/AncPlanner replace the old invented week-24 schedule.

### Still open (P1, not claimed done)

- **Legal hosting:** privacy/terms pages still unpublished —
  hosted URL is the TODO placeholder with the in-app About
  fallback; identity fields (effective date, legal developer
  name, support email) and Hindi legal pages unfilled. Play Data
  Safety must match download-only INTERNET.
- **Hindi content:** practical guides, photo menu and twins/tests
  extras still have no Hindi text — labelled honestly in Hindi,
  not translated. Content-bank Hindi (JSON) remains open.
- **Helpline:** low-mood support routes to a trusted
  person/clinician plus Help; no helpline number is shown because
  none is verified/approved for this build. Clinical review of
  content (the "Draft pending clinical review" disclosure) is
  still pending — the chip stays until review actually happens.
- **Device verdict:** no on-device, screenshot or TalkBack pass
  this round — primary-above-fold, nested-target fix, chip rails
  at 1.45× text, lazy-list/adaptivity gaps (audit B flat at
  12/20 for exactly this) are all code-inferred until tested on
  a phone.
Urgent safety copy, loss/postpartum fencing and the draft-review
disclosure were protected, not traded for score.

### Integration evidence

Sequential single-task Gradle runs (lane-local `GRADLE_USER_HOME`
under `~/workspace/projects/bloom-loop/`, `-Xmx1536m`,
`--max-workers=1`), 2026-12-29:

- `:app:testDebugUnitTest` — BUILD SUCCESSFUL (3m8s, includes
  `compileDebugKotlin`; only pre-existing `Theme.kt`
  status/navigation-bar deprecation warnings); **188 tests, 0
  failures/errors/skipped**. No compile fix was needed in
  integration; the only integration code change was the
  `Route.Trackers` cleanup above.
- `:app:lintDebug` — BUILD SUCCESSFUL (3m39s); **0 errors, 47
  warnings** (33 GradleDependency, 4 UnusedAttribute, 3
  HardcodedText, 3 AndroidGradlePluginVersion, 1 OldTargetApi, 1
  ObsoleteSdkInt, remainder in the full report).
- `:app:assembleDebug` — BUILD SUCCESSFUL (1m20s); `app-debug.apk`
  20,880,543 bytes, copied to `~/workspace/your_files/Bloom-top1-debug.apk`.

Local commit only — not pushed.

## Round 4 — final re-critique + small implement batch (2026-12-29)

Base: `c551bbd` (Round 3) on `impeccable/polish-2026-12-28`. Four
read-only re-critique lanes in the Round 1 split, aggregated in
`audit-r4.md` (bloom-loop project folder), then one small implement
batch — not a full round. Same method and limits as Rounds 1–3: code
audit only, no device, screenshot, TalkBack or detector-engine pass;
hierarchy/contrast/above-the-fold claims are code-inferred.

### Final scores (of the Round 3 head, before this batch)

| Lane | Critique /40 | Audit /20 |
|---|---|---|
| A — Today (+DayByDay/Studio/onboarding) | Today-active **32** (DayByDay 28, Studio 31, consent 32, AppLock 35 carried) | **15** |
| B — Learn (+Explore/Library/Meal/Recipe) | **32** | **13** |
| C — Care (+trackers/Danger/records) | **31** | **14** |
| D — Prepare (+Lists/Partner/Settings/Share) | **32** | **15** |
| **Aggregate** | **≈32/40** | **≈14/20** |

Progression across the loop: critique **≈25 → 28 → 30 → 32/40**;
audit **≈13 → 13 → 13.5 → 14/20**. Critique has converged — the
remaining code-fixable P1s were small items, not a lane-sized list,
and a fifth distill round would trade against protected
safety/honesty copy for fractions of a point. Audit barely moved by
design: LazyColumn exists in only 2 files (Explore/Library), 26
feature files use `verticalScroll`, and there is zero
window-size-class/adaptivity code. That batch (lazy lists +
adaptivity) is the only path from audit 14 → 16+, as engineering
hygiene, not UX urgency.

Visible default-state words (EN, code-estimated ±15%): Today ~85
chrome + ~80 content, consent ~45, Learn ~105, Meal (Today tab) ~85,
Care ~90, Prepare ~110, Danger ~60 + pictogram labels. Chrome
inventory in code stays higher than Round 1 in B/C/D — conditional
honesty/state copy that renders one branch at a time. That trade is
correct; do not chase it down.

### What this batch changed

- **Low-mood question no longer dead-ends:** `q_disc_10` ("feeling
  anxious or low") now renders the shared `GentleSupportCard` —
  trusted person/clinician plus the Help (Danger) door, same wording
  as Journal/SymptomLog — both in Browse ideas and under the question
  once added to My questions. No helpline number is shown, because
  none is verified/approved for this build; inventing one is not a
  code fix.
- **One Help rule, verified and pinned:** the R4 audit flagged Help
  absent from Explore/Library/Meal sub-screens by file grep — in fact
  the app shell already renders the bottom bar with the 1-tap Help
  door on every non-tab, non-onboarding route, those screens
  included. Rather than add a duplicate in-screen button, the rule
  is now named in code (`NavigationModel.showsShellHelpDoor`, used by
  the shell) and pinned by a unit test covering
  Explore/Library/Meal routes and the all-routes invariant. Screens
  must not add a second Help button.
- **BirthPlan share parity with DoctorSummary:** Share now shows a
  preview of the exact text that will be sent, the quiet
  "Personal information — trusted people only" line, and the
  "Before you share" warning dialog (preferences + own-written
  wishes, forwardable) before anything leaves the phone. Previously
  it shared in one tap with no preview or warning.

Not in this batch (still open, code-fixable): mood/BP duplicate-writer
decision, lazy-list/adaptivity batch, carried P2 polish (DayByDay
headline/swipe, Studio pins, Lists Done/% pills, undo on record
deletes, search recents/deep-links, etc. — full list in `audit-r4.md`).

### Still open (external — cannot be closed in code)

- **Legal hosting (release blocker):** `PRIVACY_TERMS_URL` is still
  the `TODO.example.com` placeholder with the in-app About fallback;
  identity/date/email/jurisdiction TODOs, Hindi legal pages, noindex
  removal, Play Data Safety alignment.
- **Hindi translation:** practical guides, photo menu, twins/tests
  extras, search titles still EN-only — honestly labelled, not
  translated; content-bank JSON Hindi open. Listing copy must not
  claim parity.
- **Helpline + clinical review:** no verified helpline number shown
  (correctly not invented); "Draft pending clinical review"
  disclosure stays until review happens. Both need a
  user/clinical decision.
- **Emergency-number strategy:** Danger is honest when no number is
  saved, but a first-run user still cannot call from Bloom — a
  default/local number is a product/clinical call, not copy.
- **Device verdict:** above-the-fold primary, nested-target fix, chip
  rails at 1.45× text, Help-above-keyboard, TalkBack order, contrast
  — code-inferred across four rounds, never seen on a phone. This is
  the recommended next step before any further hierarchy claims.

Guardrails intact: Help 1-tap incl. lock bypass and above keyboard,
urgent safety copy verbatim, loss/postpartum fencing, draft-review
disclosure, honest download-only CDN framing, no invented
dates/numbers/stats.

### Integration evidence

Sequential single-task Gradle runs (lane-local `GRADLE_USER_HOME`
under `~/workspace/projects/bloom-loop/`, `-Xmx1536m`,
`--max-workers=1`), 2026-12-29:

- `:app:testDebugUnitTest` — BUILD SUCCESSFUL (4m55s, includes
  `compileDebugKotlin`; only pre-existing `Theme.kt`
  status/navigation-bar deprecation warnings); **189 tests, 0
  failures/errors/skipped** (188 + the new Help-door invariant test).
- `:app:lintDebug` — BUILD SUCCESSFUL (2m15s); **0 errors, 47
  warnings** (same count as Round 3).
- `:app:assembleDebug` — BUILD SUCCESSFUL (34s); `app-debug.apk`
  22,150,576 bytes, copied to
  `~/workspace/your_files/Bloom-top1-debug.apk`.

Local commit only — not pushed.

## Loop 2 — typography/density (user 2026-12-29: "fonts etc are big")

Honest answer: not yet top-1%. Audit (4 lanes) diagnosis: scale had no
quiet register — titleMedium/bodyLarge/labelLarge all 17sp, bodyLarge
used 175x, subtitles same size as titles, card padding 20 + margin 22
= 42dp text inset, every button tier 56dp, bottom bar ~92-97dp,
fixed-height chips clip at font_scale. Code-inferred, no device proof.

### Round 5 — central scale + component tokens
Type: display 44/36/32->40/32/28, headline 32/28/24->28/25/22,
title 20/17/15->18/16/14, body 17/16/14->16/15/13,
label 17/15/14->15/13/12 (Help label pinned labelLarge 15sp, 76x68 kept).
Spacing: margin 22->20, card padding 20->16, sectionTop 32->24,
siblingGap 12->8, row target 64->56, card radius 28->24.
Components: primary 56 kept (padding/icon trimmed), secondary 52,
outlined 48, listen 52, back/settings 48, listen-circle 48,
IconBadge 48->40, StatusPill padding trimmed, row subtitles
bodyLarge->bodyMedium, bottom bar vertical padding 12->8, tab min 60->56.
Fixed-height chips/buttons 48/52/56 -> heightIn(min=48) app-wide
(font_scale clip fix). Backup textScale clamp 3.0->1.45.
Critique 32->33/40, audit 14->14.5/20 (inferred).

### Round 6 — per-tab density (4 lanes + integration)
Today hero 264->232, holder 88->72, demotions; Baby title shortened,
stage aspect up/padding down; DayByDay hero 1.7, nav padding param;
Learn heroes 260/232->220/200, fruit 120->88, thumbs 72->64,
names badge removed name titleLarge/meaning bodyMedium;
Care clinic/thread tightened (trackers toward fold), Danger CallRow
subtitle full-width bodyMedium + shorter unsaved copy, subpage titles
32->25 (headlineMedium), rings/charts trimmed, kick/contraction
heightIn(96); Prepare ring 124->104, bag card-in-card removed,
delete/remove word-only trailing, meal meta merged 3->2 lines,
photo aspect 2.6. Critique 33->34/40, audit 14.5->15/20 (inferred).

### Round 7 — hierarchy polish + re-critique
Back 56->48, EmptyState 257->~185dp, wordmark trimmed, type-ladder
regression test. Re-critique: focal hierarchy now carried by size
ladder (32/28/25/18/16/15/13) not boldness alone; quiet chrome,
one focal point per hub. Critique 34->34/40, audit 15/20 — plateau
in code; further gains need device screenshots (above-fold, 1.45x,
TalkBack, Hindi matra) which remain the honest next step. Not
claiming top-1% on device until that verdict.
