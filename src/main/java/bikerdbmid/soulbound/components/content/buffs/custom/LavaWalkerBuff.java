package bikerdbmid.soulbound.components.content.buffs.custom;

import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.level.block.*;

import java.util.*;

public class LavaWalkerBuff extends Buff {
    private static final int RADIUS = 3;
    private static final int LIFETIME_TICKS = 160;

    public LavaWalkerBuff(String id) {
        super(id);
    }

    @Override
    public void tick(Player player, CompoundTag data) {
        super.tick(player, data);
        if (!(player.level() instanceof ServerLevel level)) return;

        long now = level.getGameTime();
        List<Long> positions = readList(data, "pos");
        List<Long> expiries = readList(data, "exp");

        if (player.onGround() && !player.isSpectator()) {
            BlockPos below = player.blockPosition().below();
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    if (dx * dx + dz * dz > RADIUS * RADIUS + 1) continue;
                    BlockPos p = below.offset(dx, 0, dz);
                    if (level.getFluidState(p).is(FluidTags.LAVA)
                            && level.getFluidState(p).isSource()
                            && level.isEmptyBlock(p.above())) {
                        level.setBlockAndUpdate(p, Blocks.MAGMA_BLOCK.defaultBlockState());
                        positions.add(p.asLong());
                        expiries.add(now + LIFETIME_TICKS);
                    }
                }
            }
        }

        for (int i = positions.size() - 1; i >= 0; i--) {
            if (now >= expiries.get(i)) {
                revert(level, BlockPos.of(positions.get(i)));
                positions.remove(i);
                expiries.remove(i);
            }
        }

        writeList(data, "pos", positions);
        writeList(data, "exp", expiries);
    }

    @Override
    public void onRemove(Player player, CompoundTag data) {
        super.onRemove(player, data);
        if (player.level() instanceof ServerLevel level) {
            BlockPos here = player.blockPosition();
            for (long packed : readList(data, "pos")) {
                BlockPos p = BlockPos.of(packed);
                if (!p.closerThan(here, 3.0)) revert(level, p);
            }
        }
        writeList(data, "pos", new ArrayList<>());
        writeList(data, "exp", new ArrayList<>());
    }

    private static void revert(ServerLevel level, BlockPos p) {
        if (level.getBlockState(p).is(Blocks.MAGMA_BLOCK)) {
            level.setBlockAndUpdate(p, Blocks.LAVA.defaultBlockState());
        }
    }

    private static List<Long> readList(CompoundTag data, String key) {
        List<Long> list = new ArrayList<>();
        for (long l : data.getLongArray(key).orElse(new long[0])) list.add(l);
        return list;
    }

    private static void writeList(CompoundTag data, String key, List<Long> list) {
        data.putLongArray(key, list.stream().mapToLong(Long::longValue).toArray());
    }
}