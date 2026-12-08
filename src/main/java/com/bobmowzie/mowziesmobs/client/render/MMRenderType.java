package com.bobmowzie.mowziesmobs.client.render;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MMRenderType {
    // 26.x depth is reversed: "closer" passes GREATER_THAN_OR_EQUAL.
    private static final DepthStencilState DEPTH_TEST_NO_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
    private static final DepthStencilState NO_DEPTH_TEST = new DepthStencilState(CompareOp.ALWAYS_PASS, false);

    private static final RenderPipeline GLOW_EFFECT = RenderPipeline.builder(RenderPipelines.BEACON_BEAM_SNIPPET)
            .withLocation(MMCommon.resource("pipeline/glow_effect"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(DEPTH_TEST_NO_WRITE)
            .withCull(false)
            .build();

    private static final RenderPipeline SOLAR_FLARE = RenderPipeline.builder(RenderPipelines.BEACON_BEAM_SNIPPET)
            .withLocation(MMCommon.resource("pipeline/solar_flare"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(NO_DEPTH_TEST)
            .withCull(false)
            .build();

    private static final RenderPipeline HIGHLIGHT = RenderPipeline.builder(RenderPipelines.ENERGY_SWIRL_SNIPPET)
            .withLocation(MMCommon.resource("pipeline/highlight"))
            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
            .withDepthStencilState(DEPTH_TEST_NO_WRITE)
            .build();

    private MMRenderType() {
    }

    public static RenderType getGlowingEffect(Identifier locationIn) {
        return RenderType.create("glow_effect", RenderSetup.builder(GLOW_EFFECT).withTexture("Sampler0", locationIn).useOverlay().sortOnUpload().createRenderSetup());
    }

    public static RenderType getSolarFlare(Identifier locationIn) {
        return RenderType.create("solar_flare", RenderSetup.builder(SOLAR_FLARE).withTexture("Sampler0", locationIn).createRenderSetup());
    }

    public static RenderType highlight(Identifier resourceLocation, float x, float y) {
        return RenderType.create("highlight", RenderSetup.builder(HIGHLIGHT).withTexture("Sampler0", resourceLocation)
                .setTextureTransform(new TextureTransform.OffsetTextureTransform(x, y)).useLightmap().sortOnUpload()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup());
    }

    private static final RenderPipeline PARTICLE_NO_DEPTH_WRITE = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(MMCommon.resource("pipeline/particle_no_depth_write"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(DEPTH_TEST_NO_WRITE)
            .withCull(false)
            .build();

    private static final RenderPipeline TERRAIN_PARTICLE_NO_CULL = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(MMCommon.resource("pipeline/terrain_particle_no_cull"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .build();

    // Vanilla throws for a translucent layer without OIT pipelines when OIT is on; there the vanilla particle ones apply.
    public static final SingleQuadParticle.Layer PARTICLE_SHEET_TRANSLUCENT_NO_DEPTH = new SingleQuadParticle.Layer(true, TextureAtlas.LOCATION_PARTICLES, PARTICLE_NO_DEPTH_WRITE, RenderPipelines.OIT_PARTICLE);
    public static final SingleQuadParticle.Layer TERRAIN_SHEET_NO_CULL = new SingleQuadParticle.Layer(true, TextureAtlas.LOCATION_BLOCKS, TERRAIN_PARTICLE_NO_CULL, RenderPipelines.OIT_PARTICLE);

    private static final Map<SingleQuadParticle.Layer, RenderType> PARTICLE_LAYER_TYPES = new ConcurrentHashMap<>();

    /** Render type drawing {@code layer}'s pipeline and atlas, for particles that build their own vertices. */
    public static RenderType particleLayer(SingleQuadParticle.Layer layer) {
        return PARTICLE_LAYER_TYPES.computeIfAbsent(layer, l -> {
            RenderSetup.RenderSetupBuilder setup = RenderSetup.builder(l.pipeline()).withTexture("Sampler0", l.textureAtlasLocation()).useLightmap();
            if (l.oitPipelineSet() != null) setup.setOitPipelines(l.oitPipelineSet());
            if (l.translucent()) setup.sortOnUpload();
            return RenderType.create("mm_particle", setup.createRenderSetup());
        });
    }
}
