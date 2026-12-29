package uz.fightstick;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class FightMod implements ModInitializer {
    public static final String ID = "fightstick";
    public static Item STICK;
    public static EntityType<BotEntity> BOT;

    @Override
    public void onInitialize() {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(ID, "fight_stick"));
        STICK = Registry.register(Registries.ITEM, itemKey,
                new StickItem(new Item.Settings().registryKey(itemKey).maxCount(1)));

        RegistryKey<EntityType<?>> botKey = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(ID, "fighter"));
        BOT = Registry.register(Registries.ENTITY_TYPE, botKey,
                EntityType.Builder.create(BotEntity::new, SpawnGroup.MONSTER)
                        .dimensions(0.6f, 1.8f)
                        .maxTrackingRange(10)
                        .disableSaving()
                        .build(botKey));
        FabricDefaultAttributeRegistry.register(BOT, BotEntity.attributes());

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(STICK));
        ServerTickEvents.END_SERVER_TICK.register(TempBlocks::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> TempBlocks.clear());

        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
                CommandManager.literal("fightstick")
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            player.getInventory().insertStack(new ItemStack(STICK));
                            return 1;
                        })
                        .then(CommandManager.literal("stop").executes(context -> {
                            Fight.removeAll(context.getSource().getPlayerOrThrow());
                            return 1;
                        }))));
    }
}
