package bikerdbmid.soulbound.components.content.event;

import bikerdbmid.soulbound.api.content.*;
import bikerdbmid.soulbound.components.*;
import bikerdbmid.soulbound.components.Components.*;
import bikerdbmid.soulbound.components.IComponents.*;
import bikerdbmid.soulbound.components.content.buffs.*;
import bikerdbmid.soulbound.components.content.debuffs.*;
import bikerdbmid.soulbound.components.content.effect.*;
import bikerdbmid.soulbound.components.content.effect.custom.*;
import bikerdbmid.soulbound.components.content.powers.*;
import bikerdbmid.soulbound.components.content.powers.custom.*;
import bikerdbmid.soulbound.util.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.*;

public class ModEventHandler {
    public static void init() {

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(ModEventHandler::allowDamage);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ModEventHandler::afterDamage);
        UseBlockCallback.EVENT.register(ModEventHandler::useBlockCallback);
        PlayerBlockBreakEvents.AFTER.register(ModEventHandler::afterBlockBreak);
        UseItemCallback.EVENT.register(ModEventHandler::useItemCallback);
    }

    private static InteractionResult useBlockCallback(Player player, Level level, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (level.isClientSide()) return InteractionResult.PASS;

        if (!player.isCrouching()) return InteractionResult.PASS;
        ISoulDataComponent iSoulDataComponent = ModComponents.SOULDATA.get(player);
        if (iSoulDataComponent.isBuffActive(ModBuffs.CROP_GROWTH)) {
            BlockState blockState = level.getBlockState(blockHitResult.getBlockPos());
            if (blockState.getBlock() instanceof BonemealableBlock block && level instanceof ServerLevel serverLevel) {
                block.performBonemeal(serverLevel, player.getRandom(), blockHitResult.getBlockPos(), level.getBlockState(blockHitResult.getBlockPos()));
                return InteractionResult.SUCCESS_SERVER;
            } else if (blockState.getBlock() instanceof SpecialBonemealable bonemealable && level instanceof ServerLevel serverLevel) {
                bonemealable.soulbound$performBonemeal(serverLevel, player.getRandom(), blockHitResult.getBlockPos(), level.getBlockState(blockHitResult.getBlockPos()));
                return InteractionResult.SUCCESS_SERVER;
            }
        }

        return InteractionResult.PASS;
    }


    private static InteractionResult useItemCallback(Player player, Level level, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;

        ISoulDataComponent soul = ModComponents.SOULDATA.get(player);
        if (!soul.hasPower(ModPowers.THUNDER)) return InteractionResult.PASS;
        if (SoulDataComponent.getActiveDebuffLevel(player).isPresent()) return InteractionResult.PASS; // out of range

        CompoundTag data = soul.getValue().powerData;
        Item required = ThunderPower.getRequiredItem(data, player.getRandom());
        if (!player.getItemInHand(hand).is(required)) return InteractionResult.PASS;

        long now = level.getGameTime();
        if (now - data.getLongOr("lastSmite", -100L) < 20) return InteractionResult.PASS; // 1s cooldown

        HitResult hit = player.pick(50.0, 0.0f, false);
        if (hit.getType() == HitResult.Type.MISS) return InteractionResult.PASS;

        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return InteractionResult.PASS;
        Vec3 p = hit.getLocation();
        bolt.snapTo(p.x, p.y, p.z);
        bolt.setCause(sp);
        serverLevel.addFreshEntity(bolt);

        data.putLong("lastSmite", now);
        ThunderPower.registerUse(data, player.getRandom());
        return InteractionResult.SUCCESS_SERVER;
    }

    private static void afterBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (player.isCreative()) return;

        Block block = state.getBlock();

        boolean isMatureCrop =
                (block instanceof CropBlock crop && crop.isMaxAge(state))
                        || (block instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE);
        if (!isMatureCrop) return;

        ISoulDataComponent soul = ModComponents.SOULDATA.get(player);
        if (!soul.isBuffActive(ModBuffs.PLENTIFUL_CROPS)) return;

        for (ItemStack drop : Block.getDrops(state, serverLevel, pos, blockEntity, player, player.getMainHandItem())) {
            Block.popResource(serverLevel, pos, drop);
        }
    }

    private static void afterDamage(LivingEntity victim, DamageSource damageSource, float baseDamageTaken, float damageTaken, boolean blocked) {
        Entity player = damageSource.getEntity();

        if (player instanceof ServerPlayer attacker) {
            if (victim instanceof ServerPlayer victim1) {
                MobEffectInstance mobEffectInstance = LogicUtils.poisonPower$GetInflictableEffect(attacker, victim1);

                if (mobEffectInstance != null) {
                    victim1.addEffect(mobEffectInstance);
                }


                boolean frozenPunchPower$ShouldInflictEffect = LogicUtils.frozenPunchPower$ShouldInflictEffect(attacker);

                if (frozenPunchPower$ShouldInflictEffect) {
                    if (victim.getRandom().nextFloat() <= 0.075f) {
                        victim1.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 200, true, false));
                    }
                }


            }
        }



    }

    private static boolean allowDamage(LivingEntity entity, DamageSource damageSource, float v) {
        if (!damageSource.is(DamageTypeTags.IS_FALL)) return true;


        if (entity instanceof ServerPlayer plr) {
            Effect effect = ModComponents.SOULDATA.get(plr).getEffect();
            if (effect == null) return true;

            if (effect.equals(ModEffects.FEATHER)) {
                return false;
            }
        }

        return true;
    }
}
