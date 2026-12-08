# Theme ponds roadmap

This covers how the ponds look and behave in each theme, and how a new theme adds its own swimmers. It sits beside
the living pond roadmap (`docs/living-pond-roadmap.md`), which covers what the Reading pond does. Nothing here is
finished until it has been seen on a phone.

Status: the first two steps are built and pushed but not yet tested on a phone. The rest is plan only.

## 1. What is built

| Step | What it does | Where | State |
| --- | --- | --- | --- |
| Aquarium title swap | A labelled koi in Planning, Paused, Completed or Dropped comes back in carrying a different random title from its category each time it swims off the edge. The swap happens off screen, and a title no koi carries is picked. | `LibraryPond.kt` (`Aquarium`), `ThemeScenery.kt` (`KoiPond`, `onLapped`) | Pushed, untested |
| Aquarium tap to open | Tapping a labelled koi opens that title. | `ThemeScenery.kt` (`PondLabel.onOpen`) | Pushed, untested |
| Glow faces in the Reading pond | Glow swims its dot-eyed faces instead of fish. The face comes from the title's id, so it stays the same between launches, and it takes the cover color and the glow. | `LibraryPond.kt` (`LivingFish`), `ThemeScenery.kt` (`SwimmerFace`) | Pushed, untested |
| One place for a theme's swimmers | `swimmerFaces(appTheme)` names the faces a theme swims instead of fish. The Anime pond and the Reading pond both read it. | `ThemeScenery.kt` | Pushed, untested |

How the title swap works: each koi checks its own position every frame, and when that position starts over, the
koi is off the edge and `onLapped` is called with its slot. This needs every swimmer to make a whole number of laps
per cycle, the same rule the bubbles already follow.

## 2. Things to check on a phone

Aquarium
* A labelled koi comes back with a different title after each lap, and only then.
* Tapping a koi opens the right title, including while it moves. The koi are 28 to 44 dp wide.
* A category with three titles or fewer keeps the same titles and nothing breaks.
* Swiping to another category and back keeps the titles the koi were carrying.
* The Completed pond keeps its gold tint and Paused and Dropped keep their dim tint.

Glow
* The aquarium faces take the cover color and swap with their titles.
* The Reading pond shows faces and no fish, each with the same face on every launch.
* New chapter glow still pulses and the plain glow shows on the rest.
* Accessories and auras on a face: note which ones sit badly, with a screenshot if you can.
* Faces stay upright on upside-down day and don't flip when they turn.
* The smallest faces (28 dp wide) can still be read, and the widest don't leave the pond on the right.

Other themes
* Aquatic and Clownfish look exactly as before in both ponds.

## 3. Known gaps

1. Accessories and auras are drawn for the fish body in a fixed 120 by 80 space. On a face they are centered over it
   without being fitted, so some will sit off. This is the main thing to see on a phone before changing anything.
2. The aquarium keeps three title slots, but a theme with fewer than three swimmers shows fewer labels. A title in a
   slot with no swimmer is never shown and is never offered to the other koi. No theme does this today.
3. The faces are text, so their size depends on the font and the user's text size setting. Only Glow is checked.
4. Tap targets are small. A koi or face can be hard to hit while it moves.

## 4. Steps

Step A: test what is built
* Install the latest build, go through section 2 and send screenshots or logs.
* Fix what is wrong before anything below.

Step B: fit accessories to faces
* Decide, after seeing the faces, whether accessories stay centered, move to a per-face anchor, or are hidden for
  themes that swim faces.
* This is the decision the faces depend on. Hiding them loses the easter eggs in Glow.

Step C: small fixes found in step A
* Cap the aquarium's title slots at the number of swimmers a theme has (gap 2).
* A larger tap area on moving koi (gap 4), if testing shows it is needed.

Step D: another theme with its own swimmers
* A theme adds a branch to `swimmerFaces` with its list, and a koi list in `koiFor` with whole-number laps.
* A candidate has to bring a clear look, for example a theme that swims small symbols. This waits for a theme worth
  doing, so no new theme is built for this alone.

Step E: share the idea with the living pond roadmap
* If species variety from the living pond roadmap is built, a theme should be able to say which species it uses,
  next to its faces. That is only decided when species exist, so nothing is added now.

## 5. Not planned

* A swimmer type for every theme. Themes without a distinctive swimmer keep the fish.
* Letting the user pick faces in settings. There is no reason for it yet.
* Changes to the aquarium's movement. Only its titles changed.

## 6. Open questions for you

1. After seeing the faces, should accessories stay on them, or be hidden in Glow?
2. Should Glow's faces also show in the Completed aquarium's gold water, or only in the Reading pond?
3. Is the title swap too busy? A koi swaps about every 36 seconds, or every 18 for the one that laps twice.
