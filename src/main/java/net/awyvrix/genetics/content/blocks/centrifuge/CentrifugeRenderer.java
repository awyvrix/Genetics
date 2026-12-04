package net.awyvrix.genetics.content.blocks.centrifuge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

import static net.awyvrix.genetics.util.ModelRenderUtil.renderBlood;

public class CentrifugeRenderer implements BlockEntityRenderer<CentrifugeBE> {
    public CentrifugeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CentrifugeBE blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();

        if (state.getBlock() != ModBlocks.CENTRIFUGE.get()) return;
        Direction direction = state.getValue(CentrifugeBlock.FACING);
        ImmersiveLayout layout = blockEntity.layout();
        Map<String, BloodSample> samples = new HashMap<>();

        for (BloodSampleStorage storage : layout.getStorages(BloodSampleStorage.class)) {
            if (!storage.isEmpty()) {
                samples.put(storage.id().toString(), storage.get());
            }
        }

        renderBlood(layout, direction, samples, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
    }
}