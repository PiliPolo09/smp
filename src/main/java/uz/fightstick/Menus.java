package uz.fightstick;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class Menus {
    private static ItemStack icon(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        return stack;
    }

    /** group = -1 bo'lsa bosh menyu. */
    public static void openMain(ServerPlayerEntity player) {
        open(player, -1);
    }

    private static void open(ServerPlayerEntity player, int group) {
        String title = group < 0 ? "Fight Stick" : Fighter.GROUPS[group];
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> new Menu(syncId, inv, group), Text.literal(title)));
    }

    static class Menu extends GenericContainerScreenHandler {
        private final int group;
        private final SimpleInventory buttons;

        Menu(int syncId, PlayerInventory playerInventory, int group) {
            this(syncId, playerInventory, group, new SimpleInventory(27));
        }

        private Menu(int syncId, PlayerInventory playerInventory, int group, SimpleInventory buttons) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, playerInventory, buttons, 3);
            this.group = group;
            this.buttons = buttons;
            draw();
        }

        private List<Fighter> members() {
            return Fighter.ALL.stream().filter(f -> f.group() == group).toList();
        }

        private void draw() {
            for (int i = 0; i < 27; i++) buttons.setStack(i, icon(Items.GRAY_STAINED_GLASS_PANE, " "));
            if (group < 0) {
                for (int i = 0; i < 5; i++) buttons.setStack(11 + i, icon(Fighter.GROUP_ICONS[i], Fighter.GROUPS[i]));
                String levelName = Arena.level == 0 ? "Easy" : Arena.level == 1 ? "Medium" : "Hard";
                Item sword = Arena.level == 0 ? Items.WOODEN_SWORD : Arena.level == 1 ? Items.IRON_SWORD : Items.NETHERITE_SWORD;
                buttons.setStack(21, icon(sword, "Difficulty: " + levelName));
                buttons.setStack(22, icon(Items.CLOCK, Arena.frozen ? "Resume" : "Pause"));
                buttons.setStack(23, icon(Items.BARRIER, "Remove all fighters"));
            } else {
                List<Fighter> list = members();
                for (int i = 0; i < list.size(); i++) buttons.setStack(i, icon(list.get(i).icon(), list.get(i).name()));
                buttons.setStack(18, icon(Items.ARROW, "Back"));
                buttons.setStack(26, icon(Items.DRAGON_HEAD, "Fight the whole group"));
            }
        }

        @Override
        public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity player) {
            if (!(player instanceof ServerPlayerEntity serverPlayer) || slot < 0 || slot >= 27) return;
            if (action != SlotActionType.PICKUP && action != SlotActionType.QUICK_MOVE) return;
            if (group < 0) {
                if (slot >= 11 && slot <= 15) {
                    open(serverPlayer, slot - 11);
                    return;
                }
                if (slot == 21) Arena.level = (Arena.level + 1) % 3;
                else if (slot == 22) Arena.frozen = !Arena.frozen;
                else if (slot == 23) Arena.removeAll(serverPlayer);
                else return;
                draw();
                sendContentUpdates();
                return;
            }
            if (slot == 18) {
                open(serverPlayer, -1);
                return;
            }
            List<Fighter> list = members();
            if (slot == 26) {
                serverPlayer.closeHandledScreen();
                Arena.summon(serverPlayer, list);
            } else if (slot < list.size()) {
                serverPlayer.closeHandledScreen();
                Arena.summon(serverPlayer, List.of(list.get(slot)));
            }
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }
    }
}
