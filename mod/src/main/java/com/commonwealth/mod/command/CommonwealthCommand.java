package com.commonwealth.mod.command;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.commonwealth.core.Cell;
import com.commonwealth.mod.land.Piece;
import com.commonwealth.mod.village.Resident;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.VillageTicker;
import com.commonwealth.mod.village.Villages;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.AABB;

/** Debug commands: {@code /commonwealth} tells about the village you stand in, {@code advance <days>} lets it live through that time now, {@code speed <times>} makes village time faster. */
public final class CommonwealthCommand {
    private CommonwealthCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(literal("commonwealth").requires(s -> s.hasPermission(2)).executes(c -> {
            CommandSourceStack s = c.getSource();
            List<String> lines = report(s.getLevel(), BlockPos.containing(s.getPosition()));
            lines.forEach(l -> s.sendSuccess(() -> Component.literal(l), false));
            return lines.size();
        }).then(literal("advance").then(argument("days", IntegerArgumentType.integer(1, 100)).executes(c -> {
            CommandSourceStack s = c.getSource();
            Village v = Villages.of(s.getLevel()).at(BlockPos.containing(s.getPosition()));
            if (v == null) { s.sendFailure(Component.literal("No village here")); return 0; }
            Villages.of(s.getLevel()).ticker().advance(s.getLevel(), v, IntegerArgumentType.getInteger(c, "days"));
            s.sendSuccess(() -> Component.literal("Village " + v.id() + " is now at day " + v.clock().day()), true);
            return 1;
        }))).then(literal("speed").then(argument("times", IntegerArgumentType.integer(1, VillageTicker.MAX_SPEED)).executes(c -> {
            CommandSourceStack s = c.getSource();
            int times = IntegerArgumentType.getInteger(c, "times");
            Villages.of(s.getLevel()).ticker().speed(times);
            s.sendSuccess(() -> Component.literal("Village time in this dimension passes " + times + " times as fast, until the server stops"), true);
            return times;
        })))));
    }

    private static String land(String name, List<Piece> pieces, String unit) {
        long kept = pieces.stream().filter(Piece::isPrivate).count();
        return name + " " + pieces.size() + (pieces.isEmpty() ? "" : ", " + pieces.stream().mapToInt(p -> p.cells().size()).sum() + " " + unit) + (kept > 0 ? ", " + kept + " kept private by a sign" : "");
    }

    /** Animals standing in a pen, as far as it is loaded. */
    private static int animals(ServerLevel level, Piece pen) {
        AABB box = null;
        for (Cell c : pen.cells()) { AABB b = new AABB(new BlockPos(c.x(), c.y(), c.z())); box = box == null ? b : box.minmax(b); }
        return level.getEntitiesOfClass(Animal.class, box.inflate(0, 1, 0), a -> { BlockPos p = a.blockPosition(); return pen.cells().contains(new Cell(p.getX(), p.getY(), p.getZ())); }).size();
    }

    public static List<String> report(ServerLevel level, BlockPos at) {
        Villages all = Villages.of(level);
        Village v = all.at(at);
        if (v == null) return List.of("No village here (" + all.all().size() + " known in this dimension)");
        List<String> out = new ArrayList<>();
        BlockPos c = v.centre();
        out.add("Village " + v.id() + " at " + c.getX() + " " + c.getY() + " " + c.getZ() + " (" + (v.structure() == null ? "built" : "generated: " + v.structure()) + "), reaches " + v.area().span() + (v.bell() != null ? ", centred on its bell" : ", no bell"));
        out.add((VillageTicker.awake(level, v) ? "Awake" : "Asleep") + ", day " + v.clock().day() + (all.ticker().speed() > 1 ? ", time passes " + all.ticker().speed() + " times as fast" : ""));
        Villages.Beds beds = all.beds(level, v);
        out.add("Residents " + v.residents().size() + " (" + v.residents().stream().filter(Resident::child).count() + " children)    beds " + beds.total() + ", " + beds.free() + " free");
        TreeMap<String, Integer> jobs = new TreeMap<>();
        for (Resident r : v.residents()) if (!r.child()) jobs.merge(r.profession().replace("minecraft:", ""), 1, Integer::sum);
        out.add("Jobs: " + (jobs.isEmpty() ? "nobody" : jobs.toString().replaceAll("[{}]", "").replace('=', ' ')));
        out.add(land("Fields", v.land().fields(), "plots") + "    " + land("Pens", v.land().pens(), "blocks of floor") + (v.land().pens().isEmpty() ? "" : ", " + v.land().pens().stream().mapToInt(p -> animals(level, p)).sum() + " animals") + "    " + land("Vineyards", v.land().vineyards(), "vines"));
        if (v.structure() != null) out.add("Containers that came with it " + v.containers().size());
        return out;
    }
}
