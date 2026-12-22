# Mihon Koi roadmap: the one route

Written December 18, 2026, updated December 21. This is the order we follow. The details of each step live in the two
plans it points to, so nothing is repeated here:

* docs/living-pond-roadmap.md for the pond (Phases 7b, 7c, 7d, 8, 8b, 2b, 9, 10).
* docs/discover-roadmap.md for Discover (D0 to D7).

If this file and a detailed plan disagree on order, this file wins. If they disagree on what a step does, the detailed
plan wins.

## 1. Where we are

Steps 1 to 11 are built. Still to try on a device: the backup source during a real outage, moving decorations, the
visitor reaction and Check my sources. The fork is 5 commits behind upstream.

Built outside the numbered steps: a backup source for a title, which chapters are read from when its own source fails.
It covers chapters already in the list. Also adding a manga to the library from Discover, to Planning or Reading.

Built from the review of what the app has too much and too little of: shorter Nemo settings, adding to Reading from
Discover in one tap, a score prompt when a title is finished and an export of finished titles.

Being thought over: syncing the phone and the tablet. Suggested and not decided: a notice when a whole source is down,
a recap for titles left for months, a random pick from Planning that knows your taste, faster episode alerts and an
optimized build.

## 2. The route

One release per step. Each release goes through CI (build, format check, unit tests) before it reaches
`nemo-features`. Pond and Discover steps alternate, so neither waits long and each build gets a fresh kind of test.

| # | Step | Detail in | Needs from you first |
| --- | --- | --- | --- |
| 1 | Done (v0.21.3-8496): Pond size: Compact, Half, Full, and the 3, 5, 6 decoration cap | pond 7b | Arrow or pull-up handle for Full |
| 2 | Done (v0.21.3-8496): Anime episode scroll wheel | next section | Nothing |
| 3 | Done (v0.21.3-8496): Discover groundwork, already-have markers, not interested list | discover D0, D1, D2 | Markers and hidden titles decisions |
| 4 | Done (v0.21.3-8496): More decoration options | pond 7d | More decorations, more control, or both |
| 5 | Done (v0.21.3-8499) (chips, not stacked rows): Discover shelves you control | discover D3 | Default shelves |
| 6 | Done (v0.21.3-8499): Visitors: turtle, jellyfish, golden koi | pond 8 | Nothing, defaults stand |
| 7 | Done (v0.21.3-8500, no tag filter): Discover filters and sort | discover D4 | Nothing |
| 8 | Done (each copy moves on its own): Hold and drag decorations | pond 7c | Nothing |
| 9 | Done (all sources turned on in Browse): Can I read it here | discover D5 | Nothing |
| 10 | Done (v0.21.3-8505, New picks and a 3 hour cache after that): Because you read and watched | discover D6 | Nothing |
| 11 | Done: Hatchery, eggs in the cover's colors for manga added to Reading from Discover | discover D7 | Nothing |
| 12 | Done, and more callbacks can follow: Eye styles, body patterns, quirks and six new species | pond 2b | Your reading list for callbacks (decision 16) |
| 13 | The pond on the home screen, still picture first | pond 8b | Replace the text rows or keep a strip |
| 14 | Optional moving widget (flipbook) | pond 8b | Whether you want it after seeing 13 |
| 15 | New themes, space first | pond 10 | Decisions 17 and 18 |

Phase 9 (taste profile, more themes, real art files and the idea bank) stays parked. Anything from it moves into the
route only when you pick it.

### Keeping it small

A new feature fits in a screen that is already there, works without a new setting, and helps with reading or picking
something. Pond extras are built when asked for.

### When to switch models

Judged by the work when it starts, not by a label set in advance. If the chat is on a lighter model than Opus, the
routine parts are built first, and then you are told once, with the reason, before any work that:

* changes what is saved: the database, backups, restore or the pond's saved state;
* writes to AniList, or changes how the library and AniList are matched;
* touches how chapters load, signing or updating the app, or merges upstream;
* starts a new part of the app, such as the pond on the home screen or a new kind of theme;
* fixes a bug that a first fix did not solve.

You decide. If you stay on the lighter model, the work goes ahead and gets a second review before release.

### Why this order

* Pond size first, because the decoration cap you chose waits on it, and it is the one remaining open piece of the
  decorations work.
* The wheel is tiny and independent, so it ships early and gives a quick test.
* Discover markers and hidden titles come before everything else in Discover, because shelves, filters, source checks
  and eggs all show them.
* More decorations come before dragging them, so the set is final when the move feature is built.
* Dragging (step 8) comes after visitors, so the pond's touch handling is changed only once, with every moving
  thing already in it.
* Eggs (step 11) come after markers, the Planning handling and the source check, since they depend on all three.
* The widget and the new themes reuse the pond's parts, so they come last, once those are settled.

Also done: the decoration layout on wide ponds varies between stretches (sizes, offsets, flips
and some single decorations left out), so Lush density no longer looks copied. Dragging stores only
your moves on top of that generated layout.

## 3. Upstream and housekeeping

* Check how far behind upstream the fork is at the start of every step. Merge when it is about 25 commits behind, when
  a security or tracker fix lands that matters to you, or right before step 9, since it touches sources. Each merge is
  its own release, checked by CI first, with a database test whenever upstream adds a migration.
* Bug fixes from your use always go first. A fix is its own small release and does not move the route.
* Parked: the release signed build with a fixed key. The `ci-check` and `two-way-tracker-sync` branches on GitHub are
  yours to delete.
* Each release ends with a short test checklist split by phone and tablet, and a note on what was and was not checked
  on a device.

## 4. The anime episode scroll wheel (step 2)

Goal: set the episode progress of a show with a scroll wheel, the same as the manga tracking sheet.
* Today the episodes row in a show's tracking sheet opens a typed number dialog (`EpisodesDialog` in
  `AnimeDetailScreen.kt`). It becomes a wheel.
* The manga tracking sheet already has one, `WheelNumberPicker` in `TrackInfoDialogSelector.kt`, which the anime one
  reuses so the two feel the same.
* The wheel runs from 0 to the show's episode count. When AniList does not know the count, it runs to the current
  progress plus a margin, and a small Type it button still allows any number.
* Confirming saves as today, so a completed count still marks the entry Completed under the current rules.

Tests: CI tests for the wheel range with and without an episode count, and that the saved value is the one picked.
Phone check: set a show to a middle value, the last episode and zero, and open a show with an unknown count.
Done when: the wheel matches the manga one and no value outside the range can be saved.
Risk: low.

## 5. Decisions still open, in the order they are needed

1. Step 1: does Full use the fold-away arrow or a pull-up handle? Default: the same arrow.
2. Step 1: one size for the Reading pond and aquariums, or separate? Default: one.
3. Step 3: does In library mean only the app's library, and does hiding a title also keep it out of Because you read?
   Default: yes to both.
4. Step 4: more decorations, more control, or both? Default: both, new decorations first.
5. Step 5: which shelves are on by default? Default: all six.
6. Step 8, settled: every drawing moves on its own. The layout already differs between stretches, and tying copies
   together would keep each one inside its own third of a tablet's pond.
7. Step 9, settled: every source turned on in Browse, so turning one off there skips it.
8. Step 11, settled: only titles added from Discover, and only to Reading. Planning gets no eggs.
9. Step 13: does the widget pond replace the text rows or keep a thin strip? Default: a thin strip.
10. Discover as a whole: should it also hold your Planning list? Asked, not answered.

Defaults stand if you do not answer, so a step can start without waiting.
