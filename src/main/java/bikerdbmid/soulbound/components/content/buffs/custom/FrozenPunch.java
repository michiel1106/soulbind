package bikerdbmid.soulbound.components.content.buffs.custom;

import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.*;

public class FrozenPunch extends Buff{


    public FrozenPunch(String id) {
        super(id);
    }


    @Override
    public void tick(Player player, CompoundTag data) {
        super.tick(player, data);

        int freezingPunch = data.getIntOr("freezingPunch", 600);

        if (freezingPunch > 0){
            freezingPunch--;
            data.putInt("freezingPunch", freezingPunch);
        }

    }


}
