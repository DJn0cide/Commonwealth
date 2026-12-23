# `mod/land`: fields, pens and vineyards

**`Land`** (one per village, saved with it): the farmland, vines, gates and signs it knows, the chunks it has looked through, and the `Piece`s they make. A piece keeps its number while it is
enlarged, split or joined (`FieldShape.match`: the part sharing most blocks keeps it), so work can be tied to it.

**`LandWork`** (one per dimension) keeps them up to date, in slices of 16 blocks; it takes no new slice after 0.3 ms in a tick:
1. **Look** through a chunk: when it loads, when a village starts or grows, and for the daily check. Only sections whose palette holds something of interest are read block by block.
2. **Group** plots and vines, then read the signs.
3. **Sweep**: follow each gate to both sides and see whether that space is closed.

Block changes come from `ServerLevelMixin` and only mark a village; marked villages are worked out once a second, so a thousand changes in a tick cost one grouping.

**Rules**
| | |
|---|---|
| Field | plots side by side, up to one step higher or lower, or with **one** block of water between; at most 128, more makes several fields |
| Pen | floor an animal reaches from beside a gate: 4 to 256 blocks, **at least half of it earth**. Fences, walls, gates (open or not) and doors stop it, it climbs one block. A barn with an earthen floor counts |
| Vineyard | Vinery's planted lattices and stems, at most one block apart; bare lattices don't count |
| Private | a sign within 2 blocks (3 above to 1 below), so also on the outside of the fence. Signs that came with the village don't count |
| Whose | each plot, vine and gate belongs to the village owning that spot (nearest centre) |

Blocks are listed in the tags `#commonwealth:farmland`, `vines` and `pen_ground` (earth, sand, gravel, path, mud, snow; not hay, which also fills attics).

**Cost** (dev PC, full pack, plains village of 182 plots and 36 gates' worth of rooms, 2026-12-23): looking through the whole village again takes 14 to 15 ms over 45 ticks, at most 0.46 ms in
one. The first look after a server start is slower while Java warms up: 5 ticks over 1 ms, at most 6.8 ms. Not measured on 2 cores yet (milestone 1.6).

## Gotchas
- Nothing here loads a chunk (`getChunkNow`). What lies in unloaded chunks stays as last known; a pen that is only half loaded is left as it was.
- Water dug away between two halves of a field is noticed at the daily check, not at once.
- Changes a mod writes straight into a chunk, past `Level.setBlock`, are noticed at the daily check too.
- The pack's village houses are full of fence gates: without the earth rule 27 of 30 "pens" in one village were rooms, balconies and attics.
- Work on a village runs over several ticks. A change meanwhile marks it again, so it is done once more; chunks may unload in between.
- In game tests, the game's own barrier walls close off the ground around a pen; open them first (`LandGameTest`).
- `changed` sees every block change of the dimension: keep it to two map lookups for blocks that don't matter.
