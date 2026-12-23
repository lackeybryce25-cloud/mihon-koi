# Nod packs

A nod pack is a JSON file that adds nods, fish and items to the pond without an update of the app. Import one with the
plus in Settings, Library pond, Pond nods, or by opening the file. A working example is
[koi-pack-1.json](../app/src/test/resources/nod-packs/koi-pack-1.json), which the tests read.

## The file

| Field | Meaning |
| --- | --- |
| `format` | Always 1. A higher number is refused by this version of the app |
| `id` | Importing a pack again with the same id replaces the first one, which is how a pack is corrected |
| `name` | What the pack is called in the app |
| `fish` | New kinds of fish by name, each with the parts described below |
| `items` | New items by name, each with an `anchor` and `parts` |
| `nods` | What each title gets |

A nod has `titles`, and any of `fish`, `item`, `aura`, `eye`, `quirk` and `ghost`. A title matches when one of the
`titles` is in it as whole words, or with `"whole": true` when it is the whole title. Each part is a name from the pack
or one the app has, which are listed at the end of Pond nods. A nod can also use the fish any title can get, such as
`koi` or `shark`.

## Drawing

* Everything is drawn facing left in a box of 120 by 80, and fish are shrunk to fit it.
* Paths only use absolute `M`, `L`, `C`, `Q` and `Z`, with plain numbers from -200 to 320.
* A shape has a `path`, a `color` and, for a line instead of a filled shape, its thickness as `line`. A dot is a very
  short line as thick as the dot is wide.
* Colors are `#RRGGBB` or `#AARRGGBB`. An item can also use `body`, the color of the fish, and the `details` of a fish
  `shade`, `light` and `glint`, which are darker and lighter shades of it.
* Items get their outline from the app. They are drawn around the spot their `anchor` names on the first koi: `head top`
  at 30,19, `eye` at 24,36, `back` at 60,12, `spine` at 62,15 and `mouth` at 10,40.
* `tails` are `fork`, `fan`, `round`, `veil`, `crescent` and `paddle`. `patterns` are those of `PondPatterns`, or none for
  a fish its details already cover.

## Rules

* The user's own easter eggs win over packs, the newest pack wins over older ones, and a pack's nod replaces the one the
  app has for that title rather than mixing with it.
* A pack is only data. It can't add a new quirk or a new way for an aura to move, which need an update.
* A pack with anything wrong in it is refused whole, with the reason. The checks are in `PondPack.kt`.
* Packs are kept in the settings, so they are part of a backup with the app settings.
* Nods in a pack follow the same rule as those in the app: generic shapes, never a character, a logo or an exact emblem.
