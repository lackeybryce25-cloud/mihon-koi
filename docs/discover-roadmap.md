# Discover roadmap

Planning only. Nothing here is built, committed or pushed. Written December 18, 2026 from the picks made that day.
The order in which these phases are built is set in docs/mihon-koi-roadmap.md.

## 1. Where Discover is today

* A tab of its own with seasonal anime (arrows change the season), trending manga from AniList and a search bar for
  anime and manga.
* An entry page with the description, format, status, episodes or chapters, year, studio, genres, an Add to Planning
  button and the entries AniList recommends next to it.
* Every card already carries `onList`, which is true when the title is on your AniList list. It does not look at the
  app's own library.
* Data comes from four GraphQL files: `AniListDiscover`, `AniListDiscoverDetail`, `AniListDiscoverSearch` and the
  trending query, all reached through `AnilistApi`.

## 2. Principles

1. Discover only reads and adds to Planning. It never changes anything else on AniList.
2. No background work. Every request starts from a screen being open or a button being pressed.
3. Be gentle with AniList. Its limit is about 90 requests a minute, so shelves load one at a time, results are cached
   in memory for a while, and a shelf that fails shows a retry, never a blank screen.
4. A failure in one part (a shelf, a source search, an egg) never blocks the rest of the tab.
5. New settings live in the Nemo settings tab and are named in plain words.
6. Each phase is its own release, checked by CI (build, format check, unit tests) before it reaches `nemo-features`.
   Anything that needs a phone to judge says so under Phone check.

## 3. Which phases are Opus level

My judgment of where a mistake is costly or the design is hard to see from one file. Sonnet can do the rest well, and
I will tell you when to switch.

| Phase | What | Level | Why |
| --- | --- | --- | --- |
| D1 | Already-have markers | Sonnet | Small lookup, one new join |
| D2 | Not interested list | Sonnet | One saved list and a settings screen |
| D3 | Shelves you control | Sonnet | Repeats the existing query shape, plus an order setting |
| D4 | Filters and sort | Sonnet, Opus to review | Many query options and paging, but the shape is known |
| D5 | Can I read it here | Opus | Fuzzy matching across sources, timeouts, partial results, opening a title that is not in the library |
| D6 | Because you read | Opus | Ranking, caching and rate limits all interact, and a weak ranking is hard to notice |
| D7 | Hatchery | Opus | Touches the pond's saved state, the library sync and reading events, where a slip can move the whole pond |

## 4. Phases

### D0: shared groundwork (small, no visible change)

* A small `DiscoverLibraryIndex` that answers one question for a card: is this AniList id in the app's library, on
  your AniList Planning list, on another AniList list, or none. The app's library side comes from each title's saved
  AniList tracker link, so no new matching by name.
* A session cache for shelf results, keyed by shelf and query, that expires after about 30 minutes and is cleared by
  pull to refresh.
* The saved Discover settings in `NemoPreferences`: the hidden list (D2), the shelf order (D3) and the last filters
  (D4).

Tests: CI tests for the index (each of the four answers, a title with no tracker link, a title tracked on a different
tracker only) and for cache expiry.
Done when: the existing screens behave exactly as before.
Risk: low.

### D1: already-have markers (small), Sonnet

* A small badge on each cover: In library, Planning, On your list, or none. It sits in the corner and does not hide the
  score.
* The Add to Planning button turns into the state it is in, and does nothing harmful when pressed on a title you
  already have.
* On the entry page, the same state is shown next to the title.

Tests: CI tests for badge choice from the index answer and for the button state.
Phone check: open a title you own, one on Planning and one you have never touched, and see three different states.
Done when: no title you own shows the plain Add button.
Risk: low.

### D2: not interested (small), Sonnet

* Long press a card, confirm, and it disappears from every shelf and search result.
* A Hidden titles screen under Nemo settings lists them with a Restore button each and a Restore all.
* The list is stored by AniList id with the title for display, and it is included in the fork's settings backup.
* A title you hide is not removed from AniList or your library. It only stops showing in Discover.

Tests: CI tests for hiding and restoring, and that a hidden id is filtered from a shelf and from search.
Phone check: hide a card, leave and return, restart the app, then restore it.
Done when: a hidden title never returns until restored.
Risk: low.

### D3: shelves you control (medium), Sonnet

* Discover becomes a stack of shelves, each a horizontal row that opens to a full list: Airing this week, Popular this
  season, Trending manga, Top rated, Hidden gems (high score, low popularity) and Upcoming. The season arrows stay on
  the seasonal shelf.
* A Shelves screen in Nemo settings reorders them and switches each on or off. The first release ships with a sensible
  default order and every shelf on.
* Shelves load top to bottom as they scroll into view, so opening the tab costs one request, not six.

Tests: CI tests for the order and visibility settings and for the shelf to query mapping.
Phone check: reorder two shelves, hide one, restart, and scroll the whole tab on the tablet.
Done when: the saved order is honored and opening the tab sends one request.
Risk: medium, mostly the request count and the scroll position being kept when you return.

### D4: filters and sort (medium), Sonnet, Opus to review

* A filter sheet on search and on any full shelf: genre, tag, format, year range, status and minimum score, with sort
  by popularity, score or newest.
* Filters apply on AniList's side with paging, so results are not cut off after one page.
* The last filters are remembered per type (anime or manga) and a Clear button resets them.
* Hidden titles (D2) and the markers (D1) apply to filtered results too.

Tests: CI tests for building the query from a filter set (empty, every option, an impossible range) and for paging.
Phone check: filter by a genre and year, scroll to a second page, then clear.
Done when: no combination of filters produces a crash or an endless loading state.
Risk: medium. Many options mean many empty-result cases.

### D5: can I read it here (large), Opus

* On a manga entry page, a Check my sources button. It searches your installed sources for the title and lists the
  sources that have it, with a tap to open the title in that source.
* It reuses the fuzzy matching that already pairs titles with sources for the AniList library sync, so a title with a
  different spelling still matches.
* Sources are searched a few at a time with a short limit each. A source that times out is shown as Timed out and does
  not stop the others. Results appear as they arrive, so you do not wait for the slowest source.
* Only the sources and languages you have enabled are searched.
* Opening a hit adds the title to the app's database as a non-library entry, the way browsing does, so it opens like
  any title and Add to library works.

Tests: CI tests for matching (exact, alternate spelling, wrong title that shares a word) and for partial results when
one source fails.
Phone check: check a popular title, an obscure one and one with an alternate English name, and one source that is
known to time out.
Done when: a slow or broken source never freezes the screen, and a hit always opens the right title.
Risk: high. Sources vary, and a wrong match shown with confidence is worse than none, so a weak match is labelled
Possible match.

### D6: because you read (large), Opus

* A shelf row labelled Because you rated Title highly, built from your own scores.
* The seeds are your top few scored titles on AniList. For each seed the app asks AniList for its recommendations in a
  single combined request.
* Candidates are ranked by how many seeds recommend them and how strongly AniList's users recommend them. Titles you
  already have, hide (D2) or are on any of your lists are removed.
* Each row keeps its seed in its label so you can see why it is there. A Refresh button picks new seeds.
* The result is cached for several hours and is not recomputed on every open.
* With no scored titles, the shelf is hidden and a line explains it needs scores.

Tests: CI tests for the ranking (shared recommendations rank higher, owned and hidden titles never appear, ties are
stable) and for the empty case.
Phone check: confirm the labelled seeds are titles you actually scored high, and that nothing in the shelf is on your
list.
Done when: the shelf is useful without repeating anything you already have, and uses a handful of requests per
refresh.
Risk: medium to high. The look is easy, the quality of the picks is the hard part.

### D7: hatchery (medium), Opus

* Adding a title to Planning from Discover drops an egg into the pond (the Reading pond when it is on).
* The egg rests near the floor and rocks slightly. When you read the first chapter of that title it hatches into a fry
  that joins the pond.
* The egg is keyed by the AniList id, and it is matched to the real title through the saved tracker link once the
  library sync brings the title in. An egg with no match yet simply waits.
* At most a few eggs show at once, with the rest counted in a small number, so a long Planning list cannot fill the
  pond.
* Eggs belong to the pond's saved state, so the state needs a small, backward compatible addition, and removing a
  title from Planning removes its egg.
* Nothing changes for anyone who has the pond off.

Tests: CI tests for egg creation, matching, hatching on the first read, removal, the visible cap and that existing
saved pond state still loads.
Phone check: add a title, run the library sync, read its first chapter and watch it hatch; remove another from
Planning and watch its egg go.
Done when: eggs never change the fish that are already in the pond and a restart keeps them.
Risk: medium to high, because it joins three systems.

## 5. Suggested order

D0, then D1 and D2 together, then D3, then D4. D5, D6 and D7 each get their own release. D5 and D6 can go in either
order. D7 comes last because it needs the markers and the Planning handling from the earlier phases.

## 6. Open decisions for you

1. Markers: should In library mean only titles in the app's library, or also titles you track but do not have in the
   library? Draft: only the app's library, with On your list for the rest.
2. Hidden titles: should hiding also stop a title from appearing in the Because you read shelf? Draft: yes.
3. Which shelves should be on by default? Draft: all six.
4. Check my sources: search every enabled source, or only the ones you pick? Draft: all enabled, with a way to skip
   one.
5. Hatchery: should an egg also appear for a title added to Planning outside Discover? Draft: no, only from Discover,
   to keep the pond from filling.
6. Should Discover remain a place for finding new titles only, or also hold your Planning list? Asked, not yet
   answered.

## 7. Risks and how they are covered

* AniList rate limit: shelves load on demand, combined requests are used for recommendations, results are cached.
* Wrong source matches: a confidence label, and nothing is added to the library without a tap.
* A schema change on AniList breaks a query: each shelf fails alone and shows a retry.
* Pond state growing wrong: D7 uses an additive change and has a test that old state still loads.
* Each new query is a GraphQL file that is generated at build time, so a mistake there only shows in CI. That is why
  each phase goes through CI before release.
