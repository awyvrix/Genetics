package net.awyvrix.immersive.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.immersive.geometry.HitRegion;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.OptionalDouble;

import static net.awyvrix.immersive.core.ImmersiveLayout.hitRegions;

@EventBusSubscriber(modid = Genetics.MOD_ID, value = Dist.CLIENT)
public final class ImmersiveRenderer {

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) return;
        if (true) return;
        PoseStack poseStack = event.getPoseStack();
        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();

        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        // SimulatedUnits
        for (HitRegion region : hitRegions) {
            VertexConsumer consumer = buffer.getBuffer(BOX_LINES);

            for (VoxelShape shape : region.shapes()) {
                LevelRenderer.renderLineBox(poseStack, consumer, shape.bounds(), 0, 1, 0, 1f);
            }
        }

        poseStack.popPose();
        buffer.endBatch(RenderType.lines());
    }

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
}