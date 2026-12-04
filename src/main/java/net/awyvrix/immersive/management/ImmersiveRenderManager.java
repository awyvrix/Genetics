package net.awyvrix.immersive.management;

import net.awyvrix.immersive.core.RenderableElement;
import net.awyvrix.immersive.renderer.RenderDetector;
import net.awyvrix.immersive.renderer.RenderUtil;
import net.awyvrix.immersive.renderer.data.HoverContext;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.awyvrix.immersive.renderer.data.RenderContext;
import net.awyvrix.immersive.renderer.data.RenderData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ImmersiveRenderManager {
    public static void renderHoverInfo(LocalPlayer player, GuiGraphics graphics) {
        Optional<RenderData> result = RenderDetector.findLook(player);

        if (result.isEmpty()) return;
        RenderData hover = result.get();

        if (!(hover.element() instanceof RenderableElement renderable)) return;
        Function<HoverContext, HoverResult> provider = renderable.hoverInfo();

        if (provider == null) return;
        HoverResult info = provider.apply(new HoverContext(graphics, player, hover.element(), hover.hit()));

        if (info == null || info.component() == null) return;
        if (info.underCrosshair()) {
            Minecraft mc = Minecraft.getInstance();

            if (mc.options.hideGui || mc.screen != null || mc.player == null) return;
            int centerX = graphics.guiWidth() / 2;
            int centerY = graphics.guiHeight() / 2;
            graphics.drawCenteredString(mc.font, info.component(), centerX, centerY + 12, 0xFFFFFF);

        } else {
            player.displayClientMessage(info.component(), true);
        }
    }

    public static void renderRegions(RenderLevelStageEvent event, LocalPlayer player) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        List<RenderData> results = RenderDetector.findAll(player);

        if (results.isEmpty()) return;
        for (RenderData hover : results) {
            if (!(hover.element() instanceof RenderableElement renderable)) continue;
            Consumer<RenderContext> provider = renderable.renderInfo();

            if (provider == null) continue;
            provider.accept(new RenderContext(
                    player, hover.element(), hover.hit(),
                    event.getStage(), event.getLevelRenderer(),
                    event.getPoseStack(), event.getModelViewMatrix(), event.getProjectionMatrix(),
                    event.getRenderTick(), event.getPartialTick(),
                    event.getCamera(), event.getFrustum()));
        }

        Minecraft.getInstance().renderBuffers().bufferSource().endBatch(RenderUtil.BOX_LINES);
    }

    public static void renderRegion(RenderLevelStageEvent event, LocalPlayer player) {
        Optional<RenderData> result = RenderDetector.findLook(player);

        if (result.isEmpty()) return;
        RenderData hover = result.get();

        if (!(hover.element() instanceof RenderableElement renderable)) return;
        Consumer<RenderContext> provider = renderable.renderInfo();

        if (provider == null) return;
        provider.accept(new RenderContext(
                player, hover.element(), hover.hit(),
                event.getStage(), event.getLevelRenderer(),
                event.getPoseStack(), event.getModelViewMatrix(), event.getProjectionMatrix(),
                event.getRenderTick(), event.getPartialTick(),
                event.getCamera(), event.getFrustum()));
    }
}