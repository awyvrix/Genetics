package net.awyvrix.genetics.content.blocks.bloodHolder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.client.BlackOutline;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.elements.SlotElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.renderable.BakedModelRenderable;
import net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup;

import java.util.ArrayList;
import java.util.List;

import static net.awyvrix.genetics.util.MathUtil.rotateShape;
import static net.awyvrix.genetics.util.MathUtil.voxelsToPos;

public class BloodHolderRenderer implements BlockEntityRenderer<BloodHolderBE> {
    private final BakedModelRenderable model = BakedModelRenderable.of(Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/blood"))));;

    private static final ITextureRenderTypeLookup TEXTURE_RENDER_TYPE_LOOKUP = texture -> RenderType.translucent();

    public BloodHolderRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(BloodHolderBE blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        for (BloodSampleStorage storage : blockEntity.layout().getStorages(BloodSampleStorage.class)) {
            if (storage.isEmpty()) continue;
            SlotElement<BloodSample> slot = blockEntity.layout().getSlot(storage.id());

            if (slot == null) continue;
            Vec3 c = slot.region().center();
            Vec3 pos = voxelsToPos(c);
            renderModel(pos, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }
    }

    private void renderModel(Vec3 position, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float partialTick) {
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.scale(1.2f, 1.2f, 1.2f);
        poseStack.translate(-0.5, -0.065, -0.5);
        model.render(poseStack, bufferSource, TEXTURE_RENDER_TYPE_LOOKUP, packedLight, packedOverlay, partialTick, new BakedModelRenderable.Context(ModelData.EMPTY));
        poseStack.popPose();
    }
}