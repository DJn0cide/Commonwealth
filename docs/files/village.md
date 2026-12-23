# `mod/village`: what a village is

**Beds and jobs are read, not hooked.** Once a second (game time) a villager's own memory of its bed, job block and bell goes to `Villages.update`. So it doesn't matter who
handed the bed out: vanilla, a birth, a command or another mod.

**Which village** (`claim`): the one covering the bed (nearest centre); else the nearest that can grow over it (bed at most 16 blocks past the edge and 96 from the centre; the edge moves
16 past the bed); else a new one, 48 blocks around that bed. No bed: the job block counts. Neither: the villager stays a resident while it stands on the village's land.

**Leaving:** claiming a bed elsewhere, dying, being removed or changing dimension. An unloaded villager stays on the list.

**Centre:** the first bed, until a resident knows a bell on the village's land. It doesn't move if a claimed place would end up more than 96 blocks away, or while its present bell stands.

**Saving:** one file per dimension with a format version. Broken entries are left out with a warning. Village numbers are never used twice.

## Gotchas
- A village nobody lives in any more is kept for now. When to forget one belongs to the daily check (1.6).
- `Villages.beds` reads the game's own list of beds, which can touch the disk: for reports only.
- Game tests share one world and so one list of villages: each village test is alone in its batch and starts with `fresh`.
- The area has no height limit: a hall far below a village belongs to it.
