package bikerdbmid.soulbound.api.content;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;

import java.util.*;

public interface SpecialBonemealable {
    boolean soulbound$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state);

    boolean soulbound$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state);

    void soulbound$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state);

    static boolean hasSpreadableNeighbourPos(final LevelReader level, final BlockPos pos, final BlockState blockToPlace) {
        return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL.stream().toList(), level, pos, blockToPlace).isPresent();
    }

    static Optional<BlockPos> findSpreadableNeighbourPos(final Level level, final BlockPos pos, final BlockState blockToPlace) {
        return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL.shuffledCopy(level.getRandom()), level, pos, blockToPlace);
    }

    private static Optional<BlockPos> getSpreadableNeighbourPos(
            final List<Direction> directions, final LevelReader level, final BlockPos pos, final BlockState blockToPlace
    ) {
        for (Direction direction : directions) {
            BlockPos neighbourPos = pos.relative(direction);
            if (level.isEmptyBlock(neighbourPos) && blockToPlace.canSurvive(level, neighbourPos)) {
                return Optional.of(neighbourPos);
            }
        }

        return Optional.empty();
    }

    default BlockPos getParticlePos(final BlockPos blockPos) {
        return switch (this.getType()) {
            case NEIGHBOR_SPREADER -> blockPos.above();
            case GROWER -> blockPos;
        };
    }

    default BonemealableBlock.Type getType() {
        return BonemealableBlock.Type.GROWER;
    }

    enum Type {
        NEIGHBOR_SPREADER,
        GROWER;
    }
}
