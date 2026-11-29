package bikerdbmid.soulbound.components.content.effect;

import bikerdbmid.soulbound.*;
import bikerdbmid.soulbound.components.content.buffs.ModBuffs;
import bikerdbmid.soulbound.components.content.debuffs.ModDebuffs;
import bikerdbmid.soulbound.components.content.effect.custom.Effect;
import bikerdbmid.soulbound.components.content.powers.ModPowers;
import com.mojang.authlib.minecraft.client.*;
import net.minecraft.core.component.*;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class ModEffects {
    private static final Map<String, Effect> effectMap = new HashMap<>();

    public static Effect EMPTY = register(new Effect("empty"));


    public static Effect FEATHER = register(
            new Effect("feather")
                    .withItem(Items.FEATHER::getDefaultInstance)

                    .withBuff(ModBuffs.JUMP_BOOST_2)
                    .withBuff(ModBuffs.SWIFTNESS_2)

                    .withDebuff(ModDebuffs.SLOW_FALLING_1)
                    .withDebuff(ModDebuffs.SLOWNESS_LOW_1)
                    .withDebuff(ModDebuffs.SLOWNESS_MEDIUM_2)
                    .withDebuff(ModDebuffs.SLOWNESS_HIGH_3)

                    .withPower(ModPowers.DASH)
    );

    public static Effect POISON = register(
            new Effect("poison")
                    .withIdentifier(Identifier.fromNamespaceAndPath("minecraft", "textures/mob_effect/poison"))

                    .withBuff(ModBuffs.REGENERATION_1)
                    .withBuff(ModBuffs.ABSORPTION_2_HEARTS)

                    .withDebuff(ModDebuffs.REGEN_ON_SWORD_HIT_MEDIUM)
                    .withDebuff(ModDebuffs.REGEN_ON_SWORD_HIT_HIGH)
                    .withDebuff(ModDebuffs.POISON_1)

    );

    public static Effect FROZEN = register(
            new Effect("frozen")
                    .withIdentifier(SoulBound.id("textures/effect/icon/frozen"))

                    .withBuff(ModBuffs.RESISTANCE_1)
                    .withBuff(ModBuffs.NIGHT_VISION_1)
                    .withBuff(ModBuffs.FROZEN_PUNCH)

                    .withDebuff(ModDebuffs.SLOWNESS_LOW_2)
                    .withDebuff(ModDebuffs.SLOWNESS_MEDIUM_3)
                    .withDebuff(ModDebuffs.SLOWNESS_HIGH_4)

                    .withDebuff(ModDebuffs.FREEZING)

                    .withPower(ModPowers.FROSTWALKER)


    );

    public static Effect GROWTH = register(
            new Effect("growth")
                    .withIdentifier(SoulBound.id("textures/effect/icon/growth"))

                    .withBuff(ModBuffs.SATURATION_1)
                    .withBuff(ModBuffs.PLENTIFUL_CROPS)
                    .withBuff(ModBuffs.CROP_GROWTH)

                    .withDebuff(ModDebuffs.HUNGER_LOW_1)
                    .withDebuff(ModDebuffs.HUNGER_MEDIUM_2)

                    .withDebuff(ModDebuffs.BECOME_TALLER_LOW)
                    .withDebuff(ModDebuffs.BECOME_TALLER_MEDIUM)
                    .withDebuff(ModDebuffs.BECOME_TALLER_HIGH)

                    .withPower(ModPowers.MANGROVE_SHIELD)
    );

    public static Effect FIRE = register(
            new Effect("fire")
                    .withIdentifier(SoulBound.id("textures/effect/icon/fire"))

                    .withBuff(ModBuffs.FIRE_RESISTANCE_1)
                    .withBuff(ModBuffs.LAVA_WALKER)

                    .withDebuff(ModDebuffs.WITHER_1)
                    .withDebuff(ModDebuffs.BLINDESS_1_MEDIUM)
                    .withDebuff(ModDebuffs.BLINDESS_1_HIGH)

                    .withPower(ModPowers.COOK)
    );

    public static Effect THUNDER = register(
            new Effect("thunder")
                    .withIdentifier(SoulBound.id("textures/effect/icon/thunder"))

                    .withBuff(ModBuffs.CLEAR_WEATHER_3x3_CHUNKS)
                    .withBuff(ModBuffs.MOBS_IGNORE_RAIN)

                    .withDebuff(ModDebuffs.RAINING_LOW)
                    .withDebuff(ModDebuffs.RAINING_MEDIUM)
                    .withDebuff(ModDebuffs.RAINING_HIGH)
                    .withDebuff(ModDebuffs.LIGHTNING_PRONE_LOW)
                    .withDebuff(ModDebuffs.LIGHTNING_PRONE_MEDIUM)
                    .withDebuff(ModDebuffs.LIGHTNING_PRONE_HIGH)

                    .withPower(ModPowers.THUNDER)
    );

    public static Effect WATER = register(
            new Effect("water")
                    .withItem(Items.WATER_BUCKET::getDefaultInstance)
                    .withDebuff(ModDebuffs.DROWNING_IN_AIR)
                    .withBuff(ModBuffs.DOLPHINS_GRACE_1)
                    .withBuff(ModBuffs.RESISTANCE_1)
                    .withBuff(ModBuffs.PROJECTILES_CANT_HIT)

    );

    public static Effect NECROMANCY = register(
            new Effect("necromancy")
                    .withIdentifier(SoulBound.id("textures/effect/icon/necromancy"))
    );

    public static Effect INVISIBILITY = register(
            new Effect("invisibility")
                    .withItem(ModEffects::getPotionItem)
                    .withIdentifier(Identifier.fromNamespaceAndPath("minecraft", "textures/mob_effect/invisibility.png"))
    );

    public static Effect SWAP = register(
            new Effect("swap")
                    .withIdentifier(SoulBound.id("textures/effect/icon/swap"))
    );




    private static ItemStack getPotionItem() {
        PotionItem item = new PotionItem(new Item.Properties().component(DataComponents.POTION_CONTENTS, new PotionContents(Potions.INVISIBILITY)));
        return new ItemStack(item);
    }


    public static void init() {}

    private static Effect register(Effect effect) {
        effectMap.put(effect.id, effect);
        return effect;
    }

    public static List<Effect> getAllEffectsExceptEmpty() {
        var list = new ArrayList<Effect>();
        for (Map.Entry<String, Effect> stringEffectEntry : effectMap.entrySet()) {
            list.add(stringEffectEntry.getValue());
        }

        list.remove(EMPTY);

        return list;
    }

    public static @Nullable Effect getEffect(String id) {
        return effectMap.get(id);
    }
}