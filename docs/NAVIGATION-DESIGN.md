# Bloom navigation design

Run under Anthropic's frontend-design skill plus the unslop copy/layout
passes. Every tab, card, button and route was judged from the user's
point of view: what do I want, what happens when I tap, what value does
it add, is it required, is it in the best place?

## Design plan

**Subject.** A pregnant user, often one-handed, sometimes worried,
checking Bloom in the morning and at the clinic. **Audience.** English
and Hindi readers, many on shared family phones, low-end Android.
**Primary job.** Show at a glance how baby and body change today, and
the one thing to do next. Help must never be more than one tap away.

**Palette tokens** (existing theme, kept and justified — colour means
something or it is decoration):

| Token | Hex | Job |
|---|---|---|
| Ivory | `#FBF6EF` | Morning-light canvas, never pure white glare |
| Plum ink | `#35202E` | Text; plum, not black, so night theme is the same hue after dark |
| Rosewood | `#8E3B52` | The one action/selection colour |
| Sage | `#5F7161` | Done and calm-complete only |
| Gold | `#8A6A2F` | Current week and milestones only |
| Urgent red | `#A3262E` | Help only, identical in both themes so it is the same door at 3 a.m. |

**Type.** Playfair Display for the week number and headlines (the
clinic-card editorial voice), Plus Jakarta Sans for everything the
user acts on. Hindi falls back per-glyph to the platform Devanagari
face. Sentence case everywhere, no tracked uppercase, no italic
emphasis, numbers large and tabular where they are the point.

**Boldness in one place.** The arch-shaped baby image with the Bloom
ring around the real week number. Everything else — chrome, rows,
buttons — stays quiet so that moment carries the screen.

**Layout concept.** Four tabs are four user jobs, not feature buckets:
Today = glance and do, Learn = find an answer, Care = body and clinic,
Prepare = get ready for birth. One hero per tab, one primary action,
quiet rows below, help as a red action beside the tabs (not a fifth
tab, not a stacked banner). The bottom bar is present on subpages too,
so tabs and help never disappear; the owning tab stays selected.

```
TODAY                  LEARN                  CARE                   PREPARE
Week 24, day 3  Listen Search Bloom           Care        Settings   Prepare      Settings
[arch baby image]      [arch week image]      Next check-up          (ring) 12 of 30 ready
 ring   [Baby studio]  Read the week guide    date large             [next step button]
Size phrase            Week 24, size          care thread
Due date, days left    [See baby studio]      See the care plan
[Read week guide]      [Day by day][Guides]   [Pick doctor questions]
Kicks Contractions     [Food][Names]          Log today
Journal                FAQs / Care guides     [Kicks][Contractions]
Today card: action     Quick tips             [BP & sugar][Weight]
 Done / Later          Share card             Journal, Scans, Kegel,
Next check-up card     Today's focus          Bump, Symptoms rows
Food, partner rows     Weeks ribbon           Appointments
Tips, today's card     Topics (saved first)   Add record, summary
[Today Learn Care Prepare] [Help]   <- same bar on every screen
```

**Principles.** Words are signposting: name things by what the user
understands (Search Bloom, Pick doctor questions, Log today), a button
says exactly what happens and keeps that name through the flow. Image
first, words under. A card that is not tappable must not wear tappable
clothes; a tappable image must say where it goes. Duplicate doors on
the same screen are clutter; a shortcut on another tab is a favour.
State changes show their result in place (Done becomes a pill plus the
way back). Nothing working is deleted to look tidy — demote or move.

## Self-critique: generic defaults rejected

- **Warm cream + serif + terracotta** is the current generated-design
  tell. Bloom's ivory and Playfair stay because they come from the
  subject (morning light, clinic card) and the existing brand, but the
  accent is plum-rosewood with semantic sage/gold/red, not terracotta,
  and the signature is the ring around a real number, not a gradient.
- **SaaS-card kit** — eight identical tiles on Learn, eight on Care.
  Re-ranked: four weekly doors as tiles, the rest quiet rows; hierarchy
  by size and position, not one radius and shadow everywhere.
- **Stacked red help banner over the tabs** (~160dp of chrome, overshoot
  target above Today). Help is now a labelled red action in the same
  thumb row, on hubs and subpages alike.
- **Middle-dot meta strings** (`Notes · moods`, `Topics · 25`,
  `Hindi · English` button tails) — stripped to one fact or a comma
  where two real facts share a line.
- **ALL-CAPS eyebrows and arrow-appended buttons** — none introduced;
  section headers are sentence-case words, actions are verbs.
- **Two search boxes on Learn** and a privacy paragraph above the real
  one — one search door, directly under the title.
- **Invisible doors** — hero images that tap to different places on
  different tabs now carry a visible label naming the destination.
- **Fake doors** — tip cards that opened a list instead of the tip now
  read in place; the one "All" action is the door.

## What changed in this pass

1. **Bottom bar everywhere.** One row: four tabs plus a red Help action.
   Subpages keep it (owning tab selected, tapping it returns to that
   tab's root); it hides while the keyboard is open. On the help screen
   the red action becomes "Card" and opens the emergency card.
   Chrome drops from ~160dp to ~92dp; help is 1 tap from every screen.
2. **Back is trustworthy.** Stack survives process death; system back
   and the back row share one floor (subpage → its tab, tab → Today,
   Today exits); Kegel and Bump step back inside first; delete-all,
   stop-tracking, leave-demo and onboarding finish reset history.
3. **Deep links land sensibly.** Notification/widget intents are
   allowlisted (Today, Movement, Contractions, Appointments), seed the
   stack under the screen, repeat taps work, onboarding cannot be
   bypassed. Widget and daily notifications land on Today, appointment
   reminders on Appointments.
4. **Help never waits for a PIN.** The lock screen has Get help now;
   behind it are warning signs and calls only, no personal records.
   The lock re-arms after two minutes in the background.
5. **Hubs re-ranked** (detail in the tables): settings door on every
   tab, one primary per hub, duplicate doors removed, tiles tiered,
   state feedback in place, scroll position and hub state survive
   opening a subpage and coming back, tapping the current tab again
   scrolls to the top.

## Hub audit (element level)

Clicks are taps from the tab root. Verdicts: keep, merge, demote,
remove, move.

### Today

| Element | Intent → tap | Value | Verdict | Clicks |
|---|---|---|---|---|
| Header date, week/day headline, Listen, Settings | Orient, hear, settings | High | Keep; date alone, no meta string | 1 |
| Hero baby image + ring | See baby today | High | Keep; labelled Baby studio chip on the image | 1 |
| Size phrase, cm/g, lens chips | Delight comparison | Medium | Keep phrase; chips stay as the one playful toggle | 1 |
| Due line | Countdown | High | Keep | — |
| Read the week guide | Read this week | High | Demote to outlined; Done is the day's primary | 1 |
| Kicks / Contractions / Journal chips | Log now | High | Keep, genuinely equal | 1 |
| Today card Done / Later | Do today's one thing | High | Keep; answered state collapses to pill plus change action | 1 |
| Iron row Log/Taken | Log tablet | High | Keep, in place | 1 |
| This week task + Add | Add weekly task | Medium | Keep, in place | 1 |
| Next check-up card | Appointment, questions | High | Fix nesting: card opens care plan, questions is its own button below on Care; here two explicit buttons | 1 |
| Food today, partner task rows | Eat, delegate | Medium | Keep as Today shortcuts | 1 |
| Summary for doctor row | Show clinician | Low here | Move: Care owns it, removed from Today | 1→2 |
| This week's tips cards | Read a tip | Medium | Remove fake taps; read in place, All is the door | 1 |
| Today's card, offline line | Save/share, trust | Low/Medium | Keep at the tail, once | 1 |

### Learn

| Element | Intent → tap | Value | Verdict | Clicks |
|---|---|---|---|---|
| Title + Settings | Orient, settings | High | Add settings door (was Today-only) | 2→1 |
| Privacy paragraph | Reassurance | Low | Remove; stated once on Today and in Settings | — |
| Search Bloom | Find anything | High | Keep first under title; shorter placeholder | 1 |
| Week hero image + Read the week guide | Read this week | High | Merge duplicate doors; image labelled by the row under it | 1 |
| See baby studio | Visual exploration | Medium | Keep outlined | 1 |
| Day by day, Practical guides, Food, Baby names tiles | Weekly library doors | High | Keep as the four tiles, neutral tone | 1 |
| FAQs, Care guides, Quick tips | Answers, holds, tips | Medium | Demote to quiet rows; postpartum duplicates removed | 1 |
| Partner tile | Partner page | Low here | Move to Prepare, where birth readiness lives | 1→1 |
| Share this week's card | Share | Low | Keep quiet at tail | 1 |
| Today's focus | Daily focus | Medium | Keep, listen in place | 1 |
| Weeks ribbon + range chips | Jump to a week | High | Keep; chips say Weeks 4–13, not 1 · 4–13 | 2 |
| Topics + Show all | Read a topic | High | Keep; second search box removed, universal search covers topics | 1 |
| Topic rows | Read/hear topic | High | Declutter: summary only, Saved in brackets | 1 |

### Care

| Element | Intent → tap | Value | Verdict | Clicks |
|---|---|---|---|---|
| Title + Settings + week ring | Orient | High | Add settings door | 2→1 |
| Next check-up clinic card | When/where, care plan | High | Card tap opens care plan; vague Care plan primary removed | 1 |
| Pick doctor questions | Prepare questions | High | Keep as the one Questions door on the tab | 1 |
| Kicks, Contractions, BP & sugar, Weight tiles | Log today | High | Keep as core four, BP promoted | 1 |
| Journal, Scans, Kegel, Bump | Reflect, records, exercise, photos | Medium/Low | Demote to quiet rows | 1 |
| Symptoms and all trackers | Full tracker list | Medium | Keep quiet; symptoms named in the label | 1 |
| Appointments header, cards, add row | See/add appointments | High | Remove duplicate All action | 1 |
| Doctor questions row | Questions | — | Remove; duplicate of the button above | 1 |
| Add check-up record | Log visit vitals | High | Keep | 1 |
| Summary for doctor | Show clinician | Medium | Demote to quiet row; sole door now | 1 |
| Timeline | History | Low | Keep quiet at tail | 1 |

### Prepare

| Element | Intent → tap | Value | Verdict | Clicks |
|---|---|---|---|---|
| Title + Settings | Orient | High | Add settings door | 2→1 |
| Readiness ring + next step | Am I ready, do next thing | High | Keep; expand variants now scroll to the form | 1 |
| Birth plan card | Wishes | High | Keep; card is the button, count is the words | 1 |
| Hospital bag card | Pack | High | Keep | 1 |
| Emergency card row | Show hospital/blood/call | High | Promote above to-dos, quiet row | 1 |
| To-dos & shopping row | Weekly tasks, baby items | Medium | Demote to quiet row | 1 |
| Partner page row | What partner can do | Medium | Move here from Learn | 1 |
| Your journey row | Baby arrived, pause, change | Medium | Keep quiet | 1 |
| Getting there groups + fields | Hospital, who, transport | High | Keep accordion; next step scrolls here | 1 |
| Phone numbers + call rows | Call in place | High | Keep; call is the action | 1 |
| Offline line | Reassurance | Low | Keep once at the foot | — |

Paused/loss fencing is unchanged: journal, recovery help and journey
options first, pregnancy content only behind Show everything.

## Route audit (all 46)

Owner = tab the bottom bar highlights and back falls back to.

| Route | User intent | Action on tap | Value | Verdict / better place | Clicks |
|---|---|---|---|---|---|
| OnboardingLanguage | Choose language | Pick, continue | Required | Keep, first step | — |
| OnboardingDate | Set due date | Pick method/date | Required | Keep | — |
| OnboardingConsent | Understand privacy | Agree | Required | Keep | — |
| OnboardingNotify | Reminders on/off | Choose | Medium | Keep, skippable | — |
| Today | Glance, do today | Hub | Core | Keep, first tab | 0 |
| Learn | Find an answer | Hub | Core | Keep, second tab | 1 |
| Care | Body and clinic | Hub | Core | Keep, third tab | 1 |
| Prepare | Get ready for birth | Hub | Core | Keep, fourth tab | 1 |
| WeekGuide | Read this week | Sections, listen | High | Keep under Learn; Today shortcut stays | 1 |
| TopicDetail | Read one topic | Body, listen, save | High | Keep under Learn | 2 |
| BabyStudio | See baby, belly, size | Modes, POIs | High | Keep under Learn; labelled hero chip on Today | 1 |
| DayByDay | Day-by-day guide | 294 days | High | Keep tile on Learn | 2 |
| PracticalGuides | Practical answers | 51 guides | High | Keep tile on Learn | 2 |
| FaqHub | Quick answers | 36 FAQs | Medium | Demote to quiet row on Learn | 2 |
| QuickTips | This week's tips | Tip list | Medium | Demote to quiet row; Today cards read in place | 2 |
| IllustratedGuides | Labour/feeding holds | Numbered steps, image | Medium | Demote to quiet row (Care guides) | 2 |
| BabyNames | Choose a name | Search, save, share | High | Keep tile on Learn | 2 |
| MealPlans | Eat well today | Recipes, plan, list | High | Keep tile on Learn; Today shortcut stays | 1 |
| RecipeDetail | Cook one recipe | Steps | High | Keep under Learn | 2 |
| UniversalSearch | Find anything | Search all corpora | High | Keep top of Learn; covers topics | 2 |
| ShareWeek | Share week card | Preview, share | Low | Demote; quiet row on Learn | 2 |
| AncPlanner | Care plan | Schedule, prep | High | Keep under Care; clinic card opens it | 2 |
| Appointments | See/add appointments | List, add | High | Keep under Care; reminder deep link lands here | 2 |
| VisitForm | Add check-up record | Vitals form | High | Keep under Care | 2 |
| Questions | Doctor questions | Pick, add, answer | High | Keep; one door per hub | 1–2 |
| DoctorSummary | Show clinician | Summary, share | Medium | Keep under Care only | 2 |
| Trackers | All trackers, symptoms | Index | Medium | Demote; named Symptoms and all trackers | 2 |
| Movement | Count kicks | Counter | High | Keep core tile; notification deep link | 1 |
| Contractions | Time contractions | Timer | High | Keep core tile; notification deep link | 1 |
| HealthLogs | BP and sugar | Log, history | High | Promote to core tile | 2→1 scroll |
| Weight | Weight chart | Log, chart | Medium | Keep core tile | 2 |
| Kegel | Pelvic floor | Player, levels | Low | Demote to quiet row | 2 |
| Bump | Bump photos | Gallery, crop | Low | Demote to quiet row | 2 |
| Journal | Notes and mood | Write, read | Medium | Quiet row on Care; Today chip stays | 1 |
| Ultrasound | Scan records | Records | Medium | Demote to quiet row (Scans) | 2 |
| SymptomLog | Log symptoms | Form | Medium | Keep via Symptoms row; named in label | 3 |
| Timeline | Journey history | Milestones | Low | Keep quiet at Care tail | 2 |
| BirthPlan | Birth wishes | Choose, share | High | Keep card on Prepare | 2 |
| HospitalBag | Pack the bag | Checklists | High | Keep card on Prepare | 2 |
| Lists | To-dos and shopping | Lists | Medium | Demote to quiet row | 2 |
| EmergencyCard | Show in emergency | Card, call rows | High | Promote row on Prepare; Danger links here | 2 |
| Partner | Partner's job | Tasks, summary | Medium | Move Learn → Prepare | 2 |
| Lifecycle | Baby arrived, pause, change | Stage options | Medium | Keep quiet row on Prepare | 2 |
| Danger | Get help now | Calls, warning signs | Critical | Keep; red Help action on every screen, lock screen included | 1 |
| Settings | Language, privacy, data | Toggles, export | Medium | Keep; door on every hub header | 1 |
| AboutDisclaimer | About and limits | Read | Low | Keep inside Settings | 2 |

## Unverified on device

Bottom bar over subpage content and keyboard behaviour, scroll
restoration after process death, repeat counter-notification tap,
lock-screen help flow, 200% text in the bottom bar (labels are one
line; Hindi labels are short), dark theme help contrast, TalkBack
order of the bottom bar. No screenshot rendering path exists in this
project, so the four hubs and one subpage need device eyes.
