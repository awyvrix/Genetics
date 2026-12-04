package net.awyvrix.genetics.client;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.client.particles.ChamberBubble;
import net.awyvrix.genetics.client.particles.ModParticles;
import net.awyvrix.genetics.content.blocks.bloodTray.BloodTrayItemRenderer;
import net.awyvrix.genetics.content.blocks.bloodTray.BloodTrayRenderer;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeItemRenderer;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeRenderer;
import net.awyvrix.genetics.content.blocks.cloner.ClonerItemRenderer;
import net.awyvrix.genetics.content.blocks.cloner.ClonerRenderer;
import net.awyvrix.genetics.content.blocks.incubator.IncubatorRenderer;
import net.awyvrix.genetics.content.blocks.sequencer.SequencerItemRenderer;
import net.awyvrix.genetics.content.blocks.sequencer.SequencerRenderer;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.content.renderer.EarsModel;
import net.awyvrix.genetics.content.renderer.PlayerLayer;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.function.Supplier;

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
        event.registerBlockEntityRenderer(ModBlockEntities.BLOOD_TRAY.get(), BloodTrayRenderer::new);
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
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/slot")));
        event.register(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "misc/incubator_connection")));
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

    private static final int[] BLOOD_COLORS = {
            0xFFD91414, 0xFFB81111, 0xFF990E0E, 0xFF7D0D0D, 0xFF630D0C,
            0xFF4F0E0C, 0xFF3D0E0B, 0xFF2E0D0A, 0xFF1F0A08, 0xFF120605
    };

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                float freshnessStage = getBloodStage(stack);
                return FastColor.ARGB32.lerp(freshnessStage, 0xFFD91414, 0xFF120605);
            }
            return -1;
        }, ModItems.SYRINGE.get());
    }

    private static float getBloodStage(ItemStack stack) {
        BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);
        ClientLevel level = Minecraft.getInstance().level;

        if (sample == null) return 0;
        int fresh = (level != null)
                ? sample.update(level.getGameTime()).freshness()
                : sample.freshness();

        return 1 - Math.clamp(fresh / 100.0f, 0.0f, 1.0f);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        registerCustomRenderer(event, ModItems.SEQUENCER_ITEM, SequencerItemRenderer::new);
        registerCustomRenderer(event, ModItems.BLOOD_TRAY_ITEM, BloodTrayItemRenderer::new);
        registerCustomRenderer(event, ModItems.CLONER_ITEM, ClonerItemRenderer::new);
        registerCustomRenderer(event, ModItems.CENTRIFUGE_ITEM, CentrifugeItemRenderer::new);
    }

    private static void registerCustomRenderer(
            RegisterClientExtensionsEvent event,
            Supplier<? extends Item> item,
            Supplier<BlockEntityWithoutLevelRenderer> rendererFactory
    ) {
        Supplier<BlockEntityWithoutLevelRenderer> memoized = Suppliers.memoize(rendererFactory::get);
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return memoized.get();
            }
        }, item.get());
    }
}