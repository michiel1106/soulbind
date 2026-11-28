package bikerdbmid.soulbound.mixin.crops;

import bikerdbmid.soulbound.api.content.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import org.spongepowered.asm.mixin.*;

@Mixin(NetherWartBlock.class)
public class NetherWartMixin implements SpecialBonemealable {
    @Shadow
    @Final
    public static IntegerProperty AGE;

    @Override
    public boolean soulbound$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !(state.getValue(AGE) < 3);
    }

    @Override
    public boolean soulbound$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void soulbound$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = Math.min(3, state.getValue(AGE) + Mth.nextInt(random, 1, 2));
        level.setBlock(pos, state.setValue(AGE, age), 2);
    }
}
