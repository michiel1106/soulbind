package bikerdbmid.soulbound.util;

import bikerdbmid.soulbound.components.*;
import bikerdbmid.soulbound.components.IComponents.*;
import bikerdbmid.soulbound.components.content.debuffs.*;
import bikerdbmid.soulbound.components.content.effect.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.util.*;
import net.minecraft.world.effect.*;
import org.jetbrains.annotations.*;

public class LogicUtils {


    public static @Nullable MobEffectInstance poisonPower$GetInflictableEffect(ServerPlayer attacker, ServerPlayer victim) {
        RandomSource random = attacker.getRandom();
        ISoulDataComponent iSoulDataComponent = ModComponents.SOULDATA.get(attacker);

        if (!iSoulDataComponent.getEffect().equals(ModEffects.POISON)) {
            return null;
        }

        if (attacker.getMainHandItem().isEmpty()) {
            if (random.nextFloat() <= 0.3f) {
                return new MobEffectInstance(MobEffects.POISON, 200, 0);
            }
        } else if (attacker.getMainHandItem().equals(ItemTags.SWORDS)) {
            if (iSoulDataComponent.isDebuffActive(ModDebuffs.REGEN_ON_SWORD_HIT_HIGH) || iSoulDataComponent.isDebuffActive(ModDebuffs.REGEN_ON_SWORD_HIT_MEDIUM)) {
                if (random.nextFloat() <= 0.02f) {
                    return new MobEffectInstance(MobEffects.REGENERATION, 200, 0);
                }
            }
        }

        return null;

    }

    public static boolean frozenPunchPower$ShouldInflictEffect(ServerPlayer attacker) {
        if (!attacker.getMainHandItem().isEmpty()) return false;
        ISoulDataComponent iSoulDataComponent = ModComponents.SOULDATA.get(attacker);
        if (!iSoulDataComponent.getEffect().equals(ModEffects.FROZEN)) return false;

        CompoundTag frozenPunch = iSoulDataComponent.getValue().buffs.get("frozen_punch");

        int freezingPunch = frozenPunch.getIntOr("freezingPunch", 1);

        if (freezingPunch <= 0) {
            frozenPunch.putInt("freezingPunch", 600);
            return true;
        }


        return false;
    }

}
