package net.awyvrix.immersive.renderer;

import net.awyvrix.immersive.core.*;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.renderer.data.RenderData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class RenderDetector {
    public static Optional<RenderData> findLook(LocalPlayer player) {
        if (!(player.pick(6.0, 0, false) instanceof BlockHitResult hit)) return Optional.empty();
        BlockEntity be = player.level().getBlockEntity(hit.getBlockPos());

        if (!(be instanceof ImmersiveLayoutProvider provider)) return Optional.empty();
        ImmersiveLayout layout = provider.layout();
        Vec3 localHit = HitRegion.toLocal(hit, be.getBlockPos());

        for (Element element : layout.elements()) {
            if (!(element instanceof RenderableElement)) continue;
            if (!(element instanceof HittableElement region)) continue;
            if (!be.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)) continue;
            if (!region.region().contains(be.getBlockState().getValue(HorizontalDirectionalBlock.FACING), localHit)) continue;
            return Optional.of(new RenderData(be, layout, element, hit));
        }

        return Optional.empty();
    }

    public static List<RenderData> findAll(LocalPlayer player) {
        if (!(player.pick(6.0, 0, false) instanceof BlockHitResult hit)) return List.of();
        BlockEntity be = player.level().getBlockEntity(hit.getBlockPos());

        if (!(be instanceof ImmersiveLayoutProvider provider)) return List.of();
        if (!be.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)) return List.of();
        ImmersiveLayout layout = provider.layout();
        List<RenderData> results = new ArrayList<>();

        for (Element element : layout.elements()) {
            if (!(element instanceof RenderableElement)) continue;
            if (!(element instanceof HittableElement)) continue;

            results.add(new RenderData(be, layout, element, hit));
        }

        return results;
    }
}