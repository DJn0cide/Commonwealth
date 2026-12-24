# `mod/village`: what a village is

**Beds and jobs are read, not hooked.** Once a second (game time) a villager's own memory of its bed, job block and bell goes to `Villages.update`. So it doesn't matter who
handed the bed out: vanilla, a birth, a command or another mod.

**Which village** (`claim`): the one covering the bed (nearest centre); else the nearest that can grow over it (bed at most 16 blocks past the edge and 96 from the centre; the edge moves
16 past the bed); else a new one, 48 blocks around that bed. No bed: the job block counts. Neither: the villager stays a resident while it stands on the village's land.

**Generated villages** (`GeneratedVillages`): structures in the tag `#commonwealth:village`. The game writes in every chunk which structures touch it and, in the first chunk, their layout.
- A new chunk that touches a village: the village is recognised, and every container inside one of its buildings is noted as its own.
- The chunk a village starts in, whenever it loads: recognised too, so villages older than this mod get their area, but no container list.
- Area: the box around its buildings plus 16; it grows like a built one, by at most 48. Centre: its first piece, then the bell.
- A village that villagers had started on that land before becomes part of it.
- A container placed by somebody leaves the list, even in the same spot (`BlockItemMixin`).

**Leaving:** claiming a bed elsewhere, dying, being removed or changing dimension. An unloaded villager stays on the list.

**Centre:** the first bed, until a resident knows a bell on the village's land. It doesn't move if a claimed place would end up more than 96 blocks away, or while its present bell stands.

**Clock** (`VillageTicker`): each village has a turn once a second, `(time + id) % 20`, and only while it is awake: a player who isn't a spectator within 128 blocks (height doesn't count) **and**
its centre in chunks where creatures move. Loaded alone isn't enough: with a short simulation distance villagers stand still and could not go and eat. Nothing is caught up. Everything that
takes time in a village belongs in `turn`. `advance` and `speed` run the same turns, so tests see the real thing.

**Forgetting:** a village somebody built, without residents for a day of its own time and without a bed or job block on its land. Generated villages are never forgotten.

**Saving:** one file per dimension with a format version. Broken entries are left out with a warning. Village numbers are never used twice.

## Gotchas
- `Villages.beds` reads the game's own list of beds, which can touch the disk: for reports only.
- Game tests share one world and so one list of villages: each village test is alone in its batch and starts with `fresh`.
- The area has no height limit: a hall far below a village belongs to it.
