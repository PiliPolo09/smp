package uz.fightstick;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class Fight {
    private static final List<BotEntity> BOTS = new ArrayList<>();

    public static void summon(ServerPlayerEntity player, Fighters.Fighter fighter, int level) {
        removeAll(player);
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        double yaw = Math.toRadians(player.getYaw());
        double x = player.getX() - Math.sin(yaw) * 10;
        double z = player.getZ() + Math.cos(yaw) * 10;

        double y = player.getY();
        for (int h = (int) Math.floor(player.getY()) + 4; h >= (int) Math.floor(player.getY()) - 12; h--) {
            BlockPos pos = BlockPos.ofFloored(x, h, z);
            if (!world.getBlockState(pos.down()).getCollisionShape(world, pos.down()).isEmpty()
                    && world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
                    && world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()) {
                y = h;
                break;
            }
        }

        BotEntity bot = new BotEntity(FightMod.BOT, world);
        bot.refreshPositionAndAngles(x, y, z, player.getYaw() + 180, 0);
        bot.setup(player.getUuid(), Fighters.loadout(fighter, world), level);
        bot.setCustomName(Text.literal(fighter.name()));
        bot.setCustomNameVisible(true);
        if (fighter.has('i')) {
            bot.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, -1, 0, false, false));
        }
        world.spawnEntity(bot);
        BOTS.add(bot);
        player.sendMessage(Text.literal(fighter.name() + " keldi. 3 soniyadan keyin jang!"), true);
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
