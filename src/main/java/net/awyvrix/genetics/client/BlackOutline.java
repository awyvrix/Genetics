package net.awyvrix.genetics.client;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface BlackOutline {
    public VoxelShape getMainOutlineShape(BlockState state);
}
