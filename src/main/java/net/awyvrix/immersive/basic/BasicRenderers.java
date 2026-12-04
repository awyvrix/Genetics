package net.awyvrix.immersive.basic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.awyvrix.genetics.content.blocks.cloner.ClonerBlock;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.immersive.core.HittableElement;
import net.awyvrix.immersive.renderer.data.RenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import static net.awyvrix.immersive.renderer.RenderUtil.BOX_LINES;

public class BasicRenderers {
    public static void renderOutline(RenderContext ctx, BlockEntity entity) {
        if (ctx.stage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        PoseStack poseStack = ctx.poseStack();
        Camera camera = ctx.camera();
        Vec3 camPos = camera.getPosition();

        if (!(ctx.element() instanceof HittableElement element)) return;
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        VertexConsumer consumer = buffer.getBuffer(BOX_LINES);

        for (VoxelShape shape : element.region().shapes()) {
            Direction dir = entity.getBlockState().getValue(ClonerBlock.FACING);
            LevelRenderer.renderLineBox(poseStack, consumer, MathUtil.toGlobal(MathUtil.rotateShape(dir, shape).bounds(), entity.getBlockPos()), 1, 0, 0, 1f);
        }

        poseStack.popPose();
        buffer.endBatch(RenderType.lines());
    }
}
