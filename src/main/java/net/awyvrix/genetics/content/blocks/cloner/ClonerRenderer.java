package net.awyvrix.genetics.content.blocks.cloner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeBE;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.basic.SingleItemStorage;
import net.awyvrix.immersive.elements.SlotElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.renderable.BakedModelRenderable;
import net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup;

import java.util.HashMap;
import java.util.Map;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;
import static net.awyvrix.genetics.util.MathUtil.voxelsToPos;

public class ClonerRenderer implements BlockEntityRenderer<ClonerBE> {
    private final BakedModelRenderable matrixModel = BakedModelRenderable.of(Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/matrix"))));

    private final BakedModelRenderable amethystModel = BakedModelRenderable.of(Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/amethyst"))));

    private static final ITextureRenderTypeLookup TEXTURE_RENDER_TYPE_LOOKUP = texture -> RenderType.translucent();

    public ClonerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ClonerBE blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity.getLevel().getBlockState(blockEntity.getBlockPos()).getBlock() != ModBlocks.CLONER.get()) return;
        Direction direction = blockEntity.getLevel().getBlockState(blockEntity.getBlockPos()).getValue(ClonerBlock.FACING);
        SlotElement<ItemStack> crystal = blockEntity.layout().getSlot(getId("crystal"));
        SlotElement<ItemStack> sample = blockEntity.layout().getSlot(getId("sample"));
        SlotElement<ItemStack> material = blockEntity.layout().getSlot(getId("material"));

        if (sample == null || material == null || crystal == null) return;
        if (!crystal.storage().isEmpty()) renderCrystal(voxelsToPos(MathUtil.rotateVec3(new Vec3(8, 7.25, 8), direction)), direction, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        if (!sample.storage().isEmpty()) {
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(new Vec3(12.14645, 5.64645, 8.0), direction));
            renderModel(pos, direction, poseStack, bufferSource, packedLight, packedOverlay, partialTick, 45);
        } if (!material.storage().isEmpty()) {
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(new Vec3(3.85355, 5.64645, 8.0), direction));
            renderModel(pos, direction, poseStack, bufferSource, packedLight, packedOverlay, partialTick, -45);
        }
    }

    private void renderModel(Vec3 position, Direction direction, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay, float partialTick, int degree) {
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(degree));
        poseStack.scale(2.5f, 2.5f, 2.5f);
        poseStack.translate(-0.5, -0.0625, -0.5);
        matrixModel.render(poseStack, bufferSource, TEXTURE_RENDER_TYPE_LOOKUP, packedLight, packedOverlay, partialTick, new BakedModelRenderable.Context(ModelData.EMPTY));
        poseStack.popPose();
    }

    private void renderCrystal(Vec3 position, Direction direction, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay, float partialTick) {
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
        poseStack.scale(1f, 1f, 1f);
        poseStack.translate(-0.5, 0, -0.5);
        amethystModel.render(poseStack, bufferSource, TEXTURE_RENDER_TYPE_LOOKUP, packedLight, packedOverlay, partialTick, new BakedModelRenderable.Context(ModelData.EMPTY));
        poseStack.popPose();
    }
}