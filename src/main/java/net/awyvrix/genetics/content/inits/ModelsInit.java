package net.awyvrix.genetics.content.inits;

import net.awyvrix.genetics.util.ModelRenderUtil;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.model.renderable.BakedModelRenderable;

public class ModelsInit {
    public static final BakedModelRenderable MATRIX_MODEL = ModelRenderUtil.load("misc/matrix", texture -> RenderType.solid());
    public static final BakedModelRenderable BLOOD_MODEL = ModelRenderUtil.load("misc/blood", texture -> RenderType.solid());
    public static final BakedModelRenderable AMETHYST_MODEL = ModelRenderUtil.load("misc/amethyst", texture -> RenderType.solid());
    public static final BakedModelRenderable SLOT_MODEL = ModelRenderUtil.load("misc/slot", texture -> RenderType.translucent());
    public static final BakedModelRenderable CONNECTOR_MODEL = ModelRenderUtil.load("misc/incubator_connection", texture -> RenderType.solid());
}