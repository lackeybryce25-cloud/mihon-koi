# Living pond roadmap

This is the plan for growing the living pond. It exists so each step is built once, in the right place, and nothing
has to be torn up later. It is a plan only. Nothing here is built until the phase before it has been tested on a phone.

Status: draft for review. Phase 0 (testing the current pond) comes first.

The order in which pond and Discover steps are built is set in docs/mihon-koi-roadmap.md.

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
2. Derive, don't store. Store only what cannot be worked out again: where a fish was dragged to, the pellet balance with its daily claim marker, and the highest pond level reached. Looks, life stages and rewards that depend on reading history are worked out from data the app already keeps.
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
| What is saved | Homes (existing), the pellet balance, the day and number of pellets already claimed, and the highest pond level reached | Everything else is worked out again each time, so a rule change never needs a data fix. If per fish memory is ever wanted (happiness, a nickname), that is the one thing that would need saving, and it waits until then |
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
* A species picker setting, or any new setting beyond what a phase needs.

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

What was built, and where it differs from the list above
* Built: `PondSpec` and the seed (`domain/nemo/PondSpec.kt`), the catalog and the pond's own koi drawing
  (`presentation/theme/PondCatalog.kt`, `PondFishBody.kt`), anchored and cached easter egg drawing (`PondEggArt.kt`),
  the history read once per visit and again on resume, the clock refreshed on resume, stale saved places dropped, and
  fish read out to screen readers with a way to open them.
* Four anchors exist (head top, eye, back, tail root), not six. Mouth and belly have nothing attached yet, and they
  are added with the first species or accessory that needs them.
* The 48 dp tap area needed no code. Compose already widens the touch area of anything that takes touches to 48 dp, so
  finding 5 was only half right. The spoken description was the real gap.
* The reduce motion check from finding 5 is not built. It is left for a later phase.
* The history is still read in full, just far less often. The lean query waits for Phase 4, where the pellets need it.
* A missing species falls back to the koi and writes a debug line in the log.
* Still to check on a phone: that the pond looks the same as it did before this phase.

### Phase 2: fish variety (medium)

Goal: fish stop looking alike.
* Species, one at a time, each its own catalog entry, in the batches listed in section 13. Batch 1 is koi, goldfish,
  pufferfish, angelfish, clownfish and betta. Later batches only start once the earlier one looks right on your phone.
* Koi and goldfish get real sub types as patterns and traits, not new silhouettes (section 13).
* Traits from the seed: length, fatness, tail style, fin size, eye size.
* Patterns drawn over the body in cover colors: patches, speckles, a head dot, stripes, a two tone split.
* Life stage, derived each time from reading progress: a baby fish (a small fry with a large head and short fins) for a
  title you have barely started, an adult for most, and an elder with long fins for a long running series you are far
  into. Size already grows with progress, so a baby fish visibly grows as you read. Draft thresholds are in section 8.
* A new fish gets a short pop of bubbles the first time it appears while the pond is open. This is remembered only for
  the current session, so nothing extra is saved and nothing plays at app start.
* Genres may bias the species, but the seed always breaks ties, so a fish never changes between launches.

Tests: CI tests that a spec is stable, that every combination names real catalog entries, and that no trait leaves the
allowed range.
Phone check: a library of mixed titles looks varied but still readable, labels stay legible, no fish is clipped, and
the pond still feels smooth.
Done when: you like the look of at least three real libraries.
Risk: more drawing per fish. Keep to the budget in section 7, and add species one at a time so a slowdown can be traced.

What was built in Phase 2
* Species batch 1, picked so a species added later only takes the titles it scores best on (rendezvous hashing).
  Existing fish keep their species.
* Each species is a body, a tail and fins. Tails come in fork, fan, round and veil, each species with the ones that
  suit it. Traits: length, fatness, eye size, tail length and fin size. A fish that would leave its box is shrunk to
  fit.
* Patterns: patches, speckles, head dot, split, bands, saddle and belly. Plain fish are about one in twenty. Clownfish
  and angelfish keep their bands and only get patterns that don't fight them.
* Stages: baby under 15 percent read, elder over 85 percent of a series of 100 or more chapters. Babies are stubby
  with a big eye, elders longer with longer fins, whiskers and a silver tail. A caught up title has a gold tail and
  fins on every species.
* Decided against for now: genre lean (it would reshuffle fish later) and the bubble pop for new fish.
* Koi and goldfish sub types with their own head shapes (oranda, ryukin) still wait. Kohaku and tancho exist as the
  patches and head dot patterns.

### Phase 2b: manga and anime callbacks (small per batch, repeated)

Goal: every fish feels like its title, through small recognizable nods.
* The callback catalog in section 14 is built in batches of about ten. Each batch is one commit with its tests.
* Callbacks add an item, an aura, a pattern, an eye style or a small quirk. Most leave the species
  alone, so the silhouette stays the fish's own. A few titles have a fish of their own (batch 6).
* A callback gallery in Settings, Library pond shows every callback on a sample fish with its name. It is how you
  check a batch without owning every title, and later it can double as the list of things to discover.
* Before a batch goes to your phone, its new shapes are drawn as an image sheet and checked by eye (section 11,
  finding 7).

Tests: CI tests that every catalog entry names real parts, that no word belongs to two entries, that matching is by
whole words, and that every fish still gets at most one item, one aura, one pattern, one eye style and one quirk.
Phone check: open the gallery, scan each entry, then confirm two or three real titles from your library match.
Done when: a batch looks right in the gallery and on real titles, and the pond stays smooth.
Risk: low for logic, medium for how many small drawings must look good. Batches stay small for that reason.


What was built in Phase 2b, batch 1
* Callbacks for the titles in the Reading category first, then a few from Planning and the top scored: One Piece, MAD,
  VERSUS, Centuria, Plinivs, The Skeleton Soldier Failed to Defend the Dungeon, The Greatest Estate Developer, The Color
  of the End, Slam Dunk, Eyeshield 21, Berserk, Vagabond, Dorohedoro, Mushishi, Gantz, Golden Kamuy, Land of the
  Lustrous, Chainsaw Man and Death Note. Only items and auras so far, built on the existing egg system: 13 new items
  and 3 new auras, and a title's own nod wins over the general words.
* Batch 2: Ranking of Kings, Fool Night, Ghost in the Shell, Frieren, Gachiakuta, Lord of Mysteries, DanDaDan, To Be
  Hero X and Zom 100, from the titles the user reads and watches, using only the existing items and auras. The nods
  for Fool Night, Gachiakuta, To Be Hero X and Zom 100 are guesses at what suits the title, and a custom egg can
  replace any of them.
* Batch 3: Jujutsu Kaisen, The Darwin Incident, Hellper, Apocalypse Hotel, Clevatess, Lazarus, Porco Rosso and
  Kaguya, from the user's scored lists, using only existing items and auras. The choices are guesses at what suits
  each title, and a custom egg can replace any of them.
* The gallery: Settings, Library pond, Pond nods lists every built in nod on a sample fish with the parts it uses.
  It reads the same list the matching uses, so a new nod appears in it with no extra work.
* Batch 4: Ergo Proxy, A Witch's Life in Mongol, Blood Wing Hunter, Drifting Dragons, Fire Punch, Monster, The Bugle
  Call and Sekiro, and a quirk for Gantz. It adds six items, three auras, three eye styles and five quirks. Monster
  only matches as the whole title, since the word is in many others.
* Batch 5: Goodbye, Eri (phone, explosion) and Look Back (pencil, panel strips, looks back).
* Batch 6: every item and aura redrawn with shading and one dark outline (`PondItemArt.kt`), the older nods brought
  closer to their stories, and 42 new nods: the titles in Completed that had none, all of Naoki Urasawa's works, and
  twelve well known titles. It adds 27 quirks (`PondQuirkArt.kt`) and eleven species only a nod gives
  (`PondSpecialFish.kt`). Those are kept out of the list titles pick from, so no other fish changed. Titles that are
  one common word, such as Akira and Pluto, only match as the whole title.
* Batch 7: a species, an item and a quirk of their own for the seven titles in Reading: Gon (new), Centuria, MAD, One
  Piece, Plinivs, The Color of the End and VERSUS. MAD and VERSUS now only match as the whole title, since they change
  the species. Alien Headbutt lost the flash in front of its face.
* Nod packs: nods, fish and items can also come from a file, described in [nod-packs.md](./nod-packs.md), so a batch
  that needs no new quirk doesn't need an update. This replaces the earlier choice not to have packs.
* Quirks run on a slow timer, one fish at a time, and never on a tap, because a tap opens the title. Resting fish and
  Glow's faces have none.
* Six new species: shark, anglerfish, lionfish, swordfish, arowana and axolotl, with two new tails (crescent and
  paddle) and two new patterns (scales and racing stripe). Only the new species use the new patterns, so the other
  fish keep the ones they had. A title only changes species if it scores best on a new one.

### Phase 2c: real fish in the other categories (small to medium)

Goal: the aquarium categories (Planning, Paused, Completed and the rest) swim the fish their titles would be in Reading.
* The aquarium keeps its way of working: it is a cycle, not a fixed tank. Fish swim through, one that leaves the edge
  comes back as another random title from the category, and tapping one opens its title.
* What changes is the look. A fish is drawn from its title's own species, traits, pattern and callback item, which come
  from the title's id and name, so it is the same fish the title gets after a move to Reading.
* Size and stage follow the title's real progress, as in Reading. A Planning title with nothing read is a baby, and a
  Completed title has gold fins.
* No ordering rule is needed. The titles are picked at random, as they are now, so the Reading rule of most recently
  read first does not apply.
* The aquarium stays decorative: no reaction to food and no pellets, as decided in section 8.
* The labels stay on up to three fish. What the other swimmers show is an open question for the build.

Tests: CI tests that the look chosen for a title is the same in the aquarium and in Reading, and that a category with
fewer titles than swimmers still works.
Phone check: a title in Planning shows the fish it shows in Reading after a move, and fish still cycle through.
Done when: every category swims real fish and none of them looks like a default koi by accident.
Risk: low. The drawing already exists. The work is feeding it from the aquarium.

### Phase 2d: the same cycle for the Anime tab (medium)

Goal: the Anime tab, built from your AniList list, gets the same fish, with its status pages behaving like the
aquarium categories.
* An anime entry becomes a fish the same way a manga title does. Its id and title set the species and callback.
  Progress is episodes watched over total episodes, caught up is watched equal to total, and a new episode glow comes
  from a next episode that has aired.
* Watching is the closest to Reading. Every status page uses the cycling aquarium, since AniList has no last watched
  time to rank by.
* A tap opens the anime page instead of a manga.
* Cover colors for the body tint are read from the AniList cover address. The existing color code needs checking for
  this before the build.
* Where the pond sits in the tab is an open question: above each status page, or behind a toggle.

Tests: CI tests for the entry to fish conversion (progress with no episode count, caught up, the new episode glow).
Phone check: each status page swims its own titles, callbacks match on anime titles, and a tap opens the right page.
Done when: the Anime tab looks like the library in feel.
Risk: medium. It is a second data source, and the layout has to fit the existing pager.

What was built in Phases 2c and 2d
* Phase 2c: every category that is not Reading or Rereading swims its titles through as the fish they would be in
  Reading, with their own species, pattern, callback, size and stage. They have no new chapter glow. How many swim at
  once is a setting (Settings, Nemo, Fish in the aquarium), 3 by default and up to 8. Categories with no titles keep
  the plain koi.
* Phase 2d: the Anime tab shows the pond above its status tabs and follows the tab. Watching and Rewatching are the
  living pond, ordered by the soonest episode first and then the most recently started, with a separate saved place for
  each fish. The other statuses are the aquarium. A tap opens the show.
* Every fish now has its own swim: how far it sways, how far it bobs, how fast, and the shape of its path. It comes from
  the title, so it stays the same on every launch. In the aquarium the pace belongs to the lane, so a new title can take
  over at the edge without a jump.
* Left for later: the new episode glow only counts episodes that have aired, and a show with no known episode count
  swims at middle size.

### Phase 3: fish react to food (medium, built, not yet checked on a phone)

Goal: feeding feels like feeding.
* When a pellet is dropped, the one or two nearest fish swim to it, nibble it and show a short heart. The others stay.
* The movement is a temporary offset from the fish's home. It never writes a saved position.
* Which fish is nearest is worked out from the same home and drift math the drawing uses, as a plain function of time.
  That needs no per frame state, so the pond keeps reading animation only in the drawing step.
* A drag always wins over a food chase, and a chase ends when the pellet is gone.
* A light haptic tick when a fish eats. It uses the system's own touch feedback, so the phone's haptics setting is
  followed, and there is no new setting of ours unless you want one (section 8). At most one tick per fish eating,
  and no more than a few per second, so a feeding frenzy does not buzz.
* No hunger, scores or limits.
* Built: tapping the water sends the nearest fish, and a second one when it is nearly as close, to where the pellet
  will be after 700 ms. The pellet is gone when the fish arrives, which then swells, shows a heart and a light haptic
  tick, and swims back. Only the fish that go move. The nearest fish is picked from where each fish lives, not from
  where it is swaying at that moment. A drag takes the fish back at once and keeps it under the finger, and nothing
  about a chase is saved.

Tests: CI tests for picking the nearest fish and for the offset math (ends back at zero).
Phone check: fish do not jump, do not fight a drag, and settle back where they were.
Done when: you can feed repeatedly without anything odd.
Risk: movement shares code with drag and saved homes. This is why it comes after variety and not before.

### Phase 4: pellets from reading (medium, built, not yet checked on a phone)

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

What was built in Phase 4
* The pond counts the distinct chapters with a history row today when it is shown and when the app resumes, and pays
  one pellet for each one not yet paid. The bank is capped at 10 and starts at 3. The balance, the day and the
  paid count are stored apart from backups. Tapping the water spends one pellet, and with none left the tap does
  nothing and the count dims.
* It counts the history rows stamped since midnight with a small query, because the history list keeps only the
  latest chapter of each title and would pay one pellet however many chapters of a title you read.

### Phase 5: rest and the life of a title (small, built, not yet checked on a phone)

Goal: the pond shows where each title is in its life, using only data the app already has. Nothing new is saved.
* Hibernation: a fish whose title has not been read for a long time (draft: 90 days) rests low in the water, dimmer and
  almost still, with the sleep marks the sleep cap already uses. Reading the title wakes it. Because the pond holds the
  15 most recently read titles, a dormant fish shows only when you have fewer than 15 active ones, or when pinned.
* Baby and elder looks come from Phase 2. This phase only adds the rest state and checks the whole life cycle together:
  new title, baby, adult, elder, hibernating, awake again.

Tests: CI tests for the stage rules (boundaries, a title with no reading, a title with an unknown chapter count).
Phone check: a long untouched title rests, and wakes after you read it. Stages change at the expected progress.
Done when: all stages look right on at least three real libraries.
Risk: low. Everything is worked out from last read time and progress.

What was built in Phase 5
* A title read more than 90 days ago looks neglected: its fish turns grey, drifts about 40 percent as far and wears a
  rain cloud in place of its own accessory until it is read again. It keeps its place, so fish can still be arranged
  anywhere. A title never read is not neglected.
* Anime has no last watched time, so it never rests. There is no pinning, so the pond just keeps its 15 most recently
  read titles and a resting one shows only when fewer than 15 are active.
* Alongside it: ghost and horror fish are no longer see-through (a pale body, a thin pale outline with a tail that fades away, and a wider float), and
  a caught up title gets a gold check before its name.

### Phase 6: the farewell and the Completed aquarium (medium, built, not yet checked on a phone)

Goal: finishing a series feels like something.
* When a title leaves the Reading pond because it became Completed, its fish swims off past the edge, once, the next
  time the pond is shown. This is detected by comparing with the fish shown last, kept in memory for the session only.
  If the app was closed in between, no farewell plays, which is accepted.
* The Completed aquarium prefers the most recently finished titles for its three labeled koi, so the fish you just
  sent off turns up there. Recently finished comes from the reading history, so no new data is stored.
* The aquarium stays decorative: no reaction to food, as decided in section 8.

Tests: CI tests for which titles count as just finished, and for the choice of labels (recent first, no repeats, fewer
than three finished titles).
Phone check: finish a series, return to the library, and see the farewell once. Open Completed and find its title.
Done when: it plays once per finished title and never replays when the pond is reopened.
Risk: low to medium. The detection must not misfire when categories change for other reasons, such as an AniList
sync moving many titles at once. A sync that moves several titles plays at most a short capped set of farewells.

What was built in Phase 6
* The Reading pond keeps what it showed last in memory for the run of the app. When it shows again and a fish is
  gone, the app reads that title's categories, which is the only thing it does with the library. The fish says goodbye
  only if the title is no longer in the Reading category and is now in Completed. A fish that is gone because of a
  filter, a search, the pond's room or removal from the library is not in Completed and stays silent.
* At most three fish say goodbye each time, and a title never says goodbye twice in a run. The farewell is a picture
  only. It writes nothing to the library, the reader, a title's status or a sync, and it plays for manga, not anime.
* The Completed water is no longer gold, in the library and the Anime tab. The aquarium shows the most recently read
  finished titles first, rotating through them in that order. Finished fish get the gold check, a sparkle and, for the
  newest, a crown, and are never shown as neglected. A title's own accessory and aura are kept.

### Phase 7: pond level, plants and decorations (medium, built, not yet checked on a phone)

Goal: a reason to keep reading, shown as a pond that grows.
* A pond level comes from your lifetime chapters read. The level is worked out each time, but the highest level ever
  reached is saved as one small number, so the level never drops if you remove titles or clear history.
* What counts as a lifetime chapter is an open decision (section 8). The default is the total of read chapters across
  your library, which includes chapters a tracker sync marked read. The alternative, counting history entries, is
  harder to inflate but can be wiped by clearing history.
* Decorations unlock at levels: pebbles, seaweed, a lily pad, a rock arch, coral, a lantern and a sunken ship are the
  draft list. Which spot each takes is fixed by a seed, so the pond looks the same every time.
* Decorations are drawn behind the fish, never intercept taps, and are capped (draft: six at once) to stay inside the
  performance budget.
* Level up is shown once, with a short effect, using the same in-session memory as other one time effects.

Tests: CI tests for the level curve (boundaries, never negative, never decreasing with the saved mark), and for
decoration placement being stable and inside the pond.
Phone check: the level and decorations match your chapter count, survive a restart, and do not slow the library.
Done when: a level rise appears once and decorations stay put.
Risk: medium for look and performance, low for data. One new saved number.

What was built in Phase 7
* The level counts read chapters across the library, each title once, the same count as the Statistics screen. The
  curve is 0, 25, 100, 200, 400, 650, 1,000, 1,450, 1,950, 2,500, 3,000, 3,500, 4,000, 4,500 and 5,000 chapters for
  levels 1 to 15, so it slows down and then stays steady. The highest level reached is the one saved number.
* The count is read when the app comes back, at most once a minute, and never writes to the library. The saved level
  draws at once, so the pond never waits for the count.
* The decorations unlock at levels 1 (pebbles), 2 (seaweed), 4 (lily pad), 6 (rock arch), 9 (coral), 12 (stone
  lantern) and 15 (sunken ship). Each has a fixed slot across the pond instead of a seed, which keeps the look stable
  and means hiding one moves nothing. The lily pad floats near the surface and the rest stand on the floor.
* They show in the Reading pond, the aquarium and the Anime tab, behind the fish and the bubbles, with no tap handling.
  At most six are drawn, newest first. A size based cap of three, five and six waits for the pond size setting.
* A Pond decorations switch turns them off while the level keeps counting, and a gallery lists the seven with a tick
  for each unlocked one. A short toast says when a new level is reached, but not the first time the level is saved.
* The level up effect is the toast only, not an animation on the pond.
* A wide pond is drawn in stretches of about 360dp, up to four, each with the same decorations and every second one
  mirrored. Decorations grow up to 1.2 times between 360dp and 720dp wide. Decoration density chooses Light (one of
  each across the whole pond), Normal (one of each per stretch, the default, identical to Light on a phone) or Lush
  (smaller copies beside the pebbles, seaweed, lily pad, coral and lantern). Slots are fixed, so nothing moves.

### Phase 7b: pond size (medium, planned December 18)

Goal: you choose how much of the screen the pond takes, and the decoration cap follows the size.
* A Pond size setting in the Nemo settings with three choices: Compact, Half and Full. It applies to the Reading
  pond on the Library tab and to the aquariums, one choice for both, so they never disagree. The Anime tab pond
  follows the same choice.
* Compact is about the height of today's thin strip with fish. Half is roughly today's pond. Full is a tall pond that
  takes most of the top of the screen, and the library list scrolls beneath it. The exact heights are set in dp and
  scale up on a tablet.
* The decoration cap becomes 3 in Compact, 5 in Half and 6 in Full (the cap you chose on December 4). The fish count
  that fits each size is worked out from the pond's height, so a small pond never crowds.
* The fold-away arrow stays for Compact and Half. For Full, the open decision below picks between the same arrow and a
  pull-up handle.
* The setting is one saved value. The old folded state stays as it is, so nobody's pond changes shape after the update.

Tests: CI tests for the size to height mapping, the cap per size and for every size at phone and tablet widths.
Phone check: switch between all three on the phone and the tablet, fold and unfold, scroll the library with Full open
and confirm nothing is covered.
Done when: each size looks intentional, the library stays usable at Full, and the cap changes with the size.
Risk: medium. Heights touch the Library layout, so a wrong value can push the list down on a small screen.

### Phase 7c: moving decorations (medium to large, built, not yet checked on a device)

Goal: hold a decoration and place it where you want it, on the pond floor.
* A long press on a decoration picks it up, and it follows your finger sideways. Floor decorations stay on the floor
  and only move left and right. The lily pad stays near the surface. Nothing floats at an odd height.
* Where you drop it is saved as a position across the pond width. The saved positions are one small list in
  settings, one number per decoration.
* The decorations are drawn with no tap handling today. Moving them needs touch handling on the decoration layer, and
  that must never block feeding or tapping a fish. The rule: a plain tap goes to the fish and food as now, and only a
  long press on a decoration starts a move.
* While a decoration is held it lifts slightly. Fish do not swim around it. A Reset positions button in the
  decorations gallery sends them all back to their fixed slots.
* A wide pond repeats decorations in stretches (Phase 7). Each drawing moves on its own, anywhere across the pond.

Tests: CI tests for the clamping (a decoration cannot leave the pond or the floor), saved position restore, reset, and
that a tap on empty water still feeds.
Phone check: move three decorations, restart, check they stay, feed fish with decorations near the tap, then reset.
Done when: moving never steals a feeding tap, and positions survive a restart.
Risk: medium to high. Touch handling is shared with feeding, so this phase needs the most care in the pond.

### Phase 7d: more decoration options (small to medium, planned December 18, to be refined)

Goal: more to unlock and more control over the look. You have not yet picked which kind, so both are listed.
* More decorations to unlock, drawn the same way as the seven: a driftwood log, a treasure chest, a small fountain of
  bubbles, a lotus, a bridge, a stone lamp cluster and a small fish statue. Each unlocks at a level, with the curve
  extended or the new ones fitted between the current levels.
* More control: pick a colour tint per decoration from the theme's colours, a Hide or Show choice for each (already in
  the gallery), and presets such as Calm (few), Garden and Lush that set density and which are shown at once.
* Theme specific sets, so Glow has lanterns and mushrooms and a later space theme has its own, using the same
  mechanism as the species sets.

Tests: CI tests for unlock levels, the preset to setting mapping and that every decoration stays inside the pond.
Phone check: unlock list shows the right ones at your level, each draws cleanly on phone and tablet.
Done when: each new decoration has a drawing, a level and a gallery row.
Risk: low to medium.

### Phase 8: visitors (medium)

Goal: the pond has things happen without you doing anything.
* A turtle visits on Saturdays and Sundays, a jellyfish drifts through at night (draft: 10 pm to 5 am, the same
  hours as the sleep cap), and a golden koi appears on one day each month.
* All three are decided from the date and time alone, so nothing is saved. The golden koi day for a month is picked
  by the same fixed seeding function used elsewhere (draft: a day from 1 to 28), so it is the same all day and for
  every open of the pond that day.
* A visitor crosses the pond now and then and rests out of the way of taps. Tapping one gives a small reaction, such as
  a heart, and nothing else. It gives no reward unless you decide it should (section 8).
* At most one visitor at a time, to stay inside the budget.

Tests: CI tests for the visitor rules (weekend days, night boundaries, the golden koi day is stable for a month and
differs between months, and is always a valid day).
Phone check: change the phone's date and time to see each visitor, and confirm none appears on an ordinary weekday
afternoon.
Done when: each visitor shows in the right window and never overlaps another.
Risk: low to medium, mostly look and timing.

### Phase 8b: the pond on the home screen (medium)

Goal: the home screen widget becomes the pond, and tapping a fish opens that title.
* Today `KoiWidget` is a text widget: what airs soon, what to keep reading and the streak. It becomes a picture of the
  pond with the fish the pond shows now, each drawn with its real look from Phase 2.
* A widget cannot run the pond's animation or its drawing code, so the pond is drawn to an image and the widget shows
  that image. It is a still picture, refreshed now and then and when the app is left, not a live tank.
* Each fish gets its own tap area placed over the image where the fish is drawn. Tapping one opens that title with the
  same intent the widget already uses for its rows (`openIntent` with the manga id), so no new way into the app is
  needed. An anime fish opens the anime page once Phase 2d exists.
* Which fish show is the Reading pond's fish: the most recently read titles, at most what fits at the widget's size.
  The widget is resizable, and a smaller one shows fewer fish.
* Open decision: does the pond replace the text rows completely, or keep the streak and what airs soon as a thin strip
  under the water? The default is a thin strip, since those are the reasons the widget exists today.
* The image is drawn off screen from data the app already has, and it is kept small so the widget stays light on
  memory and battery. Nothing new is saved except the latest image, which can be rebuilt at any time.

Tests: CI tests for placing the tap areas (every fish gets one, none leave the widget, overlapping fish still each have
a way to be tapped) and for the choice of fish at each widget size.
Phone check: add the widget, see the pond with the right fish, tap two different fish and land on the right titles,
resize it, and read a chapter to see the picture change.
Done when: the widget matches the pond closely enough to recognize each fish, and every tap lands on the right title.
Risk: medium. Drawing the pond off screen is a second path to the same look, and the widget system limits size, refresh
rate and what can be tapped. A still picture is the accepted trade for that.

### Phase 9: later and optional (not planned in detail)

Parked until the earlier phases are tested and settled:
* More themes with their own water, fish and easter eggs (Phase 10 plans the first one).
* The taste profile and recommendations.
* Release rhythm and the other pond information ideas.
* Real art files, if that ever happens.
* The rest of the idea bank (section 12).

### Phase 10: new themes, starting with space (large, last)

Comes after everything above, because a theme reuses the pond's parts and only makes sense once those are settled.
It is a plan for the first new theme, with the others kept as ideas.

Space theme
* Look: a dark sky in place of water, a slow starfield in place of bubbles, and planets drifting at different speeds
  behind the swimmers. A shooting star now and then, and a ringed planet or a moon at the edge in place of the wave
  line.
* Swimmers: small ships, satellites, astronauts or comets in place of fish. They use the same seam as Glow's faces
  (`swimmerFaces` in `ThemeScenery.kt`), extended to drawn shapes where a character is not enough.
* Easter eggs: the existing accessory and aura slots keep working, with space versions (a helmet in place of a hat,
  a comet trail in place of a sparkle). The title and calendar rules that pick them stay the same.
* Life and rewards: stages, hibernation, pellets, level and visitors map onto the space version (a pellet becomes
  fuel, a visitor is a passing comet or a UFO). The rules do not change, only what is drawn.
* Colors: a dark scheme with its own light variant, and cover colors still tint each swimmer.

Other themes kept as ideas only: a night forest with fireflies, falling sakura petals, a retro arcade, a deep sea
with glowing creatures, and winter with snow. Each needs the same pieces as space.

What a theme needs, so the first one is built once
* An entry in `AppTheme` and its color scheme, and a place in the list of decorated themes.
* A background and an edge (`BubbleField` and `PondEdge` take the theme) and its own empty and loading art.
* A swimmer list per theme: faces, or drawn shapes, with whole-number laps.
* Its setting under Theme decorations, so it can be turned off.

Done when: the theme shows in both ponds and the empty screens, can be turned off, and does not slow the library.
Risk: medium. It adds many looks that only a phone can judge, and the starfield must stay light.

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
* At most six decorations and one visitor at a time, drawn behind the fish and never taking taps.
* A phase that makes scrolling the library stutter on your phone does not ship until it is fixed.
* If needed later: pause animation when the app is in the background, and slow it for fish far from the center.

## 8. Open decisions for you

Each has a default so a phase can start without waiting.

1. Species list for Phase 2. Default: the batches in section 13, starting with batch 1.
2. Do genres influence species? Default: lightly, with the seed deciding ties.
3. Pellet cap and starting balance. Default: 10 and 3. The source is decided: reading history, one pellet per chapter. The flat daily pellet stays only as a fallback.
4. Do taps need a pellet? Default: yes (section 6).
5. Where the pellet count shows. Default: beside the water and on the folded bar.
6. Does the reaction apply to the aquarium too? Default: no, the aquarium stays decorative.
7. Should some fish be pinned so they stay in the pond whatever you read? Default: not yet, revisit after Phase 0.
8. Baby fish below what progress, and elder above what? Default: baby under 15 percent, elder over 85 percent of a
   series of at least 100 chapters.
9. How long until a fish hibernates? Default: 90 days without reading.
10. Is there a setting for haptics, or does the phone's own haptics setting decide? Default: the phone decides.
11. What counts as a lifetime chapter for the pond level? Decided: read chapters across the library.
12. The level curve and the decoration list. Decided: 15 levels from 0 to 5,000 chapters, with seven decorations
    unlocking at levels 1, 2, 4, 6, 9, 12 and 15 (Phase 7).
13. Does tapping a visitor, especially the golden koi, give a pellet? Default: no.
14. Which day is the golden koi's? Default: seeded per month, between the 1st and the 28th.
15. Do you want the callback gallery? Default: yes. It is the only practical way to check every callback.
16. Which titles do you actually read? Callbacks for those come first. Send a list and the first batch is built from it.
17. Is space the first new theme, and which of the other ideas in Phase 10 come after it? Default: space first, the
    rest stay ideas.
18. Do space swimmers use text faces like Glow, or drawn shapes? Default: drawn shapes, since ships and planets do not
    read well as text.
19. Phase 7b: does Full use the fold-away arrow or a pull-up handle? Default: the same arrow, to keep one way to fold.
20. Phase 7b: one size for the Reading pond and the aquariums, or separate choices? Default: one.
21. Phase 7c: can a repeated decoration on a wide pond be moved on its own? Settled: yes.
22. Phase 7d: more decorations to unlock, more control over the look, or both? Default: both, new decorations first.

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
| The pond gets crowded and slow | Fixed caps on fish, decorations and visitors, and phone checks every phase |
| A level that drops or a farewell that replays | A saved high water mark for the level, session memory for one time effects |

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

## 12. Idea bank

Items marked (Phase N) were chosen on December 4 and are now planned above. The rest are parked candidates for after
those phases, grouped by what they add.

Touch and play
* Tap a fish for a small card (progress, next chapter, a Continue button) with long press to open, instead of opening
  at once.
* Pet a fish for a wiggle. Tap the empty water for a ripple.
* A light or lure you drag that fish follow.
* Tilt the phone to make a gentle current, shake for scattered food.
* Haptics on a fish eating (Phase 3).

Life in the pond
* A new title is born as a fry when you add it, and grows as you read (Phases 2 and 5).
* Finishing a series sends the fish to the Completed aquarium, with a short farewell animation (Phase 6).
* Shy fish hide, bold fish lead, a fish that is well past due rises to the surface.
* Fish from the same franchise or author school together.
* Titles untouched for a long time hibernate, resting low and dimmer (Phase 5).
* Fish brightness or a happy face from your tracker score.
* A feeding frenzy when several pellets are spent in a row.

Surroundings
* Day and night from your real clock, weather, seasons.
* Plants and rocks that grow with your total chapters, decorations unlocked by milestones (Phase 7).
* Visitors: a turtle on weekends, a jellyfish at night, a rare golden koi once a month (Phase 8).

Collecting and goals
* A collection book of species, with new ones unlocked by the genres you read.
* A weekly reading goal shown as the pond filling or brightening.
* A pond level from lifetime chapters (Phase 7), with a title for each level.

Sharing and surfaces
* A photo mode with a frame, and a shareable pond card.
* A small pond on the home screen widget (planned in Phase 8b).
* Sound and ambient audio, off by default.

Each of these must still obey the principles in section 2, and each starts with a short entry in this document before
any code.

Added December 4 and parked: a callback checklist that shows how many callbacks your library has found, with hidden
ones shown as question marks. It builds on the gallery in Phase 2b and on the collection book idea.

## 13. Species catalog

Chosen for two things: a silhouette that is clearly different at a glance on a small fish, and a shape that can be
drawn well with a handful of paths. Difficulty is the effort to draw it and animate its swim.

Batch 1, easy and distinct
| Species | What makes it recognizable | Difficulty | Natural lean |
| --- | --- | --- | --- |
| Koi | The current fish, with patch patterns | Done | Any |
| Goldfish | Round body, big fan tail, full cheeks | Easy | Slice of life |
| Pufferfish | Round body, short fins, puffs up when tapped | Easy | Comedy |
| Angelfish | Tall triangular body, long top and bottom fins | Easy | Drama |
| Clownfish | White bands on the body, which matches the app's theme | Easy | Adventure |
| Betta | Long flowing fins and tail | Easy | Romance, fantasy |

Batch 2, medium
| Species | What makes it recognizable | Difficulty | Natural lean |
| --- | --- | --- | --- |
| Catfish | Flat head with whiskers, small eyes | Medium | Mystery, seinen |
| Small shark | Pointed snout, tall back fin, long upper tail lobe | Medium | Action, sports |
| Sunfish | A huge oval with two tall fins and almost no tail | Medium | Very long running series |
| Arowana | Long body, large scales, two chin barbels | Medium | Fantasy, martial arts |
| Flounder | Flat oval with both eyes on top, rests low | Medium | Quiet, slow stories |
| Anglerfish | Round body, wide mouth, a glowing lure | Medium | Horror, thriller |

Batch 3, harder and optional
| Species | What makes it recognizable | Difficulty | Why it is harder |
| --- | --- | --- | --- |
| Seahorse | Upright, curled tail | Hard | Needs its own swimming motion |
| Ray | Diamond shaped wings, thin tail | Hard | Glides instead of wiggles |
| Eel | Long wavy body | Hard | Needs a bending body |
| Lionfish | Fan of spined fins | Hard | A busy silhouette that can look messy small |
| Boxfish | Boxy body, tiny fins | Medium to hard | Unusual proportions for anchors |

Sub types that need no new silhouette
* Koi: kohaku (red patches on white), sanke, showa, tancho (one dot on the head), ogon (solid and shiny), butterfly
  koi (long fins).
* Goldfish: comet (long tail), ryukin (humped back), oranda (a bump on the head).

Aquatic friends, as visitors only (Phase 8, not fish): turtle, jellyfish, axolotl, small whale, narwhal.

Rules for using species
* The species comes from the seed, with genres only leaning it (section 8). A few titles are tied to a species of
  their own, which no other title can get.
* Any callback (section 14) works on any fish, since items attach to the anchors.
* Every species names its anchors (head top, eye, mouth, back, tail root, belly) so items attach automatically. A
  species that lacks one, such as a flounder with no top of head, names the closest and is checked in the gallery.
* Add a species only when it looks right in the preview sheet and in the gallery, one at a time.

## 14. Callback catalog

Callbacks are the small nods that make a fish feel like its title.

Nods, not copies
* A callback is a generic shape or effect that suggests a title, such as a straw hat, a checkered pattern or a ring of
  lightning. It is never a character likeness, a logo, an exact emblem, a costume design or text from the work.
* Titles are matched as plain words. The fish is always a fish.
* If a nod would only read as the original by copying its design closely, it is dropped or made more generic.

What a callback can add
| Layer | Meaning | Example |
| --- | --- | --- |
| Item | One accessory on an anchor | Fishing rod, scarf, cape |
| Aura | One effect around the fish | Spiral swirl, steam, spores |
| Pattern | One overlay on the body | Checkered, spiral, racing stripe |
| Eye | A different eye style | Star shaped eyes |
| Quirk | One small behavior | See below |

A fish gets at most one of each. When several callbacks match, each slot is filled from the highest priority match that
has that slot, and the priority is: your own pairs, then exact title names, then trope words, then genres. The calendar still adds its own items and auras by the existing rules.

Quirks, each cheap and rare, with at most one running at a time
| Quirk | What it does |
| --- | --- |
| Stretch | A tap stretches the body and snaps it back |
| Clone | A tap leaves a puff of smoke and a quick faded copy |
| Shockwave | A tap sends one large ripple |
| Power | A long press makes a gold flare |
| Pose | Now and then the fish holds still with a small flash |
| Shy | The fish rests near the edge and drifts out when you read it |
| Cast | Now and then a thin line and a hook drop from the fish |
| Boom | A tap makes a small burst |
| Dizzy | The fish swirls briefly |
| Health bar | A tiny bar above the fish fills with your progress |

Matching rules
* Words match whole words, case insensitive, and punctuation counts as a space, so a short word cannot match inside
  another word and K-On matches "k on".
* Common single words are not used alone. A word such as "free" or "system" only appears as part of a longer phrase.
* Each entry lists its common English and romanized names, since sources title the same series differently.
* No phrase belongs to two entries. A CI test checks this. A longer title phrase outranks a shorter trope word that
  it contains, such as the dungeon trope and the cooking series with dungeon in its name.
* Trope words are specific, and rank below exact titles.
* Your own pairs in settings stay first and can add or turn off any callback.

The draft catalog. The words are what the title is matched on. Every row is a draft to refine with your list of titles.

Adventure and action
| Words | Item | Aura or pattern | Quirk |
| --- | --- | --- | --- |
| one piece | Straw hat (exists) | None | Stretch |
| naruto | Headband (exists) | Spiral swirl | Clone |
| bleach | Oversized sword | Pale drifting orbs | None |
| dragon ball | Glowing star orb | Gold flames | Power |
| hunter x hunter | Fishing rod | None | Cast |
| fairy tail | Scarf | Small flame wisps | None |
| black clover | Four leaf clover charm | None | None |
| my hero academia, boku no hero | Hero cape | Lightning bolts | Pose |
| demon slayer, kimetsu | None | Checkered pattern, water swirl | None |
| jujutsu kaisen | Blindfold | Dark swirling energy | None |
| attack on titan, shingeki | Scarf | Steam puffs | None |
| fullmetal alchemist | None | A circle beneath the fish | None |
| death note | Floating notebook | None | None |
| one punch man | Plain cape | None | Shockwave |
| mob psycho | None | Pastel ripples | None |
| dr stone | Flask | None | None |
| solo leveling | None | Shadow aura | Health bar |
| vinland saga | Horned helmet | None | None |
| berserk | Very large sword | Dark embers | None |
| gintama | Wooden sword | None | None |
| yu gi oh | Trading card | None | None |
| rurouni kenshin | Sword (exists) | Cherry petals | None |
| saint seiya | None | Constellation stars | Pose |
| sword art online | Sword (exists) | None | Health bar |

Sports
| Words | Item | Aura or pattern | Quirk |
| --- | --- | --- | --- |
| slam dunk, kuroko | Basketball | Bounce | None |
| haikyuu | Volleyball | Bounce | Boom |
| blue lock | Soccer ball | None | None |
| hajime no ippo | Boxing gloves | None | Shockwave |
| prince of tennis | Racket | None | None |
| ace of diamond | Baseball cap | None | None |
| initial d | None | Racing stripe | None |
| free iwatobi, swimming | Swim cap and goggles | Bubbles | None |

Romance and slice of life
| Words | Item | Aura or pattern | Quirk |
| --- | --- | --- | --- |
| kaguya sama | Ribbon (exists) | Hearts | None |
| horimiya | None | Hearts | None |
| my dress up darling | Needle and thread | None | None |
| fruits basket | Small fruit | None | None |
| spy x family | Fedora | None | None |
| oshi no ko | None | Star shaped eyes | None |
| bocchi the rock | Guitar | Notes | Shy |
| k on | Guitar, cake | Notes | None |
| violet evergarden | Envelope | Petals | None |
| frieren | Pointed ears | Flower petals | None |
| delicious in dungeon | Cooking pot | Steam | None |
| cardcaptor sakura | Magic wand | Stars | None |
| sailor moon | Tiara | Crescent moon (exists) | Pose |

Comedy and classics
| Words | Item | Aura or pattern | Quirk |
| --- | --- | --- | --- |
| doraemon | Bell collar | None | None |
| detective conan | Magnifier (exists), bow tie | None | None |
| inuyasha | Dog ears | None | None |
| cowboy bebop | Cowboy hat | Stars | None |
| konosuba | None | Explosion burst | Boom |
| gundam, mobile suit | V shaped antenna | None | None |
| space brothers | Astronaut helmet | Stars | None |

Horror and dark
| Words | Item | Aura or pattern | Quirk |
| --- | --- | --- | --- |
| uzumaki, junji ito | None | Spiral pattern | Dizzy |
| tokyo ghoul | Half mask | None | None |
| vampire, dracula, hellsing | Cape and fangs | Bat shapes | None |
| mushishi | None | Glowing spores | None |
| jojo | None | Drifting menacing marks | Pose |
| reincarnated as a slime | None | Blue droplets | None |

Trope words that work without a franchise
| Words | Item | Aura or pattern | Quirk |
| --- | --- | --- | --- |
| reincarnated, reincarnation | Halo (exists) | Faint afterimage | None |
| villainess | Bow (exists) | None | None |
| maid | Maid headband | None | None |
| zombie | None | Stitched pattern | None |
| mecha | V shaped antenna | None | None |
| cultivation | None | Swirling qi | None |
| level up, the system | None | None | Health bar |
| dungeon | None | Lantern glow | None |
| demon king | Crown and horns (exist) | None | None |

What this adds to the design
* Three new slots on the fish spec: pattern, eye style and quirk, next to the item and aura it already has.
* The word tables live in one data file with stable ids such as `callback.onepiece`, and are never renamed once shipped.
* Quirks run only on a tap, a long press or on a slow timer, with one at a time, so the drawing budget is unchanged.
* The callback gallery needs one new screen, listed under Phase 2b.
