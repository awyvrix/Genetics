package net.awyvrix.genetics.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MathUtil {
    public static AABB toGlobal(AABB box, BlockPos pos) {
        return new AABB(
                box.minX + pos.getX(),
                box.minY + pos.getY(),
                box.minZ + pos.getZ(),

                box.maxX + pos.getX(),
                box.maxY + pos.getY(),
                box.maxZ + pos.getZ());
    }

    public static double round(double value) {
        return Math.round(value*10)/10.0;
    }

    public static int getSkewedRandom(RandomSource randomSource, int max, double power) {
        double random = randomSource.nextDouble();
        double skewed = Math.pow(random, power);
        return (int) (skewed * max);
    }

    public static int getExponentialRandom(RandomSource randomSource, int max, double lambda) {
        double random = randomSource.nextDouble();
        double exp = -Math.log(1.0 - random * (1.0 - Math.exp(-lambda))) / lambda;
        return Math.clamp((int) Math.round(exp * max), 0, max);
    }

    public static Vec3 voxelsToPos(double x, double y, double z) {
        return new Vec3(x * 0.0625, y * 0.0625, z * 0.0625);
    }

    public static Vec3 voxelsToPos(Vec3 v) {
        return new Vec3(v.x() * 0.0625, v.y() * 0.0625, v.z() * 0.0625);
    }

    public static float convertPos(double v) {
        return (float) (v * 0.0625);
    }

    public static double mapValue(double min, double max, double value) {
        return min + (value / 100.0) * (max - min);
    }

    public static double mapValue(double min, double max, double value, double maxValue) {
        return min + (value / maxValue) * (max - min);
    }

    public static Vec3 rotateVec3(Vec3 vec, Direction direction) {
        double x = vec.x - 8.0;
        double y = vec.y - 8.0;
        double z = vec.z - 8.0;

        double newX = x;
        double newY = y;
        double newZ = z;

        switch (direction) {
            case NORTH -> {}
            case SOUTH -> {
                newX = -x;
                newZ = -z;
            }
            case WEST -> {
                newX = z;
                newZ = -x;
            }
            case EAST -> {
                newX = -z;
                newZ = x;
            }
            case UP -> {
                newY = -z;
                newZ = y;
            }
            case DOWN -> {
                newY = z;
                newZ = -y;
            }
        }
        return new Vec3(newX + 8.0, newY + 8.0, newZ + 8.0);
    }

    public static Vec3 rotateVec3(Vec3 vec, Direction direction, double cx, double cy, double cz) {
        double x = vec.x - cx;
        double y = vec.y - cy;
        double z = vec.z - cz;

        double newX = x;
        double newY = y;
        double newZ = z;

        switch (direction) {
            case NORTH -> {}
            case SOUTH -> {
                newX = -x;
                newZ = -z;
            }
            case WEST -> {
                newX = z;
                newZ = -x;
            }
            case EAST -> {
                newX = -z;
                newZ = x;
            }
            case UP -> {
                newY = -z;
                newZ = y;
            }
            case DOWN -> {
                newY = z;
                newZ = -y;
            }
        }
        return new Vec3(newX + cx, newY + cy, newZ + cz);
    }

    public static VoxelShape rotateShape(Direction from, Direction to, VoxelShape shape) {
        if (from == to) return shape;
        VoxelShape[] buffer = new VoxelShape[]{shape, Shapes.empty()};

        int times = (to.get2DDataValue() - from.get2DDataValue() + 4) % 4;
        for (int i = 0; i < times; i++) {
            buffer[0].forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
                buffer[1] = Shapes.or(
                        buffer[1],
                        Shapes.box(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX)
                );
            });
            buffer[0] = buffer[1];
            buffer[1] = Shapes.empty();
        }

        return buffer[0];
    }

    public static VoxelShape rotateShape(Direction to, VoxelShape shape) {
        return rotateShape(Direction.NORTH, to, shape);
    }

    public static double smoothLogInterpolation(double current, double target, double maxDelta) {
        double diff = target - current;
        double distance = Math.abs(diff);

        if (distance < 0.0001f) return target;
        double a = 0.28f;
        double delta = a * Math.log1p(distance);

        delta = Math.min(delta, maxDelta);

        if (delta >= distance) return target;
        return current + Math.copySign(delta, diff);
    }
}