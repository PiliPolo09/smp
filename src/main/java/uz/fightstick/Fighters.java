package uz.fightstick;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.equipment.trim.ArmorTrim;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

/**
 * Harflar: s qilich, a bolta, m mace, e elitra, b kamon, t trident, w to'r,
 * h qalqon, p pearl, i ko'rinmas, c TNT cart, u zirhsiz, g sehrli olma.
 * trim: "bosh-oyoq naqshi,ko'krak-shim naqshi,material"
 */
public final class Fighters {
    public record Fighter(String name, String kit, String trim, String sword, String axe, String mace, String mace2) {
        public boolean has(char c) {
            return kit.indexOf(c) >= 0;
        }
    }

    private static Fighter f(String name, String kit) {
        return new Fighter(name, kit, "", null, null, null, null);
    }

    private static Fighter f(String name, String kit, String trim) {
        return new Fighter(name, kit, trim, null, null, null, null);
    }

    public static final String[] GROUPS = {"Protagonistlar", "Antagonistlar", "Deuteragonistlar", "Tritagonistlar", "Assassinlar"};

    public static final List<List<Fighter>> LIST = List.of(
            List.of(
                    new Fighter("Wemmbu", "samethp", "silence,silence,amethyst", null, null, "Gambit", "Crucible"),
                    new Fighter("FlameFrags", "samwhp", "rib,silence,quartz", "Fragger", "Cremator", "Incinerator", null),
                    f("ParrotX2", "samhbwp", "silence,silence,quartz"),
                    new Fighter("SpokeIsHere", "samhwpc", "rib,flow,quartz", "Sword of Spoke", null, "Vengeance", null)),
            List.of(
                    f("ClownPierce", "samhp", "flow,silence,redstone"),
                    f("Ashswag", "sipw"),
                    f("JamatoP", "scpw"),
                    f("Boosfer", "smtpw", "snout,snout,resin"),
                    f("Arachn1d", "sapw", "snout,snout,redstone"),
                    f("LettuceK", "sahp", "wayfinder,wayfinder,quartz"),
                    f("Jaden_MAN", "smtp", "rib,rib,iron"),
                    f("Antaggg", "sbc"),
                    f("Leow0ok", "saip")),
            List.of(
                    f("TheobaldTheBird", "sahtp"),
                    f("Mapicc", "sahp"),
                    new Fighter("Eggchan", "smp", "", null, null, "Crucible", null),
                    new Fighter("Lomedy", "smh", "", null, null, "Incinerator", null),
                    f("Wifies", "scwp")),
            List.of(
                    new Fighter("MinuteTech", "samp", "", "Knightfang", null, "Knightfall", null),
                    f("JumperWho", "saip"),
                    f("PrinceZam", "sabp"),
                    f("Saparata", "sahp"),
                    f("ReinaDrop", "smp"),
                    new Fighter("_slicee", "samp", "", null, null, "Vengeance", null),
                    f("Spongs", "sahp"),
                    f("Deanthebean9", "sahp")),
            List.of(
                    f("Nufuli", "sabp"), f("Unoclaf", "sabp"), f("BitOtter", "sabp"), f("NifeMC", "sabp"),
                    f("TrueArcadia", "sabp"), f("copperslab72", "sabp"), f("Derapchu", "sabp"),
                    f("CookieBunsquat", "sabp"), f("SmileyyMC", "sabp"),
                    f("ItzRealMe", "samp"),
                    f("The Wraiths", "smeitpug")));

    private final ServerWorld world;
    private final DefaultedList<ItemStack> list = DefaultedList.ofSize(41, ItemStack.EMPTY);
    private int next = 0;

    private Fighters(ServerWorld world) {
        this.world = world;
    }

    private ItemStack ench(ItemStack stack, RegistryKey<Enchantment> key, int level) {
        stack.addEnchantment(world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(key), level);
        return stack;
    }

    private static ItemStack named(ItemStack stack, String name) {
        if (name != null) stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        return stack;
    }

    private void add(ItemStack stack) {
        if (next < 36) list.set(next++, stack);
    }

    private void add(Item item, int count) {
        add(new ItemStack(item, count));
    }

    private void mace(String name) {
        ItemStack mace = named(new ItemStack(Items.MACE), name);
        if ("Crucible".equals(name) || "Incinerator".equals(name) || "Vengeance".equals(name)) {
            ench(mace, Enchantments.BREACH, 4);
            if (!"Crucible".equals(name)) ench(mace, Enchantments.WIND_BURST, 1);
        } else {
            ench(mace, Enchantments.DENSITY, 5);
            ench(mace, Enchantments.WIND_BURST, "Knightfall".equals(name) ? 3 : 1);
        }
        add(ench(mace, Enchantments.FIRE_ASPECT, 2));
    }

    private void trim(ItemStack stack, String pattern, String material) {
        var materials = world.getRegistryManager().getOrThrow(RegistryKeys.TRIM_MATERIAL);
        var patterns = world.getRegistryManager().getOrThrow(RegistryKeys.TRIM_PATTERN);
        stack.set(DataComponentTypes.TRIM, new ArmorTrim(
                materials.getOrThrow(RegistryKey.of(RegistryKeys.TRIM_MATERIAL, Identifier.ofVanilla(material))),
                patterns.getOrThrow(RegistryKey.of(RegistryKeys.TRIM_PATTERN, Identifier.ofVanilla(pattern)))));
    }

    public static DefaultedList<ItemStack> loadout(Fighter f, ServerWorld world) {
        Fighters k = new Fighters(world);
        if (!f.has('u')) {
            Item[] armor = {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS};
            String[] trim = f.trim().isEmpty() ? null : f.trim().split(",");
            for (int i = 0; i < 4; i++) {
                ItemStack piece = k.ench(new ItemStack(armor[i]), Enchantments.PROTECTION, 4);
                if (trim != null) k.trim(piece, trim[i == 0 || i == 3 ? 0 : 1], trim[2]);
                k.list.set(36 + i, piece);
            }
        }
        if (f.has('s')) k.add(k.ench(named(new ItemStack(Items.NETHERITE_SWORD), f.sword()), Enchantments.SHARPNESS, 5));
        if (f.has('a')) k.add(k.ench(named(new ItemStack(Items.NETHERITE_AXE), f.axe()), Enchantments.SHARPNESS, 5));
        if (f.has('m')) {
            k.mace(f.mace());
            if (f.mace2() != null) k.mace(f.mace2());
            k.add(Items.WIND_CHARGE, 32);
        }
        if (f.has('e')) {
            k.add(Items.ELYTRA, 1);
            k.add(Items.FIREWORK_ROCKET, 64);
        }
        if (f.has('b')) {
            k.add(k.ench(new ItemStack(Items.BOW), Enchantments.POWER, 5));
            k.add(Items.ARROW, 64);
        }
        if (f.has('t')) k.add(k.ench(named(new ItemStack(Items.TRIDENT), "Wemmbu".equals(f.name()) ? "Treasure" : null),
                Enchantments.LOYALTY, 3));
        if (f.has('w')) k.add(Items.COBWEB, 16);
        if (f.has('p')) k.add(Items.ENDER_PEARL, 16);
        if (f.has('c')) {
            for (int i = 0; i < 6; i++) k.add(Items.TNT_MINECART, 1);
            k.add(Items.RAIL, 16);
        }
        if (f.has('g')) k.add(Items.ENCHANTED_GOLDEN_APPLE, 4);
        k.add(Items.GOLDEN_APPLE, 16);
        for (int i = 0; i < 2; i++) {
            k.add(named(new ItemStack(Items.TOTEM_OF_UNDYING), "SpokeIsHere".equals(f.name()) ? "Totem of Null" : null));
        }
        k.list.set(40, new ItemStack(f.has('h') ? Items.SHIELD : Items.TOTEM_OF_UNDYING));
        return k.list;
    }
}
