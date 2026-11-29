package net.awyvrix.genetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.client.particles.ChamberBubble;
import net.awyvrix.genetics.client.particles.ModParticles;
import net.awyvrix.genetics.content.blocks.bloodHolder.BloodHolderRenderer;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeBlock;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeRenderer;
import net.awyvrix.genetics.content.blocks.cloner.ClonerRenderer;
import net.awyvrix.genetics.content.blocks.incubator.IncubatorRenderer;
import net.awyvrix.genetics.content.blocks.sequencer.SequencerRenderer;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.renderer.EarsModel;
import net.awyvrix.genetics.content.renderer.PlayerLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

import static net.awyvrix.genetics.Genetics.MOD_ID;

@EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(EarsModel.LAYER_LOCATION, EarsModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void addPlayerLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new PlayerLayer(renderer, event.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CENTRIFUGE.get(), CentrifugeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CLONER.get(), ClonerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SEQUENCER.get(), SequencerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.INCUBATOR.get(), IncubatorRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BLOOD_HOLDER.get(), BloodHolderRenderer::new);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/matrix")));
        event.register(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/blood")));
        event.register(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/amethyst")));
        event.register(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "block/tech/incubator_connection")));
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.CHAMBER_BUBBLE.get(), ChamberBubble.Provider::new);
    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {
        Level level = Minecraft.getInstance().level;

        if (level == null) return;
        BlockPos pos = event.getTarget().getBlockPos();
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof BlackOutline machineBlock)) return;
        event.setCanceled(true);
        VoxelShape mainFrameShape = machineBlock.getMainOutlineShape(state);

        PoseStack poseStack = event.getPoseStack();
        Vec3 camPos = event.getCamera().getPosition();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());

        renderBlackOutline(
                poseStack,
                consumer,
                mainFrameShape,
                pos.getX() - camPos.x,
                pos.getY() - camPos.y,
                pos.getZ() - camPos.z
        );
    }

    private static void renderBlackOutline(PoseStack poseStack, VertexConsumer consumer, VoxelShape shape, double x, double y, double z) {
        PoseStack.Pose pose = poseStack.last();

        shape.forAllEdges((minX, minY, minZ, maxX, maxY, maxZ) -> {
            float dx = (float) (maxX - minX);
            float dy = (float) (maxY - minY);
            float dz = (float) (maxZ - minZ);
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= len;
            dy /= len;
            dz /= len;

            consumer.addVertex(pose, (float) (minX + x), (float) (minY + y), (float) (minZ + z))
                    .setColor(0.0F, 0.0F, 0.0F, 1.0F)
                    .setNormal(pose, dx, dy, dz);

            consumer.addVertex(pose, (float) (maxX + x), (float) (maxY + y), (float) (maxZ + z))
                    .setColor(0.0F, 0.0F, 0.0F, 1.0F)
                    .setNormal(pose, dx, dy, dz);
        });
    }
}