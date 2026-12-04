package net.awyvrix.immersive.geometry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashSet;
import java.util.Set;

import static net.awyvrix.genetics.util.MathUtil.rotateShape;

public record HitRegion(Set<VoxelShape> shapes, Vec3 center) {
    public HitRegion(VoxelShape shape, Vec3 center) {
        this(Set.of(shape), center);
    }

    public boolean contains(Direction facing, Vec3 localHit) {
        if (facing == null) return false;
        for (VoxelShape shape : shapes) {
            if (rotateShape(facing, shape).toAabbs().stream().anyMatch(box ->
                    box.contains(localHit.x(), localHit.y(), localHit.z()))) return true;
        }
        return false;
    }

    public boolean contains(Vec3 localHit) {
        for (VoxelShape shape : shapes) {
            if (rotateShape(Direction.NORTH, shape).toAabbs().stream().anyMatch(box ->
                    box.contains(localHit.x(), localHit.y(), localHit.z()))) return true;
        }
        return false;
    }

    public static Vec3 toLocal(BlockHitResult hit, BlockPos pos) {
        return hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
    }

    public static HitRegion box(double x1, double y1, double z1, double x2, double y2, double z2) {
        return new HitRegion(Block.box(x1, y1, z1, x2, y2, z2), new Vec3((x2+x1)/2, (y2+y1)/2, (z2+z1)/2));
    }

    public static HitRegion union(HitRegion... hitRegion) {
        Set<VoxelShape> shape = new HashSet<>();
        for (HitRegion r : hitRegion) shape.addAll(r.shapes());
        return new HitRegion(shape, null);
    }
}