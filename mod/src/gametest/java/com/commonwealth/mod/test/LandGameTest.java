package com.commonwealth.mod.test;

import com.commonwealth.mod.land.Piece;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Milestone 1.5. Each test is alone in its batch: they share one list of villages. */
public final class LandGameTest implements FabricGameTest {
    private static final BlockState PLOT = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7);

    /** A platform and a village on it, started by a villager that isn't in the world. */
    private static Village village(GameTestHelper h) { return village(h, h.absolutePos(new BlockPos(3, 2, 3))); }

    private static Village village(GameTestHelper h, BlockPos home) {
        Villages all = Villages.of(h.getLevel());
        all.all().forEach(all::forget);
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) h.setBlock(x, 1, z, Blocks.STONE);
        Villager v = EntityType.VILLAGER.create(h.getLevel());
        v.moveTo(home.getX() + .5, home.getY(), home.getZ() + .5);
        v.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(h.getLevel().dimension(), home));
        all.update(v);
        return all.of(v.getUUID());
    }

    private static void plots(GameTestHelper h, int x0, int x1, int z0, int z1, BlockState s) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) h.setBlock(new BlockPos(x, 1, z), s); }

    /** Only the land of this test: what earlier tests built still stands nearby, and the village sees that too. */
    private static List<Piece> mine(GameTestHelper h, List<Piece> pieces) {
        BoundingBox box = BoundingBox.fromCorners(h.absolutePos(BlockPos.ZERO), h.absolutePos(new BlockPos(7, 7, 7)));
        return pieces.stream().filter(p -> p.cells().stream().anyMatch(c -> box.isInside(c.x(), c.y(), c.z()))).toList();
    }

    /** The game walls each test in, which would make the ground around a pen a closed space as well. */
    private static void openTheTestsWalls(GameTestHelper h) { for (int y = 0; y < 8; y++) for (int z = 0; z < 8; z++) h.setBlock(-1, y, z, Blocks.AIR); }

    private static void sizes(GameTestHelper h, List<Piece> pieces, Integer... want) {
        List<Integer> are = mine(h, pieces).stream().map(p -> p.cells().size()).sorted().toList();
        h.assertTrue(are.equals(List.of(want)), "sizes are " + are + ", not " + List.of(want));
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_field", timeoutTicks = 600)
    public void aFieldIsBuiltEnlargedSplitAndRemoved(GameTestHelper h) {
        Village v = village(h);
        int[] id = new int[2];
        h.startSequence().thenExecute(() -> plots(h, 1, 2, 1, 5, PLOT))
                .thenWaitUntil(() -> sizes(h, v.land().fields(), 10))
                .thenExecute(() -> { id[0] = mine(h, v.land().fields()).getFirst().id(); id[1] = Villages.of(h.getLevel()).landWork().groupings(); plots(h, 3, 5, 1, 5, PLOT); })
                .thenWaitUntil(() -> sizes(h, v.land().fields(), 25))
                .thenExecute(() -> {
                    h.assertTrue(mine(h, v.land().fields()).getFirst().id() == id[0], "it became another field");
                    h.assertTrue(Villages.of(h.getLevel()).landWork().groupings() == id[1] + 1, "15 plots at once were worked out more than once");
                    plots(h, 2, 2, 1, 5, Blocks.STONE.defaultBlockState());
                })
                .thenWaitUntil(() -> sizes(h, v.land().fields(), 5, 15))
                .thenExecute(() -> {
                    for (Piece p : mine(h, v.land().fields())) h.assertTrue((p.id() == id[0]) == (p.cells().size() == 15), "the bigger part should keep the number");
                    plots(h, 1, 5, 1, 5, Blocks.STONE.defaultBlockState());
                })
                .thenWaitUntil(() -> sizes(h, v.land().fields())).thenSucceed();
    }

    private static void pen(GameTestHelper h) {
        openTheTestsWalls(h);
        plots(h, 2, 5, 2, 3, Blocks.GRASS_BLOCK.defaultBlockState());      // half of the floor
        for (int x = 1; x <= 6; x++) for (int z = 1; z <= 6; z++) if (x == 1 || z == 1 || x == 6 || z == 6) h.setBlock(x, 2, z, Blocks.OAK_FENCE);
        h.setBlock(new BlockPos(3, 2, 1), Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.NORTH));
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_pen", timeoutTicks = 800)
    public void aPenIsClosedOpenedAndMended(GameTestHelper h) {
        Village v = village(h);
        BlockPos gate = new BlockPos(3, 2, 1);
        h.startSequence().thenExecute(() -> pen(h))
                .thenWaitUntil(() -> sizes(h, v.land().pens(), 16))
                .thenExecute(() -> h.setBlock(gate, h.getBlockState(gate).setValue(FenceGateBlock.OPEN, true)))
                .thenIdle(45).thenExecute(() -> sizes(h, v.land().pens(), 16))
                .thenExecute(() -> h.setBlock(1, 2, 3, Blocks.AIR))
                .thenWaitUntil(() -> sizes(h, v.land().pens()))
                .thenExecute(() -> { h.setBlock(1, 2, 3, Blocks.COBBLESTONE); h.setBlock(1, 3, 3, Blocks.COBBLESTONE); })
                .thenWaitUntil(() -> sizes(h, v.land().pens(), 16))
                .thenExecute(() -> h.setBlock(gate, Blocks.OAK_FENCE))
                .thenWaitUntil(() -> sizes(h, v.land().pens())).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_room", timeoutTicks = 600)
    public void aRoomWithAGateIsNoPenUntilHalfItsFloorIsEarth(GameTestHelper h) {
        Village v = village(h);
        h.startSequence().thenExecute(() -> { pen(h); h.setBlock(2, 1, 2, Blocks.OAK_PLANKS); })
                .thenIdle(60).thenExecute(() -> sizes(h, v.land().pens()))
                .thenExecute(() -> h.setBlock(2, 1, 2, Blocks.COARSE_DIRT))
                .thenWaitUntil(() -> sizes(h, v.land().pens(), 16)).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_sign", timeoutTicks = 600)
    public void aSignKeepsFieldAndPenPrivate(GameTestHelper h) {
        Village v = village(h);
        BlockPos onFence = new BlockPos(3, 2, 7), byField = new BlockPos(2, 2, 3);
        h.startSequence().thenExecute(() -> { pen(h); h.setBlock(new BlockPos(3, 1, 4), PLOT); })
                .thenWaitUntil(() -> { sizes(h, v.land().pens(), 16); sizes(h, v.land().fields(), 1); h.assertFalse(mine(h, v.land().pens()).getFirst().isPrivate(), "private without a sign"); })
                .thenExecute(() -> h.setBlock(onFence, Blocks.OAK_WALL_SIGN))
                .thenWaitUntil(() -> { h.assertTrue(mine(h, v.land().pens()).getFirst().isPrivate(), "the sign on the fence"); h.assertFalse(mine(h, v.land().fields()).getFirst().isPrivate(), "that sign is too far from the field"); })
                .thenExecute(() -> { h.setBlock(onFence, Blocks.AIR); h.setBlock(byField, Blocks.OAK_SIGN); })
                .thenWaitUntil(() -> h.assertTrue(mine(h, v.land().fields()).getFirst().isPrivate(), "the sign beside the field"))
                .thenExecute(() -> h.setBlock(byField, Blocks.AIR))
                .thenWaitUntil(() -> { h.assertFalse(mine(h, v.land().pens()).getFirst().isPrivate(), "the sign is gone"); h.assertFalse(mine(h, v.land().fields()).getFirst().isPrivate(), "the sign is gone"); }).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_own_sign", timeoutTicks = 600)
    public void aSignThatCameWithTheVillageKeepsNothingPrivate(GameTestHelper h) {
        Village v = village(h);
        BlockPos sign = new BlockPos(2, 2, 3);
        v.land().addOwnSign(h.absolutePos(sign));
        h.startSequence().thenExecute(() -> { h.setBlock(new BlockPos(3, 1, 3), PLOT); h.setBlock(sign, Blocks.OAK_SIGN); })
                .thenIdle(45).thenExecute(() -> h.assertFalse(mine(h, v.land().fields()).getFirst().isPrivate(), "the village's own sign counted"))
                .thenExecute(() -> Villages.of(h.getLevel()).placed(h.absolutePos(sign)))
                .thenWaitUntil(() -> h.assertTrue(mine(h, v.land().fields()).getFirst().isPrivate(), "a player put one in its place")).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_daily", timeoutTicks = 600)
    public void theDailyCheckFindsWhatWasMissed(GameTestHelper h) {
        Village v = village(h);
        BlockPos gone = h.absolutePos(new BlockPos(1, 1, 1));
        h.startSequence().thenExecute(() -> plots(h, 1, 4, 1, 1, PLOT)).thenWaitUntil(() -> sizes(h, v.land().fields(), 4))
                .thenExecute(() -> {     // past Level.setBlock, so nobody is told
                    var chunk = h.getLevel().getChunkAt(gone);
                    chunk.getSection(chunk.getSectionIndex(gone.getY())).setBlockState(gone.getX() & 15, gone.getY() & 15, gone.getZ() & 15, Blocks.STONE.defaultBlockState());
                })
                .thenIdle(45).thenExecute(() -> {
                    sizes(h, v.land().fields(), 4);
                    long later = h.getLevel().getGameTime() / 20 * 20 + 24020;
                    for (int i = 0; i < 40; i++) Villages.of(h.getLevel()).landWork().tick(h.getLevel(), later + i * 20L);
                    sizes(h, v.land().fields(), 3);
                }).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_found", timeoutTicks = 600)
    public void landThatWasThereBeforeTheVillageIsFound(GameTestHelper h) {
        Villages all = Villages.of(h.getLevel());
        all.all().forEach(all::forget);
        Village[] v = new Village[1];
        h.startSequence().thenExecute(() -> {
            for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) h.setBlock(x, 1, z, Blocks.STONE);
            plots(h, 0, 0, 0, 3, PLOT);
            pen(h);
        }).thenIdle(25)
                .thenExecute(() -> {
                    Villager w = EntityType.VILLAGER.create(h.getLevel());
                    BlockPos home = h.absolutePos(new BlockPos(3, 2, 3));
                    w.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(h.getLevel().dimension(), home));
                    all.update(w);
                    v[0] = all.of(w.getUUID());
                })
                .thenWaitUntil(() -> { sizes(h, v[0].land().fields(), 4); sizes(h, v[0].land().pens(), 16); })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "land_unloaded")
    public void landInUnloadedChunksStaysKnown(GameTestHelper h) {
        BlockPos far = h.absolutePos(new BlockPos(5000, 2, 0));
        Village v = village(h, far);
        Villages all = Villages.of(h.getLevel());
        CompoundTag saved = all.save(new CompoundTag(), h.getLevel().registryAccess());
        CompoundTag land = saved.getList("villages", Tag.TAG_COMPOUND).getCompound(0).getCompound("land");
        // two rows with a water channel between them, known from an earlier visit
        land.putLongArray("farmland", new long[]{far.asLong(), far.east().asLong(), far.south(2).asLong(), far.south(2).east().asLong()});
        CompoundTag field = new CompoundTag();
        field.putInt("id", 7);
        field.putString("kind", "field");
        field.putLongArray("cells", land.getLongArray("farmland"));
        ListTag pieces = new ListTag();
        pieces.add(field);
        land.put("pieces", pieces);
        Villages back = Villages.load(saved, h.getLevel().registryAccess());
        Village w = back.at(far);
        back.landWork().checkAgain(h.getLevel(), w);
        for (int i = 0; i < 40; i++) back.landWork().tick(h.getLevel(), i * 20L);
        h.assertTrue(w.land().fields().size() == 1 && w.land().fields().getFirst().id() == 7 && w.land().fields().getFirst().cells().size() == 4, "the field changed: " + w.land().fields());
        h.assertTrue(h.getLevel().getChunkSource().getChunkNow(far.getX() >> 4, far.getZ() >> 4) == null, "a chunk was loaded for it");
        // and it is all there after saving
        CompoundTag again = back.save(new CompoundTag(), h.getLevel().registryAccess());
        Villages third = Villages.load(again, h.getLevel().registryAccess());
        h.assertTrue(third.save(new CompoundTag(), h.getLevel().registryAccess()).equals(again) && third.at(far).land().fields().equals(w.land().fields()), "not the same after loading");
        h.assertTrue(v.land().fields().isEmpty(), "the first one never saw any");
        h.succeed();
    }
}
