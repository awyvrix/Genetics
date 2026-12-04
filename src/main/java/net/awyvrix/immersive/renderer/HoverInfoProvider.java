package net.awyvrix.immersive.renderer;

import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.renderer.data.HoverContext;
import net.minecraft.network.chat.Component;

public interface HoverInfoProvider extends Element {
    Component hoverInfo(HoverContext context);
}