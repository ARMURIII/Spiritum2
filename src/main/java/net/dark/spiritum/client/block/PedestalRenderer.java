package net.dark.spiritum.client.block;

import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.dark.spiritum.client.AnimationAngles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.List;

public class PedestalRenderer
        implements BlockEntityRenderer<PedestalBlockEntity, PedestalRenderer.State> {
    public static class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> items = new ArrayList<>();
        float rotation;
    }

    private final ItemModelResolver models;

    public PedestalRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            PedestalBlockEntity pedestal,
            State state,
            float tickProgress,
            Vec3 cameraPos,
            ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(
                pedestal, state, tickProgress, cameraPos, overlay);
        state.rotation = AnimationAngles.pedestal(Minecraft.getInstance().gui.hud.getGuiTicks(), tickProgress);
        state.items.clear();
        // Keep every stack in storage; display up to 16 representatives to bound rendering costs.
        forItem: for (int i = 0; i < pedestal.getOfferings().size(); i++) {
            for (int j = 0; j < Math.max(1, pedestal.getOfferings().stream().mapToInt(ItemStack::getCount).sum() > 16 ?
                (pedestal.getOfferings().get(i).getCount()*16/pedestal.getOfferings().stream().mapToInt(ItemStack::getCount).sum()) : pedestal.getOfferings().get(i).getCount()
            ); j++) {
                ItemStackRenderState item = new ItemStackRenderState();
                models.updateForTopItem(
                    item,
                    pedestal.getOfferings().get(i).copyWithCount(1),
                    ItemDisplayContext.GROUND,
                    pedestal.getLevel(),
                    null,
                    i);
                state.items.add(item);
                if (state.items.size()>15)
                    break forItem;
            }
        }
    }

    @Override
    public void submit(
        State state,
        PoseStack matrices,
        SubmitNodeCollector queue,
        CameraRenderState camera) {
        for (int i = 0; i < state.items.size(); i++) {
            double angle = 2 * Math.PI * i / state.items.size() + Math.toRadians(state.rotation);
            double radius = state.items.size() == 1 ? 0 : .32;
            matrices.pushPose();
            matrices.translate(
                .5 + Math.cos(angle) * radius,
                1.15 + .07 * Math.sin(angle * 2),
                .5 + Math.sin(angle) * radius);
            matrices.mulPose((Matrix4fc) Axis.YP.rotationDegrees(state.rotation));
            matrices.scale(.55f, .55f, .55f);
            state.items
                .get(i)
                .submit(
                    matrices,
                    queue,
                    state.lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    0);
            matrices.popPose();
        }
    }
}
