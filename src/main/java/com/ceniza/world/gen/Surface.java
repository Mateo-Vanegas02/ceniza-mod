package com.ceniza.world.gen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Utilidades para colocar cosas sobre el suelo durante la generación. */
final class Surface {
	private Surface() {
	}

	/** Primera posición libre sobre el suelo (ignorando hojas), o null si hay agua o el suelo no es firme. */
	static BlockPos top(WorldGenLevel level, int x, int z) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		BlockPos pos = new BlockPos(x, y, z);
		BlockPos below = pos.below();
		BlockState ground = level.getBlockState(below);
		if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(below).isEmpty()) return null;
		if (!ground.isFaceSturdy(level, below, Direction.UP)) return null;
		return pos;
	}

	static boolean free(WorldGenLevel level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.isAir() || (s.canBeReplaced() && s.getFluidState().isEmpty());
	}
}
