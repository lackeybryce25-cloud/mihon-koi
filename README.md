<div align="center">

# Mihon Koi

### A personal fork of Mihon with two-way tracker sync
Read manga, webtoons and comics on Android, with your AniList list and your library kept in step.

[![License: Apache-2.0](https://img.shields.io/github/license/mihonapp/mihon?labelColor=27303D&color=0877d2)](/LICENSE)

*Requires Android 8.0 or higher.*

</div>

## About

Mihon Koi is a personal fork of [Mihon](https://github.com/mihonapp/mihon), also known as Nemohon. It keeps everything Mihon does and adds a Nemo section to settings, marked with a fish, that holds the extra features below. It has its own application ID, so it installs next to Mihon, and the update checker is turned off. Downloads, backups and saved pages stay in the same folder as Mihon's.

This fork is built for one person's use. It is not affiliated with the Mihon project, and the Mihon team does not support it.

## Download

Debug builds come from GitHub Actions. Open the latest run of [Build debug APK](https://github.com/lackeybryce25-cloud/nemohon/actions/workflows/build_debug_apk.yml) on the `nemo-features` branch and download the `nemohon-debug-apks` artifact.

The app installs as `io.github.lackeybryce25cloud.mihonkoi`, separate from Mihon. To move over from another build, make a backup there and restore it here. There is no in-app update check, so install new builds by hand.

## What this fork adds

<div align="left">

### Tracking and library
* Two-way tracker sync: if a tracker such as AniList says you have read further than the app thinks, the app marks those chapters as read. Turn it on under Settings, Nemo.
* AniList library sync: you run it yourself and it shows a preview of the changes first. It then builds library categories from your AniList statuses (Reading, Planning, Paused, Completed, Dropped). If you move a title to a different category, the sync can send that back to AniList.
* Searching for unmatched titles: when the sync cannot find a title in your sources, you search for it by hand, the same way as migration.
* Faster repeat syncs: the app remembers the matches from the last sync and reuses them. It still searches again for anything that was not found before.
* Skip finished categories in updates: Planning, Completed and Dropped are not checked for new chapters, so library updates finish sooner.
* Automatic categories: after the library sync has made the AniList status categories, a title moves between Reading, Completed and the rest by itself when you start it, finish it or change its status.
* Conflicts: when a status changed both in the app and on AniList since the last sync, the preview shows both and asks which one to keep. Nothing is applied until you pick.
* Default sorting: after a sync, Reading is sorted by last read and Planning by title, until you pick another sort.
* Rename titles: Edit title is in the manga screen menu. The new name stays when the source updates.
* Cover finder: tap the cover, then edit, then Find covers. It searches AniList, MyAnimeList, MangaDex and your sources, and you pick the one to use. MangaDex lists every Japanese and English volume cover, English first, and each cover shows its size in pixels.
* Reset to source: Edit title has a button that brings back the source's title and removes a custom cover.

### Reader
* Auto long strip: webtoons and manhwa open in long strip mode, based on their tags, their source or the shape of their pages. A short notice appears when it happens, and a reading mode you set yourself always wins.
* Chapter list: a button in the reader menu opens any chapter without leaving the reader.
* Dual page default: in the high quality renderer, landscape shows two pages side by side and portrait shows one.

### Anime
Hidden until you turn it on under Settings, Nemo, Show anime features, because it is still a work in progress.
* The Anime tab sits below Browse and is laid out like the library: a cover grid with a countdown badge, tabs for each AniList status, search, sorting by airing time and the library display options. Tap a show for its streaming links and a button to count the next episode as watched.
* Tap a show to open its own page, laid out like a manga page: cover, description, genres and your AniList tracking, which you can edit (status, episodes, score, start and finish dates, or remove the show). The sites to watch on sit where the chapters would be.
* Press and hold a streaming link to hide it for that show. A site-wide link is hidden on its own when the show has a saved link on the same website, and pressing and holding Where to watch brings hidden sites back.
* Your own streaming sites open as you entered them, and the show's title is copied so you can paste it into the site's search. Links saved for a single show work the same way. Both are included in backups.
* Discover is a tab of its own: seasonal anime, with arrows to change season, trending manga, and a search bar for anime and manga on AniList. A button on each adds it to Planning on AniList, and added manga reaches your library at the next library sync. Tap an entry for its page with the description, details and the entries AniList recommends next to it.
* The calendar button on the Anime tab shows the next seven days of the shows you are watching, with the time each next episode airs. Once a day the app also checks for new episodes of those shows and sends a notification (Settings, Nemo, New episode alerts).
* Share a page from your browser or another app to Save to anime watchlist, then pick which show it belongs to.

### Stats and backup
* Statistics shows chapters read per week for the last eight weeks, time read this week and your current and longest reading streaks, drawn in your theme's colors.
* Save fork settings and Restore fork settings (Settings, Nemo) put your settings, streaming sites, hidden sites and theme choices in a file and bring them back after a reinstall. Your library is not touched and sign-ins are not included.
* Debug log: what the fork features did is added to the file from Settings, Advanced, Dump crash logs, so a test run can be checked.

### Notes, diary and year in review
* Each manga has a Diary tab next to its notes, and each anime page has notes and a diary. Every diary entry keeps its date and the chapter or episode you had reached. They stay in the app, are included in backups and the fork settings file, and are never sent to AniList.
* Statistics also shows the mean score and most common genres of your AniList anime and manga.
* Statistics has a year in review for the current year: chapters read, episodes watched, time reading and watching, titles started and finished, longest streak, mean score and top genres, with a button to share it as an image. AniList does not keep progress per day, so episodes and watching time are estimated from the titles you started or finished that year.

### Look
* The app is renamed Mihon Koi, with a clownfish logo, and the Nemo settings are marked with a fish. The fish with the character み is drawn as a shape in the colors of your theme on the More screen, in About and at start up, and a fish silhouette is the notification icon.
* Aquatic, Clownfish and Glow have a koi pond with bubbles at the top of the Anime tab. Aquatic also drifts bubbles behind the fish on empty screens, Clownfish outlines cards and buttons in orange, and Glow gives them a neon glow.
* The living pond (Settings, Nemo, off by default) sits above the library. In Reading each title is a fish in its cover's colors, sized by progress and glowing when new chapters are out; tap to open, drag to move, tap the water to feed. Fish wear easter eggs for their titles (a straw hat for One Piece, cat ears, crowns, flames and more), holidays, milestones and late nights, and you can add your own. The other categories get an aquarium labeled with a few of their titles.
* The Offline companion (off by default) downloads the next unread chapters of what you are reading once a day on Wi-Fi, and you choose how many.
* A home screen widget shows what airs soon, what to continue reading and your reading streak.
* Aquatic and Clownfish put a fish on empty screens and swim one while loading. Theme decorations in Appearance turns this off, and the reader is never decorated.
* Press and hold the app icon for shortcuts to Continue reading and Anime. About shows the Mihon version this fork is based on.
* Themes under Settings, Appearance: Aquatic, Clownfish and Glow. Glow is pale glow-in-the-dark green and cream, with small calm faces on empty screens.

### Fork basics
* It installs as its own app next to Mihon and the update check is turned off.
* Downloads, backups and saved pages stay in Mihon's folder.

</div>

Every change is listed in [NEMO_CHANGELOG.md](./NEMO_CHANGELOG.md). The upstream history is in [CHANGELOG.md](./CHANGELOG.md).

## Building

```
./gradlew assembleDebug
```

Run `./gradlew check` before committing. Contribution rules for this repository are in [AGENTS.md](./AGENTS.md).

## Contributing

[Code of conduct](./CODE_OF_CONDUCT.md) · [Contributing guide](./CONTRIBUTING.md)

For problems that also happen in upstream Mihon, report them to the [Mihon issue tracker](https://github.com/mihonapp/mihon/issues).

### Credits

Mihon Koi is built on the work of the [Mihon contributors](https://github.com/mihonapp/mihon/graphs/contributors). The automatic long strip detection is adapted from [Yokai](https://github.com/null2264/yokai).

### Disclaimer

The developer(s) of this application does not have any affiliation with the content providers available, and this application hosts zero content.

### License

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

</div>
