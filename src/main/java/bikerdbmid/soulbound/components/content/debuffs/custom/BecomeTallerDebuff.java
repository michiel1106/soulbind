package bikerdbmid.soulbound.components.content.debuffs.custom;

import bikerdbmid.soulbound.api.content.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.*;

public class BecomeTallerDebuff extends DeBuff {
    private float amount;

    public BecomeTallerDebuff(EDistType distType, String id, float amount) {
        super(distType, id);
        this.amount = amount;
    }

    @Override
    public void tick(Player player, CompoundTag data) {
        super.tick(player, data);

        if (player.tickCount % 20 == 0) {
            if (player.getRandom().nextFloat() <= 0.005) {
                player.hurt(player.damageSources().generic(), 1.0f);
            }
        }

    }

    @Override
    public void onApply(Player player, CompoundTag data) {
        super.onApply(player, data);
        AttributeInstance attribute = player.getAttribute(Attributes.SCALE);
        if (attribute != null) {
            attribute.setBaseValue(amount);
        }

    }

    @Override
    public void onRemove(Player player, CompoundTag data) {
        super.onRemove(player, data);
        AttributeInstance attribute = player.getAttribute(Attributes.SCALE);
        if (attribute != null) {
            attribute.setBaseValue(1.0f);
        }
    }
}
