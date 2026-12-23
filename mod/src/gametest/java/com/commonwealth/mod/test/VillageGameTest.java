package com.commonwealth.mod.test;

import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import java.io.File;
import java.nio.file.Files;
import java.util.UUID;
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
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.DimensionDataStorage;

/** Milestone 1.3. Each test is alone in its batch: they share one world and so one list of villages. */
public final class VillageGameTest implements FabricGameTest {
    private static Villages fresh(GameTestHelper h) {
        Villages all = Villages.of(h.getLevel());
        all.all().forEach(all::forget);
        return all;
    }

    /** A villager that exists only for the village: never added to the world. */
    private static Villager with(GameTestHelper h, BlockPos home, BlockPos job, BlockPos bell) {
        Villager v = EntityType.VILLAGER.create(h.getLevel());
        BlockPos at = home != null ? home : job;
        v.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5);
        remember(h, v, MemoryModuleType.HOME, home);
        remember(h, v, MemoryModuleType.JOB_SITE, job);
        remember(h, v, MemoryModuleType.MEETING_POINT, bell);
        return v;
    }

    private static void remember(GameTestHelper h, Villager v, MemoryModuleType<GlobalPos> what, BlockPos p) {
        if (p == null) v.getBrain().eraseMemory(what); else v.getBrain().setMemory(what, GlobalPos.of(h.getLevel().dimension(), p));
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "village_real", timeoutTicks = 1200)
    public void twoBedsAndTwoVillagersMakeOneVillage(GameTestHelper h) {
        Villages all = fresh(h);
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) {
            h.setBlock(x, 1, z, Blocks.STONE);
            if (x == 0 || z == 0 || x == 7 || z == 7) for (int y = 2; y < 4; y++) h.setBlock(x, y, z, Blocks.GLASS);
        }
        for (int x : new int[]{2, 5}) {
            var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
            h.setBlock(new BlockPos(x, 2, 2), bed.setValue(BedBlock.PART, BedPart.HEAD));
            h.setBlock(new BlockPos(x, 2, 3), bed.setValue(BedBlock.PART, BedPart.FOOT));
        }
        Villager a = h.spawn(EntityType.VILLAGER, 3, 2, 5), b = h.spawn(EntityType.VILLAGER, 4, 2, 5);
        h.startSequence().thenWaitUntil(() -> {
            h.assertTrue(all.all().size() == 1, "villages: " + all.all().size());
            Village v = all.all().getFirst();
            h.assertTrue(v.residents().size() == 2, "residents: " + v.residents().size());
            h.assertTrue(v.residents().stream().map(r -> r.home()).distinct().count() == 2, "they share a bed");
            h.assertTrue(all.at(h.absolutePos(new BlockPos(4, 2, 4))) == v, "the houses are not in it");
            var beds = all.beds(h.getLevel(), v);
            h.assertTrue(beds.total() == 2 && beds.free() == 0, "beds: " + beds);
            var report = com.commonwealth.mod.command.CommonwealthCommand.report(h.getLevel(), v.centre());
            h.assertTrue(report.size() == 4 && report.get(1).equals("Residents 2 (0 children)    beds 2, 0 free"), "report: " + report);
        }).thenExecute(a::kill).thenWaitUntil(() -> {
            h.assertTrue(all.of(a.getUUID()) == null, "the dead still live here");
            h.assertTrue(all.all().getFirst().residents().size() == 1, "one should be left");
        }).thenExecute(b::discard).thenExecute(() -> h.assertTrue(all.all().getFirst().residents().isEmpty(), "a removed villager still lives here")).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "village_two")
    public void aGroupFarAwayMakesAnother(GameTestHelper h) {
        Villages all = fresh(h);
        BlockPos p = h.absolutePos(BlockPos.ZERO), q = p.east(200);
        Villager a = with(h, p, null, null), b = with(h, p.east(10), null, null), c = with(h, q, null, null), smith = with(h, null, q.south(5), null);
        for (Villager v : new Villager[]{a, b, c, smith}) all.update(v);
        h.assertTrue(all.all().size() == 2, "villages: " + all.all().size());
        h.assertTrue(all.of(a.getUUID()) == all.of(b.getUUID()) && all.of(c.getUUID()) == all.of(smith.getUUID()), "wrong groups");
        h.assertTrue(all.at(p.east(100)) == null, "the land between belongs to nobody");
        // b moves over, a loses its bed but stays, then walks away
        remember(h, b, MemoryModuleType.HOME, q.east(8)); all.update(b);
        h.assertTrue(all.of(b.getUUID()) == all.at(q) && all.at(p).residents().size() == 1, "b did not move");
        remember(h, a, MemoryModuleType.HOME, null); all.update(a);
        h.assertTrue(all.of(a.getUUID()) == all.at(p), "without a bed it still lives where it stands");
        a.moveTo(p.getX() + 100, p.getY(), p.getZ()); all.update(a);
        h.assertTrue(all.of(a.getUUID()) == null, "gone, but still on the list");
        h.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "village_grow")
    public void itGrowsAndTheBellIsItsCentre(GameTestHelper h) {
        Villages all = fresh(h);
        BlockPos p = h.absolutePos(BlockPos.ZERO);
        Villager a = with(h, p, null, null), b = with(h, p.east(60), null, null);
        all.update(a); all.update(b);
        Village v = all.at(p);
        h.assertTrue(all.all().size() == 1 && v.area().span() == 76, "area " + v.area());
        BlockPos bell = p.east(30).above(3);
        remember(h, a, MemoryModuleType.MEETING_POINT, bell); all.update(a);
        h.assertTrue(v.centre().equals(bell), "centre " + v.centre().toShortString());
        h.assertTrue(all.of(a.getUUID()) == v && all.of(b.getUUID()) == v && all.all().size() == 1, "the move lost somebody");
        h.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "village_hall")
    public void aTradingHallIsOneVillageAndSurvivesItsBell(GameTestHelper h) {
        Villages all = fresh(h);
        BlockPos p = h.absolutePos(BlockPos.ZERO), bell = p.east(5);
        Villager[] hall = new Villager[20];
        for (int i = 0; i < hall.length; i++) all.update(hall[i] = with(h, null, p.east(i), bell));
        Village v = all.at(p);
        h.assertTrue(all.all().size() == 1 && v.residents().size() == 20 && v.centre().equals(bell), "villages " + all.all().size() + ", residents " + v.residents().size());
        // the bell is broken: nobody remembers one any more
        for (Villager w : hall) { remember(h, w, MemoryModuleType.MEETING_POINT, null); all.update(w); }
        h.assertTrue(all.all().equals(java.util.List.of(v)) && v.residents().size() == 20 && v.centre().equals(bell), "it fell apart without its bell");
        // a new one somewhere else takes over
        for (Villager w : hall) { remember(h, w, MemoryModuleType.MEETING_POINT, p.south(6)); all.update(w); }
        h.assertTrue(v.centre().equals(p.south(6)) && v.residents().size() == 20, "centre " + v.centre());
        h.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "village_save")
    public void everythingIsTheSameAfterSavingAndLoading(GameTestHelper h) throws java.io.IOException {
        Villages all = fresh(h);
        BlockPos p = h.absolutePos(BlockPos.ZERO);
        Villager a = with(h, p, p.east(3), p.north(4)), child = with(h, p.east(60), null, null), c = with(h, p.east(300), null, null);
        child.setAge(-24000);
        for (Villager v : new Villager[]{a, child, c}) all.update(v);
        CompoundTag saved = all.save(new CompoundTag(), h.getLevel().registryAccess());
        // through a real file, the way the game does it
        File dir = Files.createTempDirectory("cw-villages").toFile();
        var fixer = h.getLevel().getServer().getFixerUpper();
        DimensionDataStorage out = new DimensionDataStorage(dir, fixer, h.getLevel().registryAccess());
        out.set(Villages.FILE, all); all.setDirty(); out.save();
        Villages back = new DimensionDataStorage(dir, fixer, h.getLevel().registryAccess()).get(Villages.FACTORY, Villages.FILE);
        h.assertTrue(back != null && back.save(new CompoundTag(), h.getLevel().registryAccess()).equals(saved), "not the same after loading");
        h.assertTrue(back.of(child.getUUID()) == back.at(p) && back.all().size() == 2, "residents are not found after loading");
        // broken entries are left out, the rest survives
        ListTag list = saved.getList("villages", Tag.TAG_COMPOUND);
        int lost = list.getCompound(1).getInt("id");
        list.getCompound(1).remove("radius");
        list.getCompound(0).getList("residents", Tag.TAG_COMPOUND).add(new CompoundTag());
        Villages mended = Villages.load(saved, h.getLevel().registryAccess());
        h.assertTrue(mended.all().size() == 1 && mended.all().getFirst().residents().size() == 2, "broken entries: " + mended.all().size());
        Villager d = with(h, p.east(900), null, null); mended.update(d);
        h.assertTrue(mended.of(d.getUUID()).id() > lost && mended.of(UUID.randomUUID()) == null, "a number was used twice");
        h.succeed();
    }
}
