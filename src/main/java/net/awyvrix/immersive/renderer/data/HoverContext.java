package net.awyvrix.immersive.renderer.data;

import net.awyvrix.immersive.core.Element;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;

public record HoverContext(
        GuiGraphics graphics,
        LocalPlayer player,
        Element element,
        HitResult hit
) {}