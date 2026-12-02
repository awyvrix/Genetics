package net.awyvrix.genetics.content.blocks.cloner;

import com.mojang.blaze3d.vertex.PoseStack;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.genetics.util.ModelRenderUtil;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.elements.SlotElement;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

import static net.awyvrix.genetics.content.inits.ModelsInit.*;
import static net.awyvrix.genetics.util.ImmersiveUtil.getId;
import static net.awyvrix.genetics.util.MathUtil.voxelsToPos;

public class ClonerRenderer implements BlockEntityRenderer<ClonerBE> {
    public ClonerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ClonerBE blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();

        if (state.getBlock() != ModBlocks.CLONER.get()) return;
        Direction direction = state.getValue(ClonerBlock.FACING);
        ImmersiveLayout layout = blockEntity.layout();

        Map<String, ItemStack> items = new HashMap<>();
        SlotElement<ItemStack> crystal = layout.getSlot(getId("crystal"));
        SlotElement<ItemStack> sample = layout.getSlot(getId("matrix_sample"));
        SlotElement<ItemStack> material = layout.getSlot(getId("material"));

        if (crystal != null && !crystal.storage().isEmpty()) items.put(getId("crystal").toString(), crystal.storage().get());
        if (sample != null && !sample.storage().isEmpty()) items.put(getId("matrix_sample").toString(), sample.storage().get());
        if (material != null && !material.storage().isEmpty()) items.put(getId("material").toString(), material.storage().get());
        renderContents(direction, items, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
    }

    public static void renderContents(
            Direction direction,
            Map<String, ItemStack> items,
            PoseStack poseStack, MultiBufferSource bufferSource,
            int packedLight, int packedOverlay, float partialTick
    ) {
        float yRotation = -direction.toYRot();

        ItemStack crystalStack = items.get(getId("crystal").toString());
        if (crystalStack != null && !crystalStack.isEmpty()) {
            ModelRenderUtil.render(AMETHYST_MODEL, voxelsToPos(MathUtil.rotateVec3(new Vec3(8, 7.25, 8), direction)),
                    yRotation, 0, new Vec3(1, 1, 1), new Vec3(-0.5, 0, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }

        ItemStack sampleStack = items.get(getId("matrix_sample").toString());
        if (sampleStack != null && !sampleStack.isEmpty()) {
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(new Vec3(12.14645, 5.64645, 8.0), direction));
            ModelRenderUtil.render(MATRIX_MODEL, pos, yRotation, 45, new Vec3(2.5, 2.5, 2.5), new Vec3(-0.5, -0.0625, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }

        ItemStack materialStack = items.get(getId("material").toString());
        if (materialStack != null && !materialStack.isEmpty()) {
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(new Vec3(3.85355, 5.64645, 8.0), direction));
            ModelRenderUtil.render(MATRIX_MODEL, pos, yRotation, -45, new Vec3(2.5, 2.5, 2.5), new Vec3(-0.5, -0.0625, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }

        if (bufferSource instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch(RenderType.solid());
        }

        ModelRenderUtil.render(SLOT_MODEL, voxelsToPos(MathUtil.rotateVec3(new Vec3(3.85355, 5.64645, 8.0), direction)),
                yRotation, -45, new Vec3(2.3, 2.3, 2.3), new Vec3(-0.5, -0.09, -0.5),
                poseStack, bufferSource, packedLight, packedOverlay, partialTick);

        ModelRenderUtil.render(SLOT_MODEL, voxelsToPos(MathUtil.rotateVec3(new Vec3(12.14645, 5.64645, 8.0), direction)),
                yRotation, 45, new Vec3(2.3, 2.3, 2.3), new Vec3(-0.5, -0.09, -0.5),
                poseStack, bufferSource, packedLight, packedOverlay, partialTick);
    }
}