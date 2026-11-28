package bikerdbmid.soulbound.mixin.crops;

import bikerdbmid.soulbound.api.content.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import org.spongepowered.asm.mixin.*;

@Mixin(CactusBlock.class)
public class CactusMixin implements SpecialBonemealable {

    @Unique
    private static int soulbound$height(LevelReader level, BlockPos pos, Block block) {
        int height = 1;
        while (level.getBlockState(pos.below(height)).is(block)) height++;
        return height;
    }

    @Override
    public boolean soulbound$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        Block self = (Block) (Object) this;
        BlockPos above = pos.above();
        return level.isEmptyBlock(above)
                && soulbound$height(level, pos, self) < 3
                && self.defaultBlockState().canSurvive(level, above);
    }

    @Override
    public boolean soulbound$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void soulbound$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos.above(), ((Block) (Object) this).defaultBlockState());
    }
}