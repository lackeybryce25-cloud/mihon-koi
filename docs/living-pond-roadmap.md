# Living pond roadmap

This is the plan for growing the living pond. It exists so each step is built once, in the right place, and nothing
has to be torn up later. It is a plan only. Nothing here is built until the phase before it has been tested on a phone.

Status: draft for review. Phase 0 (testing the current pond) comes first.

## 1. Where the pond stands today

What exists, so the plan starts from the code and not from memory.

| Piece | Where | What it does now |
| --- | --- | --- |
| Fish list | `domain/nemo/PondFish.kt` | `toPondSchool` turns library titles into at most 15 `PondFish`, most recently read first, with progress, new chapter and caught up flags and an egg |
| Easter eggs | `domain/nemo/PondEggs.kt` | `pondEggFor` picks an accessory and an aura from custom pairs, title words, the calendar and genres |
| Fish body | `presentation/theme/LibraryPond.kt`, `presentation/more/FishLogo.kt` | Every fish uses the same `FishLogo` shape, tinted with two cover colors |
| Accessories and auras | `presentation/theme/PondEggArt.kt` | `PondEggCanvas` draws them with paths in a fixed 120 by 80 space |
| Cover colors | `presentation/theme/PondColors.kt`, `domain/nemo/CoverPalette.kt` | A 32 by 32 sample per cover, kept in memory and in the `pondColors` setting (400 covers) |
| Movement | `LibraryPond.kt` | A slow shared drift, a turn at each end, and a saved home per fish |
| Saved homes | `pondPositions` setting | Strings of the form `id|x|y`, at most 300, not in backups |
| Feeding | `LibraryPond.kt` | A tap drops a pellet (at most 12) that sinks and vanishes, and every fish swells for a moment |
| Aquarium | `LibraryPond.kt` | The older koi for the other categories, with three random title labels |

What is missing, which this roadmap is about:
* Every fish has the same body, so the only variety is color and accessories.
* Feeding does nothing the fish can feel.
* Reading gives the pond nothing back.

## 2. Principles

1. Off by default and fail quietly. The pond may never stop a chapter from being read or saved.
2. Derive, don't store. Store only what cannot be worked out again: where a fish was dragged to, and the pellet count.
3. The same title always makes the same fish. Looks come from fixed rules and the manga id, never from a random pick.
4. Pure logic first. Anything that decides a look or a reward is a plain function that CI can test with no phone.
5. Drawing stays thin. The drawing code only draws what the data says, so device testing is spent on how it looks.
6. One small seam, no speculation. Build only the structure that variety needs. Anything for art waits for art.
7. Each phase ends in a pushed commit, a green CI run and a phone check before the next begins.

## 3. Decisions to lock before any building

These are the choices that cause rework when changed later. Each has a recommendation.

| Decision | Recommendation | Why |
| --- | --- | --- |
| What a fish look is seeded from | The manga id | Titles can be renamed, so a title seed would change the fish. Ids do not change. A restored backup can reassign ids, so fish may differ after a restore, and that is accepted |
| How the seed becomes numbers | One small fixed mixing function we own | `Random` and `hashCode` are not guaranteed to stay the same between versions, and a changed result would reshuffle every pond |
| Part ids | Dotted lowercase, such as `body.koi`, `tail.fan`, `pattern.speckles` | Ids end up in saved data and logs, so they are never renamed once shipped. A part can be retired but its id stays reserved |
| What is saved | Homes (existing) and the pellet count | Everything else is worked out again each time, so a rule change never needs a data fix |
| Format changes | A changed format gets a new setting key and the old key is read once and dropped | No version field to maintain, and an old build never misreads a new value |
| Fish cap | 15 fish stays the hard limit | The variety work must not raise the drawing cost per fish beyond a fixed budget (section 7) |
| Pellet hook | One place: the reader's chapter completion | Bulk marks and tracker syncs would otherwise hand out hundreds of pellets |
| Gating | Everything stays behind Living pond, off by default | A bug can only affect people who turned it on |

## 4. Target design, small on purpose

Three ideas, all plain data and plain functions.

Fish spec. A `PondSpec` describes one fish: species, body length, body fatness, tail style, fin size, pattern, eye
size, plus the accessory and aura that `PondEgg` already carries. It is produced by a pure function from the manga id
and the inputs the pond already has (progress, genres, calendar moment). It never touches Compose.

Parts and anchors. Each species defines named attachment points: head top, eye, mouth, back, tail root and belly.
Accessories and auras attach to those points, not to fixed numbers, so a new species works with every hat without any
change to the hats.

Color roles. Parts ask for a role (body, belly, fin, accent, pattern) and the pond fills the roles from the cover
palette. This is what `bodyColor` and `stripeColor` already do, widened to a few more roles.

A part catalog maps each part id to the code that draws it. Adding a species or a pattern is one new entry.

Deliberately not built now:
* A renderer interface for art files. Large scale art is unlikely, so this waits. The catalog ids are the seam: if art
  ever comes, the catalog entry is the only thing that changes.
* Downloadable or user made packs, a species picker setting, or any new setting beyond what a phase needs.

## 5. Phases

Sizes are rough: small is a few files, medium is a feature across several.

### Phase 0: test what exists (you, not code)

Goal: find out what is wrong before building on it.
* Check the pond layout, collapse, hiding on search and selection, drag, saved positions after closing the app, tap to
  open, feeding, the "+N more" tag, the glow on new chapters.
* Check cover colors on light, dark and gray covers.
* Check the aquarium, the widget and the offline companion.
* Send the log from Settings, Advanced, Dump crash logs.

Done when: the bugs found are fixed. Also note, as feel feedback and not bugs, anything that looks flat, busy or slow.

### Phase 1: foundation with identical looks (small to medium)

Goal: add the structure and change nothing you can see.
* Add `PondSpec`, the seeding function and the catalog, with one species (`body.koi`) that draws exactly what
  `FishLogo` draws now.
* Move the accessory and aura drawing behind anchors without changing how they look.
* Build cached drawing paths once per spec. Some paths in `PondEggArt.kt` appear to be rebuilt on every frame, and this
  is the moment to stop that.
* Add the debug log line for a part that is missing, so a problem shows in your log and not as a crash.

Tests: CI unit tests for seeding (same id gives the same spec, different ids differ, extreme ids do not fail), and a
check that the catalog has an entry for every id a spec can name.
Phone check: the pond looks the same as before, side by side with the Phase 0 build.
Done when: no visible change and green CI.
Risk: this touches working code. The identical look check is the safety net.

### Phase 2: fish variety (medium)

Goal: fish stop looking alike.
* Species, one at a time, each its own catalog entry: koi, goldfish, carp, pufferfish, angelfish, catfish. The final list
  is an open decision (section 8).
* Traits from the seed: length, fatness, tail style, fin size, eye size.
* Patterns drawn over the body in cover colors: patches, speckles, a head dot, stripes, a two tone split.
* Life stage from reading history: a small fry for a new title, an elder with long fins for a long running one.
* Genres may bias the species, but the seed always breaks ties, so a fish never changes between launches.

Tests: CI tests that a spec is stable, that every combination names real catalog entries, and that no trait leaves the
allowed range.
Phone check: a library of mixed titles looks varied but still readable, labels stay legible, no fish is clipped, and
the pond still feels smooth.
Done when: you like the look of at least three real libraries.
Risk: more drawing per fish. Keep to the budget in section 7, and add species one at a time so a slowdown can be traced.

### Phase 3: fish react to food (medium)

Goal: feeding feels like feeding.
* When a pellet is dropped, the one or two nearest fish swim to it, nibble it and show a short heart. The others stay.
* The movement is a temporary offset from the fish's home. It never writes a saved position.
* A drag always wins over a food chase, and a chase ends when the pellet is gone.
* No hunger, scores or limits.

Tests: CI tests for picking the nearest fish and for the offset math (ends back at zero).
Phone check: fish do not jump, do not fight a drag, and settle back where they were.
Done when: you can feed repeatedly without anything odd.
Risk: movement shares code with drag and saved homes. This is why it comes after variety and not before.

### Phase 4: pellets from reading (medium)

Goal: reading feeds the pond.
Draft rules, to be confirmed in section 8:
* One pellet each time a chapter is newly finished in the reader.
* Not in incognito mode. Not for bulk marks, marking from the chapter list, notifications, or tracker syncs.
* A chapter pays once. Re-reading it pays nothing.
* The balance is capped (draft: 10) and shows beside the pond. Enabling the pond starts you with a few (draft: 3).
* The balance is a single stored number that is not included in backups.

How it is hooked: the reader already has one place that runs when a chapter is completed,
`updateChapterProgressOnComplete` in `ReaderViewModel.kt`. Two facts about it matter for the design:
* It runs every time the last page is reached, including on a chapter that is already read, so the rule must know the
  chapter was unread before. The reader updates the read flag just before it, so the previous state has to be captured
  at that point, and this is the part to build with the most care.
* It runs inside the reader's save path. The pellet award must be wrapped so that any failure is caught and logged, and
  can never block saving progress.

Tests: CI tests for the award rule as a pure function (new chapter pays, re-read does not, incognito does not, cap
holds, never negative).
Phone check: read a chapter and see the count rise once, re-read it and see no change, mark a whole series read and see
no change, run a tracker sync and see no change, restart the app and see the count kept.
Done when: the count is right in all of those cases.
Risk: this is the only phase that touches reading. It is kept to one small guarded call.

### Phase 5: later and optional (not planned in detail)

Parked until the earlier phases are tested and settled:
* More themes with their own water, fish and easter eggs.
* The taste profile and recommendations.
* Release rhythm and the other pond information ideas.
* Real art files, if that ever happens.

## 6. Pellet and feeding decisions in one place

| Question | Draft answer |
| --- | --- |
| Do taps need a pellet? | Yes. Without that the reaction would feel free and the reward meaningless |
| Does an empty balance break the pond? | No. The tap does nothing visible, and the count shows zero |
| Where is the count shown? | A small number beside the water, also on the folded bar |
| What happens at the cap? | Pellets stop adding. No message |

## 7. Performance budget

The pond is read as light but has not been measured on a phone. Phase 1 adds the first measurements.
* At most 15 fish drawn at once.
* No new objects created per frame. Paths are built once per spec and reused.
* Animation is read only in the drawing step, as it is now.
* A phase that makes scrolling the library stutter on your phone does not ship until it is fixed.
* If needed later: pause animation when the app is in the background, and slow it for fish far from the center.

## 8. Open decisions for you

Each has a default so a phase can start without waiting.

1. Species list for Phase 2. Default: koi, goldfish, carp, pufferfish, angelfish, catfish.
2. Do genres influence species? Default: lightly, with the seed deciding ties.
3. Pellet cap and starting balance. Default: 10 and 3.
4. Do taps need a pellet? Default: yes (section 6).
5. Where the pellet count shows. Default: beside the water and on the folded bar.
6. Does the reaction apply to the aquarium too? Default: no, the aquarium stays decorative.

## 9. Risks and how they are covered

| Risk | Cover |
| --- | --- |
| Rebuilding working code breaks the pond | Phase 1 must look identical, checked side by side |
| Fish reshuffle after an update | Fixed seeding function we own, covered by CI tests |
| Rewards become farmable | One hook, newly finished chapters only, a cap, no bulk or sync |
| A pond bug affects reading | Guarded call that logs and moves on, plus the off by default setting |
| Slower library scrolling | The budget in section 7, with phone checks every phase |
| Saved data becomes unreadable | New key for a changed format, old key read once |
| Too much untested work at once | One phase at a time, each tested before the next |

## 10. Working rules for each phase

* One concern per commit, each compiling on its own.
* A phase's user visible changes get a plain words entry in `NEMO_CHANGELOG.md`.
* CI (compile, format check, unit tests) must be green. Behavior and look are only confirmed on a phone, and any
  logs are read from the Dump crash logs file.
* A phase that finds a bug in an earlier one stops and fixes it first.
