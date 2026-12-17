package net.dark.spiritum.client.particle;

import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.resources.Identifier;

/** Local emissive sprite and Gaussian bloom passes; leaves the world's shader pipeline intact. */
public final class SpiritParticleShaders {
    private static RenderPipeline.Builder base(String name) {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("spiritum", "pipeline/" + name))
                .withVertexShader(Identifier.fromNamespaceAndPath("spiritum", "core/spirit_particle"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("spiritum", "core/spirit_particle"))
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withCull(false)
                .withDepthStencilState(DepthStencilState.DEFAULT);
    }

    private static final RenderPipeline CORE =
//            RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT)
                    base("emissive_particle")
                        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                        .build();
    private static final RenderPipeline BLOOM =
//            RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT)
                    base("particle_bloom")
                            .withShaderDefine("SPIRIT_BLOOM")
                            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
                            .build();

    public static SingleQuadParticle.Layer type(String texture, boolean bloom) {
        return new SingleQuadParticle.Layer(
                true,
                Identifier.fromNamespaceAndPath("spiritum", "textures/particle/" + texture + ".png"),
                bloom ? stage -> BLOOM : stage -> CORE);
    }

    private SpiritParticleShaders() {}
}
