package com.bobmowzie.mowziesmobs.client.particle.util;

import com.bobmowzie.mowziesmobs.client.render.MMRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws {@link AdvancedParticleBase} and subclasses, which build their own vertices (ribbons, decals) instead of one
 * extracted quad. Particles keep upstream's {@code render(VertexConsumer, Camera, partialTicks)}; it runs at render time,
 * which is still the same frame as extract, so the live particle is read there.
 */
public class AdvancedParticleGroup extends ParticleGroup<AdvancedParticleBase> {
    public static final ParticleRenderType RENDER_TYPE = new ParticleRenderType("mowziesmobs:advanced", "MMA");

    public AdvancedParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTicks) {
        Map<SingleQuadParticle.Layer, List<AdvancedParticleBase>> byLayer = new LinkedHashMap<>();
        for (AdvancedParticleBase particle : particles) {
            if (particle.isScreenSpace || frustum.isVisible(particle.getRenderBoundingBox(partialTicks))) {
                byLayer.computeIfAbsent(particle.renderType, layer -> new ArrayList<>()).add(particle);
            }
        }
        return new State(byLayer, camera, partialTicks);
    }

    private record State(Map<SingleQuadParticle.Layer, List<AdvancedParticleBase>> byLayer, Camera camera, float partialTicks) implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState cameraState) {
            byLayer.forEach((layer, particles) -> collector.submitCustomGeometry(new PoseStack(), MMRenderType.particleLayer(layer), (pose, buffer) -> {
                for (AdvancedParticleBase particle : particles) {
                    particle.render(buffer, camera, partialTicks);
                }
            }));
        }
    }
}
