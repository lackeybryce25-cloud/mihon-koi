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
2. Derive, don't store. Store only what cannot be worked out again: where a fish was dragged to, and the pellet balance with its daily claim marker. Looks, life stages and rewards that depend on reading history are worked out from data the app already keeps.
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
| What is saved | Homes (existing), the pellet balance, and the day and number of pellets already claimed | Everything else is worked out again each time, so a rule change never needs a data fix. If per fish memory is ever wanted (happiness, a nickname), that is the one thing that would need saving, and it waits until then |
| Format changes | A changed format gets a new setting key and the old key is read once and dropped | No version field to maintain, and an old build never misreads a new value |
| Fish cap | 15 fish stays the hard limit | The variety work must not raise the drawing cost per fish beyond a fixed budget (section 7) |
| Pellet source | The reading history the app already keeps, read when the pond opens. No change to the reader | History is written only by the reader, so bulk marks and tracker syncs never count, and a failure can only mean no pellets, never a lost chapter |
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
* Leave `FishLogo` itself unchanged. It is also drawn on the More screen, in About and at start up, so the pond gets
  its own body drawing and no other screen can regress.
* Load the reading history summary once and share it, instead of reading every history row each time the pond appears
  (section 11, finding 1).
* Drop saved homes for titles no longer in the library, so the 300 limit cannot fill with dead entries and block new
  ones (finding 3).
* Re-read the clock when the app resumes, so night and holiday looks and the pellet day do not go stale (finding 4).
* Make every fish tap area at least 48 dp and give each fish a spoken description (finding 5).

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
* Which fish is nearest is worked out from the same home and drift math the drawing uses, as a plain function of time.
  That needs no per frame state, so the pond keeps reading animation only in the drawing step.
* A drag always wins over a food chase, and a chase ends when the pellet is gone.
* No hunger, scores or limits.

Tests: CI tests for picking the nearest fish and for the offset math (ends back at zero).
Phone check: fish do not jump, do not fight a drag, and settle back where they were.
Done when: you can feed repeatedly without anything odd.
Risk: movement shares code with drag and saved homes. This is why it comes after variety and not before.

### Phase 4: pellets from reading (medium)

Goal: reading feeds the pond, without touching the reader.

How it works: when the pond opens, it counts the distinct chapters with a reading history entry today, the same data
the streak already reads. Any not yet claimed today turn into pellets.
* The app keeps one history row per chapter, and only the reader writes it. Bulk marking, marking from the chapter
  list and tracker syncs never create one, so none of them pay.
* A chapter can pay once per day, because it has one row. Re-reading the same chapter again that day pays nothing more.
* Two small stored values track the claim: the day, and how many pellets were already given for it. A new day resets
  the count.
* The balance is capped (draft: 10) and shows beside the pond. Enabling the pond starts you with a few (draft: 3).
* The balance is a single stored number that is not included in backups.
* If the history cannot be read, the pond simply gives no pellets and logs one line.
* Today's count comes from a lean query (distinct chapters read since local midnight), not from loading every history
  row, and it runs once per day change or app resume, not on every swipe between categories.

Known limits, accepted:
* History records a chapter when you open it, not strictly when you finish it, so a chapter you only started today
  can pay. The cap keeps this harmless.
* Clearing your history lowers today's count. Pellets already claimed stay.
* Pellets appear when the pond is next shown, not the instant a chapter ends. That is also when you can use them.
* The day changes at local midnight.

Rejected alternative: awarding in the reader's chapter completion code (`updateChapterProgressOnComplete` in
`ReaderViewModel.kt`). That code runs every time the last page is reached, including on chapters already read, and it
sits inside the path that saves progress. It would be more exact but touches the one area that must never break, so it
is kept only as a fallback if the history approach proves too loose.

Simpler fallback if even this is too much: a flat allowance of one pellet per day, with no link to reading.

Tests: CI tests for the claim rule as a pure function (count today, already claimed, new day, cap, never negative,
unreadable history).
Phone check: read a chapter, open the pond and see one new pellet, open it again and see no change, mark a whole series
read and see no change, run a tracker sync and see no change, restart the app and see the balance kept.
Done when: the count is right in all of those cases.
Risk: low. Nothing in the reading or saving path changes.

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
3. Pellet cap and starting balance. Default: 10 and 3. The source is decided: reading history, one pellet per chapter. The flat daily pellet stays only as a fallback.
4. Do taps need a pellet? Default: yes (section 6).
5. Where the pellet count shows. Default: beside the water and on the folded bar.
6. Does the reaction apply to the aquarium too? Default: no, the aquarium stays decorative.
7. Should some fish be pinned so they stay in the pond whatever you read? Default: not yet, revisit after Phase 0.

## 9. Risks and how they are covered

| Risk | Cover |
| --- | --- |
| Rebuilding working code breaks the pond | Phase 1 must look identical, checked side by side |
| Fish reshuffle after an update | Fixed seeding function we own, covered by CI tests |
| Rewards become farmable | History only (reader written), once per chapter per day, a cap, no bulk or sync |
| A pond bug affects reading | The pond never writes to reading data, and it is off by default |
| Slower library scrolling | The budget in section 7, with phone checks every phase |
| Saved data becomes unreadable | New key for a changed format, old key read once |
| Too much untested work at once | One phase at a time, each tested before the next |

## 10. Working rules for each phase

* One concern per commit, each compiling on its own.
* A phase's user visible changes get a plain words entry in `NEMO_CHANGELOG.md`.
* CI (compile, format check, unit tests) must be green. Behavior and look are only confirmed on a phone, and any
  logs are read from the Dump crash logs file.
* A phase that finds a bug in an earlier one stops and fixes it first.

## 11. Review findings

A second pass over the plan and the current code, with what each finding changes. Findings 1, 3, 4 and 5 are gaps in
the code as it stands. Finding 2 is a design question. The rest are gaps in this plan.

1. History is read in full every time. `LivingPond` loads every history row with its manga, chapter and cover details
   to work out the streak, each time the pond is composed, which includes every swipe between categories. On a long
   history this is wasteful, and the pellet phase would add a second reader of the same data. Fix: one shared summary
   loaded once and refreshed on app resume, with a lean query for today's chapters (Phase 1 and Phase 4).
2. Held fish are the 15 most recently read. As you read, a fish you placed carefully can drop out of the pond when
   another title overtakes it, and a different fish appears. Decision needed (section 8): should some fish be pinned.
3. Saved homes are capped at 300 but never pruned. After enough titles have rotated through, new drags could stop
   saving. Fix: prune homes for titles that left the library (Phase 1).
4. The clock is read once. Night and holiday looks, and later the pellet day, can stay wrong while the library stays
   open across midnight. Fix: refresh on resume (Phase 1).
5. Tap areas are small. The smallest fish is 28 dp wide, under the usual 48 dp touch size, and fish have no spoken
   description for screen readers. Fix in Phase 1. A reduce motion check also belongs here: if the phone's animations
   are turned off, the pond should show still fish and still work.
6. `FishLogo` is shared. Changing it for the pond would change other screens. Fix: leave it alone (Phase 1).
7. Variety is hard to get right without seeing it. Species and patterns drawn in code are easy to get ugly, and the
   phone is the only place they can currently be seen. Mitigation: before porting each new shape to the app, draw it as
   an image sheet from the same numbers and look at it, so most mistakes die before they reach your phone.
8. Costumes versus identity. Same title, same fish should mean the species, build and pattern. Holiday hats, night caps
   and the growth with progress are meant to change over time. The plan treats identity, state and costume as three
   separate layers so a rule change in one cannot reshuffle the others.
9. Accessory colors are fixed. A red Santa hat on a red fish, or a sky colored cap on a blue cover, can vanish. Fix when
   accessories move behind anchors: give each accessory an outline or a contrast choice against the body color.
10. A first run with zero pellets can look broken. Taps do nothing. Fix: the starting balance, and a small hint the
    first time.
11. An empty Reading category. The pond for a library with nothing in Reading is untested. Check in Phase 0.
12. Phase size. Phase 2 (several species and patterns) is the largest. It should ship species one at a time, each with
    its own phone check.

What the review did not find: a reason to change the phase order, the pellet design, or the part ids and seeding choices
in section 3.

## 12. Idea bank (parked, not planned)

Nothing here is scheduled. These are candidates for after Phase 4, grouped by what they add.

Touch and play
* Tap a fish for a small card (progress, next chapter, a Continue button) with long press to open, instead of opening
  at once.
* Pet a fish for a wiggle. Tap the empty water for a ripple.
* A light or lure you drag that fish follow.
* Tilt the phone to make a gentle current, shake for scattered food.
* Haptics on feeding and on a fish eating.

Life in the pond
* A new title is born as a fry when you add it, and grows as you read.
* Finishing a series sends the fish to the Completed aquarium, with a short farewell animation.
* Shy fish hide, bold fish lead, a fish that is well past due rises to the surface.
* Fish from the same franchise or author school together.
* Titles untouched for a long time hibernate, resting low and dimmer.
* Fish brightness or a happy face from your tracker score.
* A feeding frenzy when several pellets are spent in a row.

Surroundings
* Day and night from your real clock, weather, seasons.
* Plants and rocks that grow with your total chapters, decorations unlocked by milestones.
* Visitors: a turtle on weekends, a jellyfish at night, a rare golden koi once a month.

Collecting and goals
* A collection book of species, with new ones unlocked by the genres you read.
* A weekly reading goal shown as the pond filling or brightening.
* A pond level from lifetime chapters, with a title for each level.

Sharing and surfaces
* A photo mode with a frame, and a shareable pond card.
* A small pond on the home screen widget.
* Sound and ambient audio, off by default.

Each of these must still obey the principles in section 2, and each starts with a short entry in this document before
any code.
