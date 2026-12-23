package com.commonwealth.mod.command;

import static net.minecraft.commands.Commands.literal;

import com.commonwealth.mod.land.Piece;
import com.commonwealth.mod.village.Resident;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/** Debug command: {@code /commonwealth} tells about the village you stand in. */
public final class CommonwealthCommand {
    private CommonwealthCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(literal("commonwealth").requires(s -> s.hasPermission(2)).executes(c -> {
            CommandSourceStack s = c.getSource();
            List<String> lines = report(s.getLevel(), BlockPos.containing(s.getPosition()));
            lines.forEach(l -> s.sendSuccess(() -> Component.literal(l), false));
            return lines.size();
        })));
    }

    private static String land(String name, List<Piece> pieces, String unit) {
        long kept = pieces.stream().filter(Piece::isPrivate).count();
        return name + " " + pieces.size() + (pieces.isEmpty() ? "" : ", " + pieces.stream().mapToInt(p -> p.cells().size()).sum() + " " + unit) + (kept > 0 ? ", " + kept + " kept private by a sign" : "");
    }

    public static List<String> report(ServerLevel level, BlockPos at) {
        Villages all = Villages.of(level);
        Village v = all.at(at);
        if (v == null) return List.of("No village here (" + all.all().size() + " known in this dimension)");
        List<String> out = new ArrayList<>();
        BlockPos c = v.centre();
        out.add("Village " + v.id() + " at " + c.getX() + " " + c.getY() + " " + c.getZ() + " (" + (v.structure() == null ? "built" : "generated: " + v.structure()) + "), reaches " + v.area().span() + (v.bell() != null ? ", centred on its bell" : ", no bell"));
        Villages.Beds beds = all.beds(level, v);
        out.add("Residents " + v.residents().size() + " (" + v.residents().stream().filter(Resident::child).count() + " children)    beds " + beds.total() + ", " + beds.free() + " free");
        TreeMap<String, Integer> jobs = new TreeMap<>();
        for (Resident r : v.residents()) if (!r.child()) jobs.merge(r.profession().replace("minecraft:", ""), 1, Integer::sum);
        out.add("Jobs: " + (jobs.isEmpty() ? "nobody" : jobs.toString().replaceAll("[{}]", "").replace('=', ' ')));
        out.add(land("Fields", v.land().fields(), "plots") + "    " + land("Pens", v.land().pens(), "blocks of floor") + "    " + land("Vineyards", v.land().vineyards(), "vines"));
        if (v.structure() != null) out.add("Containers that came with it " + v.containers().size());
        return out;
    }
}
