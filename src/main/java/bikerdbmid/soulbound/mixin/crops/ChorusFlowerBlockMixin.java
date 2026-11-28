package bikerdbmid.soulbound.mixin.crops;

import bikerdbmid.soulbound.api.content.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import org.spongepowered.asm.mixin.*;

@Mixin(ChorusFlowerBlock.class)
public abstract class ChorusFlowerBlockMixin implements SpecialBonemealable {

    @Shadow
    protected abstract void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random);

    @Override
    public boolean soulbound$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(ChorusFlowerBlock.AGE) < ChorusFlowerBlock.DEAD_AGE
                && level.isEmptyBlock(pos.above());
    }

    @Override
    public boolean soulbound$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void soulbound$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        this.randomTick(state, level, pos, random);
    }
}