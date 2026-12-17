package net.dark.spiritum.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dark.spiritum.entity.SingingRodEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SingingRodRenderer extends EntityRenderer<SingingRodEntity, EntityRenderState> {
    private final ModelPart model;

    public SingingRodRenderer(EntityRendererProvider.Context context) {
        super(context);
        MeshDefinition data = new MeshDefinition();
        data.getRoot()
                .addOrReplaceChild(
                        "group",
                        CubeListBuilder.create()
                                .texOffs(8, 16)
                                .addBox(-2, -62, -2, 4, 2, 4)
                                .texOffs(0, 1)
                                .addBox(-1, -60, -1, 2, 60, 2)
                                .texOffs(8, 22)
                                .addBox(-2, 0, -2, 4, 2, 4),
                        PartPose.offset(0, 22, 0));
        model = LayerDefinition.create(data, 64, 64).bakeRoot();
        shadowRadius = .15f;
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(
            EntityRenderState state,
            PoseStack matrices,
            SubmitNodeCollector queue,
            CameraRenderState camera) {
        matrices.pushPose();
        matrices.translate(0, 1.5, 0);
        matrices.scale(-1, -1, 1);
        queue.submitModelPart(
                model,
                matrices,
                RenderTypes.entityTranslucentEmissive(
                        Identifier.fromNamespaceAndPath("spiritum", "textures/entity/singing_rod.png")),
                (int)Lightmap.getBrightness(Minecraft.getInstance().level.dimensionType(), 15728880),
                OverlayTexture.NO_OVERLAY,
                null);
        matrices.popPose();
        super.submit(state, matrices, queue, camera);
    }
}
