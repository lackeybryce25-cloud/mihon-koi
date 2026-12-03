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
* Two-way tracker sync: chapters are marked as read when a tracker reports more progress than the app has.
* Manual AniList library sync that mirrors your AniList list statuses as library categories (Reading, Planning, Paused, Completed, Dropped), with a preview before anything changes and the option to send moved categories back to AniList.
* Search your sources yourself for titles the sync could not match, the same way as migration.
* Faster repeat syncs that reuse earlier matches while still searching for titles that were not found.
* Planning, Completed and Dropped categories are left out of library updates so updates finish sooner.
* Rename library titles from the manga screen menu; the name stays when the source updates.
* Find covers from AniList, MyAnimeList and your sources and pick the one to use.

### Reader
* Webtoons and manhwa open as a long strip automatically, found from their tags, their source or the shape of their pages.
* A chapter list in the reader menu to jump to any chapter without leaving the reader.
* Dual page view follows the screen shape by default in the high quality renderer.

### Anime watchlist (hidden until turned on)
* Your AniList anime with cover art, links to the sites that stream them and a countdown to the next episode, with an option to sort by it.
* Your own streaming sites, plus links saved for a single show, both included in backups.
* Share a page from your browser to Save to anime watchlist to attach it to one of your shows.
* Turn it on under Settings, Nemo, Show anime features.

### Look
* New name and a clownfish logo.
* Aquatic, Clownfish and Glow themes under Settings, Appearance.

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
