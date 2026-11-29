package bikerdbmid.soulbound.components.content.debuffs.custom;

import bikerdbmid.soulbound.api.content.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;

public class LightningProneDebuff extends DeBuff {
    private final float chancePerSecond;

    public LightningProneDebuff(EDistType distType, String id, float chancePerSecond) {
        super(distType, id);
        this.chancePerSecond = chancePerSecond;
    }

    @Override
    public void tick(Player player, CompoundTag data) {
        super.tick(player, data);
        if (!(player.level() instanceof ServerLevel level)) return;
        if (player.tickCount % 20 != 0) return;
        if (!level.canSeeSky(player.blockPosition())) return;
        if (player.getRandom().nextFloat() >= chancePerSecond) return;

        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.snapTo(player.getX(), player.getY(), player.getZ());
        level.addFreshEntity(bolt);
    }
}