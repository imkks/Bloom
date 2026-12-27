# Bloom content architecture — visual first, words second

Direction: Bloom shows a pregnant user at a glance how baby and body change
today and what to do next. Calm, exact, warm. Morning light, fruit in hand,
clinic card, home kitchen. Image first, words under. Signature: the Bloom
ring around the real week/day number.

People read less. Every button, card, feature and paragraph must answer:
why is it here, what value does it add, how many taps to the information?
Duplicate doors to the same room get merged or demoted. Nothing working is
deleted to look tidy.

## Structure (4 hubs, one hero each)

- **Today** — the glance. Today's baby image large in place, ring with the
  real week, size phrase + cm/g under the image, one primary action
  (Week guide). Direct actions in place: rhythm check-off, iron log, weekly
  task add, food today, doctor questions from the appointment card.
  Chips are top tasks only: Kicks, Contractions, Journal.
- **Learn** — find an answer fast. Search first, this-week image hero,
  numbered tiles (294 days, 51 guides, 36 answers, 12,498 names), topics
  progressive (saved + 6, expand in place).
- **Care** — clinic card hero: next check-up date large, care thread,
  Care plan + Doctor questions. Tracker tiles show last real values.
- **Prepare** — readiness ring + one next-step button that acts. Birth plan
  and hospital bag cards are the buttons; counts are the words. Forms
  collapse by group; phone numbers are call-in-place rows.

Life-stage fencing: paused/loss hubs show journal, recovery/urgent help and
journey options first; pregnancy content returns only via a user-paced
"Show everything". Postpartum Learn drops the week hero.

## Content shape (what a content item should be)

Image first, then: short title → 1 lead line (what/why) → ≤6 short bullets
(do / avoid / watch) → 1 red-flag line where relevant. A to-do is one action,
≤6 words. Guides are reference: ≤12 bullets. No filler intros, no hype, no
reassurance that delays care, no dosage/threshold self-management, no
fetal-sex determination or sex-selection content (PCPNDT, India).
`ContentSafetyTest` gates the banned phrase classes; any future corpus
import lands in this shape directly instead of paragraph essays.

Counts in copy are computed from content or verified against source
(76 doctor questions, 12,498 names, 51 guides, 36 FAQs, 294 days) — never
rounded up for marketing.

## Media

Core illustrations are bundled. The CDN tier (day/belly/guide/meal/baby-size
images) downloads once from Cloudflare R2 when shown in place — hero images
and card thumbnails, so information needs fewer taps — then works from the
on-device cache. Records never leave the phone; the honest line in-app is:
"Your records stay on this phone. Illustrations download once, then work
offline." (Hindi pair everywhere it appears.)

Known gaps: JSON corpora (daily/guides/meals/week text) are English-only in
Hindi mode; prefetch-ahead and cache hardening are not in this pass;
clinical review of imported content is still required before release.
