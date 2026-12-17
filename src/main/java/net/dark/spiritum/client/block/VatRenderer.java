package net.dark.spiritum.client.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.dark.spiritum.block.entity.VatBlockEntity;
import net.dark.spiritum.client.AnimationAngles;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class VatRenderer
        implements BlockEntityRenderer<VatBlockEntity, VatRenderer.State> {
    public static class State extends BlockEntityRenderState {
        Fluid fluid;
        int color;
        float rotation;
        float height;
        float waveFactor;
        BlockAndTintGetter blockRenderView;
    }

    public VatRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            VatBlockEntity vat,
            State state,
            float tickProgress,
            Vec3 cameraPos,
            ModelFeatureRenderer.CrumblingOverlay overlay) {

        BlockEntityRenderer.super.extractRenderState(
                vat, state, tickProgress, cameraPos, overlay
        );
        state.blockRenderView = (BlockAndTintGetter) vat.getLevel();
        state.fluid = vat.getFluid() == Fluids.EMPTY ? vat.getPrevFluid() : vat.getFluid();
        state.color = vat.getColor();
        state.height = vat.getHeight(tickProgress);
        state.waveFactor = Math.min((1/Math.max(1/4f,vat.getBoilingFactor(tickProgress)*vat.getBoilingFactor(tickProgress))),3.5f)*0.03f;
        if (vat.getFluid() == Fluids.EMPTY && vat.getPrevFluid() == Fluids.EMPTY)
            state.height = 0f;
        state.rotation =
            state.height == 0f
                ? 0
                : AnimationAngles.vat(Minecraft.getInstance().gui.hud.getGuiTicks(), tickProgress,30f/Math.max(0.25f,state.fluid.getTickDelay(vat.getLevel())));
    }

    @Override
    public void submit(
        State state,
        PoseStack matrices,
        SubmitNodeCollector queue,
        CameraRenderState camera) {

        if (state.height == 0f)
            return;

        matrices.pushPose();

        FluidVariant fluidVariant = FluidVariant.of(state.fluid);

        //FluidVariantRendering.getSprite(fluidVariant).atlasLocation()
        queue.submitCustomGeometry(matrices, RenderTypes.entityTranslucentCull(state.fluid.getBucket().identifier()),
            (pose, vertexConsumer) -> {
            var color = state.color == -1 || state.fluid != Fluids.WATER ?
                FluidVariantRendering.getColor(fluidVariant,state.blockRenderView,state.blockPos) :
                ARGB.opaque(state.color);

            // FluidVariantRendering.getSprite(fluidVariant).atlasLocation()
            var sprite = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidVariant.getFluid().defaultFluidState()).stillMaterial().sprite();

            if (FabricLoader.getInstance().isModLoaded("sodium") && SpriteUtil.INSTANCE.hasAnimation(sprite))
                SpriteUtil.INSTANCE.markSpriteActive(sprite); // else the sprite is not animated

            var minU = sprite.getU(2/16f);
            var maxU = sprite.getU(14/16f);
            var minV = sprite.getV(2/16f);
            var maxV = sprite.getV(14/16f);

            var light = state.fluid == Fluids.LAVA ? 15728880 : state.lightCoords;

            vertexConsumer.addVertex(pose, 2/16f,
                    (0.4f*state.height)+.4f+(Mth.sin(state.rotation/360*Mth.TWO_PI)*state.waveFactor),
                    2/16f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setColor(color).setUv(minU,minV).setLight(light).setNormal(1,1,1);

            vertexConsumer.addVertex(pose,2/16f,
                    (0.4f*state.height)+.4f+(Mth.sin((state.rotation+90)/360*Mth.TWO_PI)*state.waveFactor),
                    14/16f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setColor(color).setUv(minU,maxV).setLight(light).setNormal(1,1,1);

            vertexConsumer.addVertex(pose,14/16f,
                    (0.4f*state.height)+.4f+(Mth.sin((state.rotation+180)/360*Mth.TWO_PI)*state.waveFactor),
                    14/16f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setColor(color).setUv(maxU,maxV).setLight(light).setNormal(1,1,1);

            vertexConsumer.addVertex(pose,14/16f,
                    (0.4f*state.height)+.4f+(Mth.sin((state.rotation+270)/360*Mth.TWO_PI)*state.waveFactor),
                    2/16f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setColor(color).setUv(maxU,minV).setLight(light).setNormal(1,1,1);
        });

        matrices.popPose();
    }
}
