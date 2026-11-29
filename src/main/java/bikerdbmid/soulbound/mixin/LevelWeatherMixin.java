package bikerdbmid.soulbound.mixin;

import bikerdbmid.soulbound.components.*;
import bikerdbmid.soulbound.components.IComponents.*;
import bikerdbmid.soulbound.components.content.buffs.*;
import bikerdbmid.soulbound.components.content.debuffs.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Level.class)
public abstract class LevelWeatherMixin {

    @Inject(method = "isRainingAt", at = @At("HEAD"), cancellable = true)
    private void soulbound$isRainingAt(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ServerLevel level)) return;

        int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
        boolean clear = false;

        for (ServerPlayer p : level.players()) {
            if (Math.abs((p.getBlockX() >> 4) - cx) > 1 || Math.abs((p.getBlockZ() >> 4) - cz) > 1) continue;

            ISoulDataComponent soul = ModComponents.SOULDATA.get(p);

            if ((soul.isDebuffActive(ModDebuffs.RAINING_LOW)
                    || soul.isDebuffActive(ModDebuffs.RAINING_MEDIUM)
                    || soul.isDebuffActive(ModDebuffs.RAINING_HIGH))
                    && level.canSeeSky(pos)) {
                cir.setReturnValue(true);
                return;
            }
            if (soul.isBuffActive(ModBuffs.CLEAR_WEATHER_3x3_CHUNKS)
                    || soul.isBuffActive(ModBuffs.MOBS_IGNORE_RAIN)) {
                clear = true;
            }
        }

        if (clear) cir.setReturnValue(false);
    }
}