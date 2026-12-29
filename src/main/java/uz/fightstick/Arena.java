package uz.fightstick;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class Arena {
    private static final List<BotEntity> BOTS = new ArrayList<>();
    public static boolean frozen = false;
    public static int level = 2; // 0 oson, 1 o'rta, 2 qiyin

    public static void summon(ServerPlayerEntity player, List<Fighter> fighters) {
        frozen = false;
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        double yaw = Math.toRadians(player.getYaw());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        for (int i = 0; i < fighters.size(); i++) {
            Fighter fighter = fighters.get(i);
            double side = (i - (fighters.size() - 1) / 2.0) * 2.0;
            double x = player.getX() + fx * 10 - fz * side;
            double z = player.getZ() + fz * 10 + fx * side;

            Kit kit = new Kit(world);
            fighter.kit().accept(kit);
            BotEntity bot = new BotEntity(FightStickMod.BOT, world);
            bot.refreshPositionAndAngles(x, floorY(world, x, player.getY(), z), z, player.getYaw() + 180, 0);
            bot.setup(player.getUuid(), fighter, kit.list, level);
            world.spawnEntity(bot);
            BOTS.add(bot);
        }
        String who = fighters.size() == 1 ? fighters.get(0).name() : fighters.size() + " fighters";
        player.sendMessage(Text.literal(who + ": fight starts in 3 seconds!"), true);
    }

    private static double floorY(ServerWorld world, double x, double startY, double z) {
        int base = (int) Math.floor(startY);
        for (int y = base + 4; y >= base - 12; y--) {
            BlockPos pos = BlockPos.ofFloored(x, y, z);
            if (!world.getBlockState(pos.down()).getCollisionShape(world, pos.down()).isEmpty()
                    && world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
                    && world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()) {
                return y;
            }
        }
        return startY;
    }

    public static void removeAll(ServerPlayerEntity player) {
        TempBlocks.clear();
        BOTS.removeIf(bot -> {
            if (bot.isRemoved()) return true;
            if (bot.isOwner(player.getUuid())) {
                bot.discard();
                return true;
            }
            return false;
        });
    }
}
