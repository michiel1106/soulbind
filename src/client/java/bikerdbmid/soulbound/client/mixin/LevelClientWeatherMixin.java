package bikerdbmid.soulbound.client.mixin;

import bikerdbmid.soulbound.client.ClientWeatherZones;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelClientWeatherMixin {

    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void soulbound$rainLevel(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof ClientLevel)) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;

        int mode = ClientWeatherZones.modeAt(player.getBlockX(), player.getBlockZ());
        if (mode == 1) cir.setReturnValue(1.0f);
        else if (mode == 0) cir.setReturnValue(0.0f);
    }

    @Inject(method = "isRainingAt", at = @At("HEAD"), cancellable = true)
    private void soulbound$isRainingAt(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ClientLevel level)) return;
        int mode = ClientWeatherZones.modeAt(pos.getX(), pos.getZ());
        if (mode == 1) cir.setReturnValue(level.canSeeSky(pos));
        else if (mode == 0) cir.setReturnValue(false);
    }
}