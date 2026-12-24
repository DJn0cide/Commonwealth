# Commonwealth: the way to V1

Scope: `superpowers/specs/2026-12-23-commonwealth-design.md` (the spec; § = its sections). Status: **approved by the user 2026-12-23**.

**How this works:** big steps here, nothing finer. Only the current step is broken into milestones (`plans/step-<n>-<name>.md`). When a step is finished, the next one
is broken down with what was learned, and the user approves that before any code. Every step ends playable, measured, documented and merged.

| Step | In one line | State |
|---|---|---|
| 1 The village | the game knows what a village is, yours included | **done 2026-12-24**, `plans/step-1-village.md` |
| 2 Food | villagers eat, buy, farm, starve and have children | milestones proposed, `plans/step-2-food.md` |
| 3 Animals and makers | butchers, vineyards, cooks and the other food jobs | |
| 4 Reputation | the village remembers what you do, if someone saw it | |
| 5 Fields and pens | new villages are generated with enough land | |
| 6 Finish | rain, village summary, options, balance | |

## Step 1: the village (§2, §3)
- **Goal:** a village object saved with the world, for generated and player-built villages: area, beds, residents, workers, fields, pens, vineyards, containers.
- **In:** the project itself; quick checks of the riskiest ideas; the clock that pauses when nobody is within 128 blocks; `/commonwealth`.
- **Not in:** anything that changes how villagers behave.
- **Done when:** in the full pack, `/commonwealth` gives the right counts in a generated village and in one built by hand, they survive a restart, and the cost is in budget.

## Step 2: food (§4, §5 fields, §6)
- **Goal:** the basic loop works: farmers fill their stock from real fields, everyone buys and eats, and a village without food slowly starves.
- **In:** hunger and its stages; stock, also behind the trades with players; buying; feeding by hand; farmers claiming fields, yours included unless signed; jobless
  villagers taking over; children while beds are free; vanilla's own food system switched off.
- **Also in:** the outside supply for villages without enough land (§7). Until step 5 adds that land, it keeps generated villages alive.
- **Done when:** a hand-built village with 7 plots per bed and no pen lives and fills its beds over 60 days sped up; without fields it goes weak, then dies, at the times in §5's table; a signed field is never touched.

## Step 3: animals and makers (§5 the rest)
- **Goal:** every food job of the pack works from real sources.
- **In:** pens and butchers, who always leave animals to breed; vineyards and winemakers; cooks and chefs buying ingredients; fisherman, cheesemaker, beekeeper; the data files for the
  pack's professions, from their real trades.
- **Done when:** a cook without ingredients buys them and sells dishes, and sells nothing when there are none; a butcher runs a player-built pen for 60 days without emptying it;
  the pack test finds no food seller without data.

## Step 4: reputation (§8)
- **Goal:** how you behave has consequences, and only when someone saw it.
- **In:** one number per player and village; deeds; the sight check; village containers and theft; discounts, dearer prices, refused trades, golems; prices that follow stock; a message at each
  threshold; the single "will this villager trade with this player?" check that V2's quests will use.
- **Done when:** stealing behind a wall costs nothing and in view costs 5; each threshold does what §8 says, in order; your own chests and fields never count.

## Step 5: fields and pens with new villages (§7)
- **Goal:** a newly generated village has the land it needs to feed itself.
- **In:** counting a village's beds, farmland and pens at layout time; adding fields and pens at its edge in its own materials, designed with the user; all 23 village types of the pack's village group; decide whether Katters' ocean, sky and underground villages get land.
- **Done when:** one village of each type is generated, its fields and pens stand on the ground and show in distant terrain, the same seed gives the same village, the extra
  generation cost is measured, and **none of them dies out in 60 untouched days**.

## Step 6: finish (§9, §10, §11)
- **Goal:** V1 is complete, understandable and balanced.
- **In:** shelter from rain; how weak villagers look and sound; the village summary at the bell; the four server options; a balance round after the user has played.
- **Done when:** every line of the spec is true or changed by the user, the long test passes for all village types, the budget holds with 3 villages of 30 villagers, and
  the user has played it and says so.

## Why this order
- Everything stands on the village object, so it comes first.
- Food before reputation: prices and theft need real stock to matter.
- Generation late: by then steps 2 and 3 have shown by measurement how much land a village needs. Its risk is checked early, in step 1.
- Rain last: it only sends villagers home, and nothing depends on it.

## After V1
V2: a quest before each villager trades (`BACKLOG.md`).
