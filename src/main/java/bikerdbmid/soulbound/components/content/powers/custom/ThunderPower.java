package bikerdbmid.soulbound.components.content.powers.custom;

import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.*;
import net.minecraft.resources.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;

import java.util.*;

public class ThunderPower extends DelayPower {
    public static final int USES_PER_ITEM = 3;
    private static List<Item> eligible;

    private static final Set<String> UNOBTAINABLE = Set.of(
            "air", "bedrock", "barrier", "light", "structure_void", "structure_block", "jigsaw",
            "command_block", "chain_command_block", "repeating_command_block", "command_block_minecart",
            "debug_stick", "knowledge_book", "spawner", "trial_spawner", "vault",
            "reinforced_deepslate", "end_portal_frame", "petrified_oak_slab", "farmland",
            "budding_amethyst", "frogspawn", "test_block", "test_instance_block");

    public ThunderPower(String id, int cooldownTicks) {
        super(id, cooldownTicks);
    }

    private static List<Item> items() {
        if (eligible == null) {
            eligible = BuiltInRegistries.ITEM.stream()
                    .filter(ThunderPower::isObtainable)
                    .toList();
        }
        return eligible;
    }

    private static boolean isObtainable(Item item) {
        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        if (!key.getNamespace().equals("minecraft")) return true;
        String path = key.getPath();
        return !UNOBTAINABLE.contains(path)
                && !path.endsWith("_spawn_egg")
                && !path.startsWith("infested_");
    }

    private static Item pick(RandomSource random, Item except) {
        List<Item> list = items();
        Item item;
        do {
            item = list.get(random.nextInt(list.size()));
        } while (item == except && list.size() > 1);
        return item;
    }

    private static void save(CompoundTag data, Item item) {
        data.putString("smiteItem", BuiltInRegistries.ITEM.getKey(item).toString());
    }

    public static Item getRequiredItem(CompoundTag data, RandomSource random) {
        Identifier id = Identifier.tryParse(data.getStringOr("smiteItem", ""));
        Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);

        if (item == null || item == Items.AIR) {
            item = pick(random, null);
            save(data, item);
            data.putInt("smiteUses", 0);
        }
        return item;
    }

    public static void registerUse(CompoundTag data, RandomSource random) {
        int uses = data.getIntOr("smiteUses", 0) + 1;
        if (uses >= USES_PER_ITEM) {
            Item current = getRequiredItem(data, random);
            save(data, pick(random, current));
            uses = 0;
        }
        data.putInt("smiteUses", uses);
    }

    @Override
    protected void doPower(Player player, CompoundTag data) {
        Item required = getRequiredItem(data, player.getRandom());
        boolean has = player.getInventory().contains(stack -> stack.is(required));
        player.sendOverlayMessage(Component.literal(has
                ? "You have the smite item."
                : "You don't have the smite item."));
    }
}