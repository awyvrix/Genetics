package net.awyvrix.immersive.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.OptionalDouble;

public class RenderUtil {
    public static AABB calculateAABB(double x, double y, double z,
                                     double rotation,
                                     double halfX, double halfY, double halfZ) {
        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);

        double deltaX = Math.abs(halfX * cos) + Math.abs(halfZ * sin);
        double deltaZ = Math.abs(halfX * sin) + Math.abs(halfZ * cos);

        double minX = x - deltaX;
        double minY = y - halfY;
        double minZ = z - deltaZ;

        double maxX = x + deltaX;
        double maxY = y + halfY;
        double maxZ = z + deltaZ;

        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static AABB createBox(Vec3 pos1, Vec3 pos2) {
        double minX = Math.min(pos1.x(), pos2.x());
        double minY = Math.min(pos1.y(), pos2.y());
        double minZ = Math.min(pos1.z(), pos2.z());
        double maxX = Math.max(pos1.x(), pos2.x()) + 1;
        double maxY = Math.max(pos1.y(), pos2.y()) + 1;
        double maxZ = Math.max(pos1.z(), pos2.z()) + 1;

        return new AABB (minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static AABB createHalfBox(double x, double y, double z) {
        return new AABB (x + 0.75, y + 0.75, z + 0.75,
                x + 0.25, y + 0.25, z + 0.25);
    }

    public static final RenderType BOX_LINES = RenderType.create(
            "box_lines",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderType.RENDERTYPE_LINES_SHADER)
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.empty()))
                    .setTransparencyState(RenderType.NO_TRANSPARENCY)
                    .setDepthTestState(RenderType.LEQUAL_DEPTH_TEST)
                    .setCullState(RenderType.NO_CULL)
                    .setWriteMaskState(RenderType.COLOR_DEPTH_WRITE)
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(3.0)))
                    .createCompositeState(false)
    );

    public static AABB createAABB(byte direction, BlockPos pos, int width, short deltaY) {
        double x1 = pos.getX();
        double y1 = pos.getY();
        double z1 = pos.getZ();

        double x2 = x1;
        double y2 = y1 + deltaY;
        double z2 = z1;

        switch (direction) {
            case 0:
            case 1:
                z2 = z1 + width;
                x2 = x1;
                break;

            case 2:
            case 3:
                x2 = x1 + width;
                z2 = z1;
                break;
        }

        return new AABB(
                Math.min(x1, x2),
                Math.min(y1, y2),
                Math.min(z1, z2),

                Math.max(x1, x2),
                Math.max(y1, y2),
                Math.max(z1, z2)
        );
    }

    public static void renderDirectionFaceFilled(
            PoseStack poseStack, VertexConsumer consumer,
            BlockPos pos, Direction direction,
            int paddingPx, BoxColor color
    ) {
        float px = 1f / 16f;
        float pad = paddingPx * px;

        float minX = pos.getX() + pad;
        float minY = pos.getY() + pad;
        float minZ = pos.getZ() + pad;

        float maxX = pos.getX() + 1f - pad;
        float maxY = pos.getY() + 1f - pad;
        float maxZ = pos.getZ() + 1f - pad;

        float offset = 0.001f;
        Matrix4f matrix = poseStack.last().pose();

        switch (direction) {
            case NORTH -> quad(
                    consumer,
                    matrix,
                    new Vec3(minX, minY, pos.getZ() - offset),
                    new Vec3(maxX, minY, pos.getZ() - offset),
                    new Vec3(maxX, maxY, pos.getZ() - offset),
                    new Vec3(minX, maxY, pos.getZ() - offset),
                    color
            );

            case SOUTH -> quad(
                    consumer,
                    matrix,
                    new Vec3(minX, minY, pos.getZ() + 1f + offset),
                    new Vec3(minX, maxY, pos.getZ() + 1f + offset),
                    new Vec3(maxX, maxY, pos.getZ() + 1f + offset),
                    new Vec3(maxX, minY, pos.getZ() + 1f + offset),
                    color
            );

            case WEST -> quad(
                    consumer,
                    matrix,
                    new Vec3(pos.getX() - offset, minY, minZ),
                    new Vec3(pos.getX() - offset, maxY, minZ),
                    new Vec3(pos.getX() - offset, maxY, maxZ),
                    new Vec3(pos.getX() - offset, minY, maxZ),
                    color
            );

            case EAST -> quad(
                    consumer,
                    matrix,
                    new Vec3(pos.getX() + 1f + offset, minY, minZ),
                    new Vec3(pos.getX() + 1f + offset, minY, maxZ),
                    new Vec3(pos.getX() + 1f + offset, maxY, maxZ),
                    new Vec3(pos.getX() + 1f + offset, maxY, minZ),
                    color
            );

            case DOWN -> quad(
                    consumer,
                    matrix,
                    new Vec3(minX, pos.getY() - offset, minZ),
                    new Vec3(maxX, pos.getY() - offset, minZ),
                    new Vec3(maxX, pos.getY() - offset, maxZ),
                    new Vec3(minX, pos.getY() - offset, maxZ),
                    color
            );

            case UP -> quad(
                    consumer,
                    matrix,
                    new Vec3(minX, pos.getY() + 1f + offset, minZ),
                    new Vec3(minX, pos.getY() + 1f + offset, maxZ),
                    new Vec3(maxX, pos.getY() + 1f + offset, maxZ),
                    new Vec3(maxX, pos.getY() + 1f + offset, minZ),
                    color
            );
        }
    }

    private static void quad(
            VertexConsumer consumer, Matrix4f matrix,
            Vec3 v1, Vec3 v2, Vec3 v3, Vec3 v4,
            BoxColor color
    ) {
        vertex(consumer, matrix, v1, color);
        vertex(consumer, matrix, v2, color);
        vertex(consumer, matrix, v3, color);
        vertex(consumer, matrix, v4, color);
    }

    private static void vertex(
            VertexConsumer consumer, Matrix4f matrix,
            Vec3 vec,
            BoxColor color
    ) {
        consumer.addVertex(matrix, (float) vec.x, (float) vec.y, (float) vec.z)
                .setColor(color.r(), color.g(), color.b(), 1f)
                .setNormal(0, 1, 0);
    }

    public static BoxColor getDirectionColor(Direction direction) {
        return switch (direction) {
            case NORTH -> new BoxColor(0f, 0f, 1f);
            case SOUTH -> new BoxColor(1f, 0f, 0f);
            case EAST -> new BoxColor(1f, 1f, 0f);
            case WEST -> new BoxColor(0f, 1f, 0f);
            case UP -> new BoxColor(0f, 1f, 1f);
            case DOWN -> new BoxColor(0.3f, 0.3f, 0.3f);
        };
    }

    public static void renderFilledBox(
            PoseStack poseStack, VertexConsumer consumer,
            AABB box, BoxColor color
    ) {
        Matrix4f matrix = poseStack.last().pose();

        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        float o = 0.002f; // z-fighting fix

        // NORTH
        quad(consumer, matrix,
                new Vec3(minX, minY, minZ - o),
                new Vec3(maxX, minY, minZ - o),
                new Vec3(maxX, maxY, minZ - o),
                new Vec3(minX, maxY, minZ - o),
                color, Direction.NORTH);

        // SOUTH
        quad(consumer, matrix,
                new Vec3(minX, minY, maxZ + o),
                new Vec3(minX, maxY, maxZ + o),
                new Vec3(maxX, maxY, maxZ + o),
                new Vec3(maxX, minY, maxZ + o),
                color, Direction.SOUTH);

        // WEST
        quad(consumer, matrix,
                new Vec3(minX - o, minY, minZ),
                new Vec3(minX - o, maxY, minZ),
                new Vec3(minX - o, maxY, maxZ),
                new Vec3(minX - o, minY, maxZ),
                color, Direction.WEST);

        // EAST
        quad(consumer, matrix,
                new Vec3(maxX + o, minY, minZ),
                new Vec3(maxX + o, minY, maxZ),
                new Vec3(maxX + o, maxY, maxZ),
                new Vec3(maxX + o, maxY, minZ),
                color, Direction.EAST);

        // DOWN
        quad(consumer, matrix,
                new Vec3(minX, minY - o, minZ),
                new Vec3(maxX, minY - o, minZ),
                new Vec3(maxX, minY - o, maxZ),
                new Vec3(minX, minY - o, maxZ),
                color, Direction.DOWN);

        // UP
        quad(consumer, matrix,
                new Vec3(minX, maxY + o, minZ),
                new Vec3(minX, maxY + o, maxZ),
                new Vec3(maxX, maxY + o, maxZ),
                new Vec3(maxX, maxY + o, minZ),
                color, Direction.UP);
    }

    private static void quad(
            VertexConsumer consumer, Matrix4f matrix,
            Vec3 v1, Vec3 v2, Vec3 v3, Vec3 v4,
            BoxColor color, Direction dir
    ) {
        vertex(consumer, matrix, v1, color, dir);
        vertex(consumer, matrix, v2, color, dir);
        vertex(consumer, matrix, v3, color, dir);
        vertex(consumer, matrix, v4, color, dir);
    }

    private static void vertex(
            VertexConsumer consumer,
            Matrix4f matrix,
            Vec3 vec,
            BoxColor color,
            Direction dir
    ) {
        Vec3 normal = switch (dir) {
            case NORTH -> new Vec3(0, 0, -1);
            case SOUTH -> new Vec3(0, 0, 1);
            case WEST  -> new Vec3(-1, 0, 0);
            case EAST  -> new Vec3(1, 0, 0);
            case DOWN  -> new Vec3(0, -1, 0);
            case UP    -> new Vec3(0, 1, 0);
        };

        consumer.addVertex(matrix, (float) vec.x, (float) vec.y, (float) vec.z)
                .setColor(color.r(), color.g(), color.b(), 1.0f)
                .setNormal((float) normal.x, (float) normal.y, (float) normal.z);
    }

    /**
     * Рендерит линию из заданной точки в направлении углов поворота
     *
     * @param poseStack Матричный стек из события рендера
     * @param bufferSource Источник буферов рендера
     * @param cameraPos Позиция камеры
     * @param startX Начальная координата X (мировая)
     * @param startY Начальная координата Y (мировая)
     * @param startZ Начальная координата Z (мировая)
     * @param pitch Угол наклона вверх/вниз в градусах (rotationX)
     * @param yaw Угол поворота влево/вправо в градусах (rotationY)
     * @param length Длина прорисовываемой линии в блоках
     */
    public static void renderDirectionLine(PoseStack poseStack, VertexConsumer consumer,
                                           double startX, double startY, double startZ,
                                           float pitch, float yaw, double length) {
        float pitchRad = (float) Math.toRadians(pitch);
        float yawRad = (float) Math.toRadians(yaw);

        float dirX = (float) (-Math.sin(yawRad) * Math.cos(pitchRad));
        float dirY = (float) (-Math.sin(pitchRad));
        float dirZ = (float) (Math.cos(yawRad) * Math.cos(pitchRad));

        float endX = (float) (startX + (dirX * length));
        float endY = (float) (startY + (dirY * length));
        float endZ = (float) (startZ + (dirZ * length));
        Matrix4f matrix = poseStack.last().pose();

        consumer.addVertex(matrix, (float) startX, (float) startY, (float) startZ)
                .setColor(1, 0, 255, 255)
                .setNormal(dirX, dirY, dirZ);

        consumer.addVertex(matrix, endX, endY, endZ)
                .setColor(1, 0, 255, 255)
                .setNormal(dirX, dirY, dirZ);
    }

    public static void renderDirectionLine(PoseStack poseStack, VertexConsumer consumer,
                                           double ax, double ay, double az,
                                           double bx, double by, double bz,
                                           float r, float g, float b) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();

        float nx = (float) (bx - ax);
        float ny = (float) (by - ay);
        float nz = (float) (bz - az);
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len != 0) {
            nx /= len;
            ny /= len;
            nz /= len;
        }

        consumer.addVertex(matrix, (float) ax, (float) ay, (float) az)
                .setColor(r, g, b, 1.0f)
                .setNormal(nx, ny, nz);
        consumer.addVertex(matrix, (float) bx, (float) by, (float) bz)
                .setColor(r, g, b, 1.0f)
                .setNormal(nx, ny, nz);
    }

}
