<div align="center">

<img src=".github/assets/logo.png" alt="Mihon Koi logo" width="128" height="128">

# Mihon Koi

### Manga reading with your AniList list kept in step, and a pond that lives in your library

[![Build debug APK](https://github.com/lackeybryce25-cloud/mihon-koi/actions/workflows/build_debug_apk.yml/badge.svg?branch=nemo-features)](https://github.com/lackeybryce25-cloud/mihon-koi/actions/workflows/build_debug_apk.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-0877d2?labelColor=27303D)](/LICENSE)
[![Based on Mihon 0.21.3](https://img.shields.io/badge/based%20on-Mihon%200.21.3-f57c00?labelColor=27303D)](https://github.com/mihonapp/mihon)
[![Android 8.0+](https://img.shields.io/badge/android-8.0%2B-3ddc84?labelColor=27303D)](#download)

[Download](#download) · [Features](#features) · [Settings map](#where-to-find-things) · [Building](#building) · [Changelog](./NEMO_CHANGELOG.md)

</div>

## About

Mihon Koi is a fork of [Mihon](https://github.com/mihonapp/mihon), the free and open source manga reader for Android. It keeps everything Mihon does and adds a Nemo section to settings, marked with a fish, where the extra features live. Everything new is switched on from there, and the bigger additions are off until you ask for them.

The main ideas are two-way tracker sync, so the app and AniList agree about where you are, a library that mirrors your AniList statuses, and a set of ocean themed touches: a living pond above your library, a koi pond on the anime tab, a home screen widget and a clownfish look.

Mihon Koi has its own application ID, so it installs next to Mihon, and its update checker looks at this repository's releases. Downloads, backups and saved pages stay in Mihon's folder, so the two apps can share them.

It is a personal project built for one person's use. It is not affiliated with the Mihon project, and the Mihon team does not support it.

## Download

Get the latest APK from the [releases page](https://github.com/lackeybryce25-cloud/mihon-koi/releases/latest). Most phones should take `app-universal-debug.apk`. If you know your phone's chip, the `arm64-v8a` file is smaller and fits nearly every phone from the last several years. You may need to allow installs from your browser the first time.

Every build is signed with the same key, so a new build installs over the old one and keeps your library. After that the app offers new releases itself, under About, or from the prompt that appears when one is out.

The app installs as `io.github.lackeybryce25cloud.mihonkoi`. To move over from Mihon or another build, make a backup there and restore it here.

## Features

### The living pond
Settings, Nemo, Library pond. Off by default, and it hides while you search or select titles.
* In the Reading category every title is a fish. Its colors come from the cover, it grows as you get further through the series, and it glows when new chapters are out.
* Tap a fish to open the title, drag it to move it (the app remembers where you left it) and tap the water to drop food.
* Up to 15 fish swim at once, most recently read first, with a tag for how many more there are.
* Planning, Paused, Completed and Dropped get a koi aquarium instead. A few koi carry the names of random titles from that category, and the water is tinted for Paused, Dropped and Completed.
* An arrow folds the pond into a thin bar.

Fish dress up for what they are:
* Title words: a straw hat for One Piece, an eyepatch for pirates, a headband for ninjas, a sword for samurai, cat or bunny ears, a crown for kings and princesses, a magnifying glass for detectives, a chef hat, a graduation cap, a witch hat, horns for demons, a halo for angels, sunglasses for summer, an antenna for robots and a bow for idols.
* Auras from titles: flames, music notes, stars, hearts, snow, coins, a bobbing ball, a moon, extra bubbles, a portal ring for isekai and a see-through ghost fish.
* Genres are used when the title has no match, so romance gets hearts and horror gets a ghost.
* Moments: gold fins when you are caught up, a party hat at 100, 250, 500 and 1,000 chapters read and on the anniversary of adding a title, a sleep cap in the small hours, and sparkles on a 7 day reading streak.
* Calendar days: a Santa hat and snow in December, pumpkins in October with a witch hat on the 31st, a party on New Year's Day, hearts on Valentine's Day, ghosts on Friday the 13th and upside down fish on April 1.
* Your own: a settings field takes pairs like `berserk = flames`. Yours win over the built in ones.

### Home screen widget
Shows what airs soon, the titles to continue reading and your reading streak. Tapping a row opens it.

### Offline companion
Settings, Nemo. Off by default. Once a day, on Wi-Fi, it downloads the next unread chapters of what you are reading. You choose how many, from 1 to 20.

### Tracking and library
* Two-way tracker sync: if a tracker such as AniList says you have read further than the app thinks, the app marks those chapters as read.
* AniList library sync: you run it yourself and it shows a preview first. It builds library categories from your AniList statuses (Reading, Planning, Paused, Completed, Dropped), and if you move a title to a different category the sync can send that back to AniList.
* Conflicts: when a status changed in the app and on AniList since the last sync, the preview shows both and asks which one to keep. Nothing is applied until you pick.
* Searching for unmatched titles: when the sync cannot find a title in your sources, you search for it by hand, the same way as migration.
* Faster repeat syncs: matches from the last sync are reused. Anything that was not found is searched again.
* Skip finished categories in updates: Planning, Completed and Dropped are not checked for new chapters, so library updates finish sooner.
* Automatic categories: once the sync has made the status categories, a title moves between Reading, Completed and the rest by itself when you start it, finish it or change its status.
* Default sorting: after a sync, Reading is sorted by last read and Planning by title, until you pick another sort.
* Rename titles from the manga screen menu. The new name stays when the source updates, and Reset to source brings the original back and removes a custom cover.
* Cover finder: tap the cover, then edit, then Find covers. It searches AniList, MyAnimeList, MangaDex and your sources, and you pick the one to use. MangaDex lists every Japanese and English volume cover, English first, and each cover shows its size in pixels.

### Reader
* Auto long strip: webtoons and manhwa open in long strip mode, found from their tags, their source or the shape of their pages. A short notice appears, and a reading mode you set yourself always wins.
* Chapter list: a button in the reader menu opens any chapter without leaving the reader.
* Dual page default: in the high quality renderer, landscape shows two pages side by side and portrait shows one.

### Anime
Hidden until you turn on Settings, Nemo, Show anime features, because it is still a work in progress.
* The Anime tab sits below Browse and is laid out like the library: a cover grid with a countdown badge, tabs for each AniList status, search, sorting by airing time and the library display options.
* Each show has its own page like a manga page, with its cover, description, genres and your AniList tracking, which you can edit (status, episodes, score, dates, or remove it). The sites to watch on sit where the chapters would be, and a button counts the next episode as watched.
* Your own streaming sites open as you entered them and the show's title is copied so you can paste it into the site's search. You can also save a link for a single show.
* Press and hold a streaming link to hide it for that show. A site wide link is hidden on its own when the show has a saved link on the same website, and pressing and holding Where to watch brings hidden sites back.
* Discover is a tab of its own: seasonal anime with arrows to change season, trending manga and a search bar for anime and manga on AniList. A button adds an entry to Planning on AniList, and added manga reaches your library at the next sync. Tap an entry for its details and the entries AniList recommends next to it.
* The calendar shows the next seven days of the shows you are watching with the time each next episode airs. Once a day the app also checks for new episodes and sends a notification (Settings, Nemo, New episode alerts).
* Share a page from your browser or another app to Save to anime watchlist, then pick which show it belongs to.

### Statistics, diary and backup
* Statistics shows chapters read per week for the last eight weeks, time read this week, your current and longest reading streaks, and the mean score and most common genres of your AniList anime and manga.
* Year in review for the current year: chapters read, episodes watched, time reading and watching, titles started and finished, longest streak, mean score and top genres, with a button to share it as an image. AniList does not keep progress per day, so episodes and watching time are estimated from the titles you started or finished that year.
* Each manga has a Diary tab next to its notes, and each anime page has notes and a diary. Every entry keeps its date and the chapter or episode you had reached. They stay in the app, are included in backups and are never sent to AniList.
* Save fork settings and Restore fork settings (Settings, Nemo) put your settings, streaming sites, hidden sites and theme choices in a file and bring them back after a reinstall. Your library is not touched and sign-ins are not included.
* Debug log: what the fork features did is added to the file from Settings, Advanced, Dump crash logs, so a test run can be checked.

### Look
* Renamed Mihon Koi with a clownfish logo. The fish with the character み is drawn in your theme's colors on the More screen, in About and at start up, and a fish silhouette is the notification icon.
* Themes under Settings, Appearance: Aquatic, Clownfish and Glow. Glow is pale glow in the dark green and cream with small calm faces on empty screens.
* Aquatic, Clownfish and Glow put a koi pond with bubbles at the top of the Anime tab. Aquatic also drifts bubbles on empty screens, Clownfish outlines cards and buttons in orange, and Glow gives them a neon glow. Fish swim the way they face, and Glow swims its faces with the glow.
* Aquatic and Clownfish put a fish on empty screens and swim one while loading. Theme decorations in Appearance turns this off, and the reader is never decorated.
* Press and hold the app icon for shortcuts to Continue reading and Anime. About shows the Mihon version this fork is based on.

## Where to find things

| What | Where |
| --- | --- |
| Tracker sync, AniList library sync, auto long strip | Settings, Nemo |
| Living pond, easter eggs | Settings, Nemo, Library pond |
| Offline companion | Settings, Nemo |
| Anime tab, streaming sites, new episode alerts | Settings, Nemo |
| Save and restore fork settings | Settings, Nemo |
| Themes and theme decorations | Settings, Appearance |
| Debug log | Settings, Advanced, Dump crash logs |
| Cover finder, rename, reset to source | Manga screen, cover, edit |

## How it differs from Mihon

| | Mihon | Mihon Koi |
| --- | --- | --- |
| Application ID | `app.mihon` | `io.github.lackeybryce25cloud.mihonkoi` |
| Updates | In-app update check, pointed at Mihon's releases | In-app update check, pointed at this repository's releases |
| Tracker sync | One way, app to tracker | Two way, plus an AniList library sync |
| Library | Your own categories | Optional AniList status categories |
| Anime | None | Watchlist, Discover, calendar and alerts |
| Themes | Mihon's | Plus Aquatic, Clownfish and Glow |

Everything else, including extensions, sources, downloads and the reader, is Mihon's.

## Building

```
./gradlew assembleDebug
```

Run `./gradlew check` before committing. Contribution rules for this repository are in [AGENTS.md](./AGENTS.md). Every change is listed in [NEMO_CHANGELOG.md](./NEMO_CHANGELOG.md), and the upstream history is in [CHANGELOG.md](./CHANGELOG.md).

## Contributing

[Code of conduct](./CODE_OF_CONDUCT.md) · [Contributing guide](./CONTRIBUTING.md)

Problems that also happen in upstream Mihon belong on the [Mihon issue tracker](https://github.com/mihonapp/mihon/issues). Problems with the features above can go in this repository's issues.

## Credits

Mihon Koi is built on the work of the [Mihon contributors](https://github.com/mihonapp/mihon/graphs/contributors). The automatic long strip detection is adapted from [Yokai](https://github.com/null2264/yokai). Anime and manga data comes from [AniList](https://anilist.co), [MyAnimeList](https://myanimelist.net) and [MangaDex](https://mangadex.org).

## Disclaimer

The developer(s) of this application does not have any affiliation with the content providers available, and this application hosts zero content.

## License

<pre>
Copyright © 2015 Javier Tomás
Copyright © 2024 Mihon Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
</pre>
