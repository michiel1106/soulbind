package bikerdbmid.soulbound.components.content.powers.custom;

import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

import java.util.*;

public class CookPower extends DelayPower {

    public CookPower(String id, int cooldownTicks) {
        super(id, cooldownTicks);
    }

    @Override
    protected void doPower(Player player, CompoundTag data) {
        if (!(player.level() instanceof ServerLevel level)) return;

        Inventory inv = player.getInventory();
        boolean cookedAny = false;

        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;

            SingleRecipeInput input = new SingleRecipeInput(stack);
            Optional<RecipeHolder<SmeltingRecipe>> recipe =
                    level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level);
            if (recipe.isEmpty()) continue;

            ItemStack out = recipe.get().value().assemble(input);
            if (out.isEmpty()) continue;

            int total = out.getCount() * stack.getCount();
            int max = out.getMaxStackSize();
            inv.setItem(i, out.copyWithCount(Math.min(total, max)));
            if (total > max) {
                player.getInventory().placeItemBackInInventory(out.copyWithCount(total - max));
            }
            cookedAny = true;
        }

        if (cookedAny) {
            level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }
}