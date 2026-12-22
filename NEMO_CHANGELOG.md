# Nemo changelog

Changes made in this fork on top of Mihon. Upstream changes are in [CHANGELOG.md](./CHANGELOG.md).

## [Unreleased]

### Added
- Nemo section in settings, marked with a fish, that holds the extra features of this fork.
- Two-way tracker sync: chapters are marked as read when a tracker reports more progress than the app has (Settings, Nemo, Two-way tracker sync).
- Manual AniList library sync (Settings, Nemo): preview and apply changes that mirror your AniList list statuses as library categories, set a default source for new titles, search your sources yourself for titles with no match, and send categories you moved back to AniList. Categories are kept in the order Reading, Planning, Paused, Completed, Dropped.
- Reading is sorted by last read and Planning by title after a sync, until you pick another sort.
- Faster repeat AniList syncs that reuse the matches found last time and still search for titles that were not found (Settings, Nemo, Faster repeat syncs, on by default).
- Planning, Completed and Dropped categories are left out of library updates (Settings, Nemo, on by default).
- Anime tab below Browse, with cover art, links to streaming sites, a countdown to the next episode, a sort by airing time and a button to count the next episode as watched.
- Add a living pond above the library (Settings, Nemo, off by default). In Reading each title is a fish in its cover's colors, bigger the further you are and glowing when new chapters are out; tap a fish to open it, drag it to move it and tap the water to feed them. Fish dress up for their titles, holidays and milestones (Glow swims its dot-eyed faces instead of fish), and you can add your own easter eggs. The other categories get an aquarium where a few of their titles swim through as the fish they would be in Reading, with a different title each time a fish swims back in; tap one to open it, and choose how many swim in Settings, Nemo, Fish in the aquarium
- Hold any tab in the bottom bar to hide the tabs you do not use. Every tab gets a small minus or plus badge, tap one to hide or bring that tab back, and tap Done (where More was) or press back to finish. Hidden tabs stay dimmed while you edit, and More can never be hidden
- Ghost and horror fish no longer have rings round them. They now have a thin pale outline and a tail that fades away, so they stay small and are easy to tell from a new chapter glow
- New fish nods for Jujutsu Kaisen, The Darwin Incident, Hellper, Apocalypse Hotel, Clevatess, Lazarus, Porco Rosso and Kaguya
- New Pond nods screen in Settings, under Library pond, that shows every built in nod on a sample fish
- When a title moves from Reading to Completed, its fish now swims off the edge of the Reading pond with a sparkle, once. At most three fish say goodbye at a time, so a big sync stays short
- The Completed aquarium no longer has gold water. It now shows the titles you finished most recently first, every finished fish sparkles and has the gold check, and the newest one wears a crown
- Titles you have not read in over 90 days now look neglected: the fish turns grey, drifts less and sits under a small rain cloud, and its colour comes back when you read it again
- Fish for ghost and horror titles are no longer see-through. They are paler and float a little more, so dark covers are easy to find
- A title you are caught up on now has a gold check mark before its name, as well as the gold tail
- Fixed pond food from reading paying only once per title, so every chapter you finish now earns a pellet
- Reading now feeds the living pond: each chapter you read today turns into a pellet of fish food, up to 10, shown beside the pond. Tapping the water spends one, and you start with 3
- New nods for Ranking of Kings, Fool Night, Ghost in the Shell, Frieren, Gachiakuta, Lord of Mysteries, DanDaDan, To Be Hero X and Zom 100
- When AniList cannot be reached, the Anime tab shows your list as it was last read, with a note saying when. Changes to AniList are held off until it is back, so nothing is lost
- Tap the water in the living pond and the nearest fish or two swim over, nibble the food and send up a small heart, then swim back; drag a fish and it stops chasing. The pond works the same on the Anime tab
- The living pond also sits at the top of the Anime tab. Watching and Rewatching are a living pond with a fish for each show, bigger the further you are and glowing when new episodes are out, and the other statuses swim a few of their shows through as an aquarium; tap a fish to open its show, and the same fish shows up for a show in every place
- Add an Offline companion (Settings, Nemo, off by default) that downloads the next unread chapters of what you are reading once a day on Wi-Fi, with a setting for how many to keep ready
- Add a home screen widget that shows what airs soon, the titles to continue reading and your reading streak, and tapping a row opens it
- Lay out the Anime tab like the library, with tabs for your AniList statuses, search, and the compact grid, comfortable grid, cover-only grid and list display modes; tap a cover to open its sites and the button that counts the next episode as watched
- Hide a streaming site on one anime by long pressing it, and bring it back from Hidden sites; a site you added is hidden on an anime automatically once that anime has a saved link on the same site
- Keep a hidden streaming site out of sight on the anime page, and bring hidden sites back by pressing and holding Where to watch
- Open an anime on its own page like a manga, with its cover, description and genres, your AniList tracking that you can edit (status, episodes, score, start and finish dates, or remove it from your list) and the sites to watch on where the chapters would be
- Move a title to the Reading, Completed or other AniList status category by itself when you start it, finish it or change its status, once the AniList library sync has made those categories
- Your own streaming sites (Settings, Nemo, Streaming sites) that open as entered, with the show's title copied so you can paste it into the site's search.
- Links saved for a single anime, and sharing a page from your browser or another app to Save to anime watchlist. Both are included in backups.
- When both the app and AniList changed a title's status since the last sync, the sync preview lists it under its own heading and asks which one to keep, instead of AniList always winning; nothing is applied until you pick
- Save fork settings and Restore fork settings (Settings, Nemo): your settings, streaming sites, hidden sites and theme choices go to a file and come back after a reinstall, without touching your library or including sign-ins
- Statistics shows chapters read per week for the last eight weeks, time read this week and your current and longest reading streaks, drawn in the theme's colors
- Discover: seasonal anime with arrows to change season and trending manga from AniList, each with a button that adds it to Planning on AniList; added manga reaches your library at the next AniList library sync
- Aquatic, Clownfish and Glow lean into their look: a koi pond with bubbles at the top of the Anime tab, bubbles behind the fish on Aquatic empty screens, an orange outline on Clownfish cards and buttons, and a neon glow on Glow cards and buttons (turned off with Theme decorations)
- A diary for each manga and anime where you write entries that keep the date and the chapter or episode you had reached, kept in the app only and included in backups and the fork settings file; on a manga it is a Diary tab next to its notes
- Notes for each anime on its page, kept in the app only
- A year in review card in Statistics with chapters read, episodes watched, time reading and watching, titles started and finished, longest streak, mean score and top genres, which you can share as an image; AniList has no progress per day, so episodes and watching time are worked out from the titles you started or finished that year
- Discover is a tab of its own, with a search bar for anime and manga on AniList; tap an entry for its page with the description, format, status, episodes or chapters, year, studio and genres, an Add to Planning button, and the entries AniList recommends next to it
- An airing calendar on the Anime tab: the next seven days, with the shows you are watching listed under the day and time their next episode airs
- New episode alerts: once a day a notification for shows you are watching that aired a new episode, which opens the Anime tab (Settings, Nemo, New episode alerts, on by default)
- AniList numbers in Statistics: the mean score and the most common genres of your anime and of your manga, as bars in the theme's color
- Fish swim the way they face, and Glow's pond swims its dot-eyed faces with the glow instead of fish
- A log line for what the fork features do (sync plan and results, category moves, anime saves, hidden sites, cover finder, Discover) is added to the log you get from Settings, Advanced, Dump crash logs
- Automatic long strip reading for webtoons and manhwa, found from their tags, their source or the shape of their pages, with a short notice when it happens (Settings, Nemo, Auto long strip, on by default). A reading mode you set for a title always wins.
- Chapter list in the reader menu to open any chapter without leaving the reader.
- Rename titles in your library from the manga screen menu (Edit title); the new name stays when the source updates.
- Find covers also searches MangaDex, listing every Japanese and English volume cover with the English ones first, and shows each cover's size in pixels so you can pick the sharpest
- Press and hold the app icon for shortcuts to Continue reading and to the Anime tab
- Show a Based on Mihon line with its version in About, linking to the Mihon project
- Draw the fish with the Japanese character み as a sharp shape in the colors of the current theme on the More and About screens, so it no longer clashes with other themes, centered on the body
- Use the fish with the Japanese character み, sharp at any size, as the start up logo
- Use a fish silhouette as the small notification icon
- Give the Aquatic and Clownfish themes a fish on empty screens and a swimming fish while loading, and keep calm faces in Glow, with a Theme decorations switch in Appearance to turn it off. The reader is never decorated
- Reset a library title to its source from Edit title: the source's own title comes back and a custom cover is removed so the source's cover shows again
- Find covers for a library title from AniList, MyAnimeList and your sources (tap the cover, then edit, then Find covers).
- Aquatic, Clownfish and Glow themes (Settings, Appearance). Glow uses a pale glow-in-the-dark green and cream with calm little faces on empty screens.
- Fish in the living pond come in more kinds: goldfish, pufferfish, angelfish, clownfish and betta join the koi. Each title keeps its own fish, with its own tail, fins, build and pattern. A title you just started is a baby fish, a long series you are nearly through is an elder with whiskers and a silver tail, and a caught up title gets a gold tail and fins
- The app now tells you when a new version is ready and installs it over the old one, keeping your library, so you no longer need to uninstall first. The first update after this one still needs a fresh install, so make a backup before it
- Fish in the living pond carry a small nod to some titles, such as a skull helm, a hard hat, a laurel wreath, a gas mask, a notebook or a ring of blades, with floating ash, spores or signal rings around them. Titles like MAD, VERSUS, Centuria, Plinivs, Berserk, Dorohedoro and Chainsaw Man have one, and you can still set your own
- Your pond now has a level that grows with the chapters you have read, from 1 to 15, and the water fills with decorations as it rises: pebbles, seaweed, a lily pad, a rock arch, coral, a stone lantern and finally a sunken ship. They sit behind the fish in every pond, never block a tap, and a toast tells you when a new level is reached. The level never drops, even if you remove titles. Turn them off with Pond decorations, or pick which unlocked ones show under Choose decorations (Settings, Nemo, Library pond)
- Pond decorations now fill a wide pond, such as on a tablet: they repeat across the width and grow a little, and a new Decoration density setting chooses Light (one of each), Normal (the default) or Lush (clusters of each) (Settings, Nemo, Library pond)
- New Pond size setting (Settings, Nemo, Library pond): Compact, Half or Full. It sets how tall the pond is in the library and on the Anime tab, and how many decorations fit, three, five or six. Half is the pond as it was, with up to five decorations
- Set the episodes you have watched with a scroll wheel in a show's tracking sheet on the Anime tab, the same as the wheel for chapters on a manga
- Discover now tells you what you already have: a title in your library says In your library, one on your AniList Planning list says In Planning, and one on another list says On your list. Hold a title in Discover to hide it for good, and bring hidden titles back in Settings, Nemo, Discover, Hidden titles
- Three new pond decorations: driftwood at level 3, a lotus at level 5 and a treasure chest at level 8, each with a tick in Choose decorations. A new Decoration colors setting (Settings, Nemo, Library pond) can wash the decorations in your theme's color or soften them. A small pond still draws only the newest decorations, so untick the ones you would rather keep
- A wide pond with more decorations no longer looks copied and pasted: each stretch now places things a little differently, sizes and flips them, and leaves some of the single decorations out of some stretches. Phones look the same as before
- Discover shelves: each tab now has chips for more lists. Anime has Popular this season, Airing now, Top rated, Hidden gems and Upcoming, and manga has Trending, Top rated and Hidden gems. Settings, Nemo, Discover, Shelves lets you reorder them and switch them off
- Pond visitors in the Reading pond and the Anime pond: a turtle crosses on weekends, jellyfish drift through at night (10 pm to 5 am) and a golden koi swims by on one day each month. Only one visitor comes at a time, and they can be switched off in Settings, Nemo
- Discover filters: a Filters button opens a sheet to narrow the lists by genre, format, status, minimum score and the year a title started, and to sort by popularity, score or newest. Results load more as you scroll, the last filters are remembered for each tab, and Clear brings back the usual shelves
- Backup source for a title (title menu, Backup source): pick the same title on another source, and when the title's own source is down or its extension is missing, chapters already in your list are read from the backup source instead, without migrating. Your progress, history and tracking stay on the title. A note says when it happens.
- Because you read and Because you watched shelves in Discover, with picks like your highest scored titles on AniList and the ones you read or watched lately. Each pick says which title it is like, and titles you already have or have on a list are left out. Turn them off or move them in Settings, Nemo, Discover, Shelves. New picks swaps in other titles to go by
- Move pond decorations: hold one in a pond to pick it up, then drag it where you want it. On a wide pond each one moves on its own. Settings, Nemo, Choose decorations has a button that puts them all back
- Tap a pond visitor and it answers with a heart. It costs no food
- Check my sources on a manga's page in Discover: see which of your turned on sources have it, and tap one to open it there. A title that is only close is marked as a possible match
- Add a manga to your library straight from Discover: after Check my sources, press Add beside a source and pick Planning or Reading. It is added from that source, linked to AniList and put in the right category in one go
- Eggs in the pond: a manga you add to Reading from Discover waits on the pond floor as an egg in its cover's colors, and hatches into its fish when you read the first chapter

### Changed
- App renamed to Mihon Koi with a new clownfish logo. Your downloads, backups and saved pages stay in the same folder.
- Mihon Koi installs as its own app next to Mihon, so it no longer replaces an earlier build. Restore a backup to bring your library across.
- The in-app update check looks at this fork's releases instead of Mihon's.
- Dual page view shows two pages side by side in landscape and one page in portrait by default in the high quality renderer.
- Anime features are hidden until you turn them on (Settings, Nemo, Show anime features), since they are still a work in progress.
- Fish in the living pond each swim at their own pace and along their own path, instead of all moving the same way.

### Fixed
- Fish of titles you finished long ago no longer sit under a rain cloud in Completed, and wear their own item again
- Fix Add to Planning in Discover resetting your progress and status on AniList when the title was already on your list
- Restoring a backup no longer mixes up which AniList status each title last had, and it turns episode alerts and the Offline companion back on for real
- Backup sources are now kept in backups
- No more alert for an episode that was postponed
- Discover notices titles you added to your library since the app was opened
- Fix the Anime and Discover lists jumping back to the top after you open a show and come back
- Fix the Anime tab jumping back to Watching after you open a show from another status
- Fix the glow behind Glow's pond faces staying in place instead of swimming with them
- Fix Find covers showing no MangaDex covers, and blank pictures for the ones it found
- Fix the pond forgetting where you moved a fish once a lot of titles have left your library
- The pond's fish are read out by screen readers, with a note when a title has new chapters, and can be opened without tapping
- A title you moved to another category is no longer moved back by the next AniList library sync when it already matched AniList before its first sync.
- The first page of a chapter shows in the middle of the screen in dual page view.
