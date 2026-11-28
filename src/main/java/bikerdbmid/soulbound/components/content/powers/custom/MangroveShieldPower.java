package bikerdbmid.soulbound.components.content.powers.custom;

import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;

import java.util.*;

public class MangroveShieldPower extends DelayPower {
    private static final int RADIUS = 3;
    private static final int DURATION_TICKS = 200; // 10 seconds
    private static final int FADE_BLOCKS_PER_TICK = 2;

    public MangroveShieldPower(String id, int cooldownTicks) {
        super(id, cooldownTicks);
    }

    @Override
    protected void doPower(Player player, CompoundTag data) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (data.getIntOr("shieldTicks", 0) > 0) return; // already active

        BlockPos center = player.blockPosition();
        List<Long> placed = new ArrayList<>();
        BlockState roots = Blocks.MANGROVE_ROOTS.defaultBlockState();

        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist < RADIUS - 0.5 || dist > RADIUS + 0.5) continue;

                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) continue;
                    if (level.setBlock(pos, roots, 3)) placed.add(pos.asLong());
                }
            }
        }

        data.putLongArray("shieldBlocks", placed.stream().mapToLong(Long::longValue).toArray());
        data.putInt("shieldTicks", DURATION_TICKS);
    }

    @Override
    public void tick(Player player, CompoundTag data) {
        super.tick(player, data);

        int ticks = data.getIntOr("shieldTicks", 0);
        if (ticks > 0) {
            ticks--;
            data.putInt("shieldTicks", ticks);
            if (ticks == 0) shuffleShield(data); // timer done, start fading
            return;
        }

        // fading phase: shieldTicks is 0 but blocks remain
        fadeShield(player, data, FADE_BLOCKS_PER_TICK);
    }

    @Override
    public void onRemove(Player player, CompoundTag data) {
        super.onRemove(player, data);
        fadeShield(player, data, Integer.MAX_VALUE); // instant cleanup if power is removed
    }

    private void shuffleShield(CompoundTag data) {
        long[] blocks = data.getLongArray("shieldBlocks").orElse(new long[0]);
        List<Long> list = new ArrayList<>();
        for (long b : blocks) list.add(b);
        Collections.shuffle(list);
        data.putLongArray("shieldBlocks", list.stream().mapToLong(Long::longValue).toArray());
    }

    private void fadeShield(Player player, CompoundTag data, int amount) {
        long[] blocks = data.getLongArray("shieldBlocks").orElse(new long[0]);
        if (blocks.length == 0) return;

        int remaining = blocks.length;

        if (player.level() instanceof ServerLevel level) {
            int removed = 0;
            while (remaining > 0 && removed < amount) {
                BlockPos pos = BlockPos.of(blocks[--remaining]);
                if (level.getBlockState(pos).is(Blocks.MANGROVE_ROOTS)) {
                    level.destroyBlock(pos, false);
                    removed++;
                }
            }
        } else {
            remaining = 0;
        }

        data.putLongArray("shieldBlocks", Arrays.copyOf(blocks, remaining));
    }
}