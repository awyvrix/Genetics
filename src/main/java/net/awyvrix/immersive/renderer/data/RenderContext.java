package net.awyvrix.immersive.renderer.data;

import com.mojang.blaze3d.vertex.PoseStack;
import net.awyvrix.immersive.core.Element;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

public record RenderContext(
        LocalPlayer player,
        Element element,
        HitResult hit,
        RenderLevelStageEvent.Stage stage,
        LevelRenderer levelRenderer,
        PoseStack poseStack,
        Matrix4f modelViewMatrix,
        Matrix4f projectionMatrix,
        int renderTick,
        DeltaTracker partialTick,
        Camera camera,
        Frustum frustum
) {}