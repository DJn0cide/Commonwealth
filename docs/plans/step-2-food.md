# Step 2: food

Status: **proposed 2026-12-24, waiting for the user's yes.** No code before that. Roadmap: `../ROADMAP.md`. Spec: §4, §5 (fields), §6, the outside supply of §7.

**Goal:** the basic loop works. Farmers fill their stock from real fields, everybody buys and eats, children come while beds are free, and a village without food goes weak and then dies.

**Not in this step:** butchers, cooks and the other food jobs (step 3; until then they sell as in vanilla and feed nobody); prices, theft, golems (4); generating fields (5); rain, the
looks of a hungry villager, the server options (6).

## Rules for every milestone
- As in step 1: test first, break the code on purpose to prove the tests, one commit or more per milestone on a branch, docs in the same commit, no chunk ever loaded, under 1 ms per tick.
- Everything that takes time happens in the village's turn (`VillageTicker.turn`), so `advance` and `speed` test the real thing.
- The village knows who sells and what is left. A villager asks it and never searches.
- Test villagers must not level up cartographers or archeologists (`../BACKLOG.md`).

## Milestones

### 2.1 Hunger
- **Builds:** the bar of 20 points, 5 a day, half for children; fed, hungry, weak, starving; slower when weak; health lost and regained; feeding by hand or by throwing food; food nobody should
  live on; vanilla's own food system off for villagers.
- **New choice** *(call)*: hunger runs on the village's clock, so a villager without a village (no bed, no job block) doesn't get hungry. One you carry off in a boat won't die on the way.
- **Proved by:** unit tests for every edge between stages and for the times in the spec; game tests: weak after 3 days, empty after 4, dead after 7; a fed one heals; a loaf by hand gives 5 points;
  two villagers with vanilla food no longer have a child because of it.

### 2.2 Stock
- **Builds:** each seller's stock, saved and limited; which jobs sell and which goods are food, in data files; the farmer's trades with players draw from it, and what you sell to a farmer goes in;
  under a day of food in the village, no food for players; a dead seller's stock goes to the village; 3 days of food in a generated village, none in one you build.
- **Proved by:** buying the last bread empties the trade; the same after a restart; two players trading at once can't buy the same loaf; every farmer trade of the pack is covered or listed.

### 2.3 Buying
- **Builds:** a hungry villager asks its village for the nearest seller with stock, walks there in daytime, takes food for 2 days, eats, and goes back to its day. Tried in 1.2.
- **Proved by:** the nearest seller with stock wins, not the nearest; a sold-out or unreachable one is skipped, without trying forever; a penned-in villager doesn't block anybody; it
  works with both ServerCore slowdowns on; nobody walks off at night.

### 2.4 Who works which field
- **Builds:** farmers claim fields up to 96 plots, generated or yours, never one with a sign; a message at the first claim of a field you built; a field without a worker for a day goes to a
  jobless villager; a village with no food worker and under a day of food turns somebody who never traded into a farmer.
- **Proved by:** two farmers never share a field; put up a sign and the claim ends; a nitwit never takes one; a farmer dies and the field has a new worker a day later.

### 2.5 Farm work
- **Builds:** the farmer harvests its own field and replants; the harvest goes in the stock; wheat becomes bread; other mods' crops as far as they grow and are replanted like vanilla's.
- **Also:** growth that keeps up with a sped-up clock, or the long tests can't run.
- **Proved by:** a field's harvest equals what arrives in the stock; a trampled plot is tilled again; a player harvesting at the same time loses nothing and doubles nothing; **points per plot
  and day measured** against the 0.75 to 0.88 the spec counts on.

### 2.6 Children, and food from outside
- **Builds:** children while a bed is free and there are 3 days of food; the outside supply for generated villages without enough land: enough to live on, never to grow.
- **Proved by:** the beds fill and then it stops; break a bed and nobody is born; a supplied village neither shrinks nor grows over 30 days; land lost later brings no supply.

### 2.7 Closing the step
- **The step's test, full pack, 60 days sped up:** a hand-built village with 7 plots per bed lives and fills its beds; the same without fields goes weak and dies at the times of the spec's
  table; a signed field is never touched; the three generated villages of step 1 are alive.
- Costs on 2 cores, docs, merge question, breakdown of step 3. This is the first step worth playing: the user is asked to try it.

## What could go wrong here
1. **Trading halls.** Villagers in one make a village, so they get hungry. Without a farmer who can reach them, or you feeding them, they die about a week after their stock is gone.
2. **The balance is only calculated.** If 2.5 measures less than 0.75 points per plot and day, the plots per bed change, and the user hears it before 2.6.
3. **Sped-up tests take a shortcut.** At 100 times the speed nobody can walk to work or to the shop. Two days at normal speed are compared with two sped-up ones before the 60-day test counts.
4. **Other mods change villagers too** (Friends&Foes, ServerCore, Quark). Each milestone runs in the pack, not only alone.
5. **A crash halfway through a purchase** must not lose or double food: taking from the stock and filling the bar happen in the same tick.
