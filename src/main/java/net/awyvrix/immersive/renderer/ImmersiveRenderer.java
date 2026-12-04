package net.awyvrix.immersive.renderer;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.immersive.management.ImmersiveRenderManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = Genetics.MOD_ID, value = Dist.CLIENT)
public final class ImmersiveRenderer {

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.level == null) return;
        ImmersiveRenderManager.renderHoverInfo(player, event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.level == null) return;
        boolean isF3Open = mc.getDebugOverlay().showDebugScreen();
        boolean isAltPressed = net.minecraft.client.gui.screens.Screen.hasAltDown();

        if (isF3Open) ImmersiveRenderManager.renderRegions(event, player);
        if (isAltPressed) ImmersiveRenderManager.renderRegion(event, player);
    }
}