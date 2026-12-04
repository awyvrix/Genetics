package net.awyvrix.immersive.core;

import net.awyvrix.immersive.renderer.data.HoverContext;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.awyvrix.immersive.renderer.data.RenderContext;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;

public interface RenderableElement {
    @Nullable
    default Function<HoverContext, HoverResult> hoverInfo() {
        return null;
    }

    @Nullable
    default Consumer<RenderContext> renderInfo() {
        return null;
    }
}