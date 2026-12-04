package net.awyvrix.immersive.renderer.data;

import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;

public record RenderData(
        BlockEntity blockEntity,
        ImmersiveLayout layout,
        Element element,
        HitResult hit
) {}