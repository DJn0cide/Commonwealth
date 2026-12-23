package com.commonwealth.mod.village;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.npc.Villager;

/** What a village knows about one villager. Bed and job block may each be missing (null). */
public record Resident(UUID id, BlockPos home, BlockPos job, String profession, boolean child) {
    static Resident of(Villager v, BlockPos home, BlockPos job) {
        return new Resident(v.getUUID(), home, job, BuiltInRegistries.VILLAGER_PROFESSION.getKey(v.getVillagerData().getProfession()).toString(), v.isBaby());
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putUUID("id", id);
        if (home != null) t.put("home", NbtUtils.writeBlockPos(home));
        if (job != null) t.put("job", NbtUtils.writeBlockPos(job));
        t.putString("profession", profession);
        t.putBoolean("child", child);
        return t;
    }

    static Optional<Resident> load(CompoundTag t) {
        if (!t.hasUUID("id") || t.getString("profession").isEmpty()) return Optional.empty();
        return Optional.of(new Resident(t.getUUID("id"), NbtUtils.readBlockPos(t, "home").orElse(null), NbtUtils.readBlockPos(t, "job").orElse(null), t.getString("profession"), t.getBoolean("child")));
    }
}
