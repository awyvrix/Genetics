package net.awyvrix.immersive.renderer.data;

import net.awyvrix.immersive.core.Element;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;

public record GuiRenderContext(
        GuiGraphics graphics,
        LocalPlayer player,
        Element element,
        HitResult hit
) {}