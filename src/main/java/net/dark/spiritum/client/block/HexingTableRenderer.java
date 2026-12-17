package net.dark.spiritum.client.block;

import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.dark.spiritum.client.AnimationAngles;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.List;

public class HexingTableRenderer
    implements BlockEntityRenderer<HexingTableBlockEntity, HexingTableRenderer.State> {
    public static class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> items = new ArrayList<>();
        ItemStackRenderState poppet = new ItemStackRenderState();
        float yaw = 0;
        float rotation;
    }

    private final ItemModelResolver models;

    public HexingTableRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    @Override
    public HexingTableRenderer.State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
        HexingTableBlockEntity hexing,
        HexingTableRenderer.State state,
        float tickProgress,
        Vec3 cameraPos,
        ModelFeatureRenderer.CrumblingOverlay overlay) {

        BlockEntityRenderer.super.extractRenderState(
            hexing, state, tickProgress, cameraPos, overlay);

        state.lightCoords = LightCoordsUtil.BrightnessGetter.DEFAULT.packedBrightness(hexing.getLevel(),hexing.getBlockPos().above());

        state.rotation = AnimationAngles.pedestal(Minecraft.getInstance().gui.hud.getGuiTicks(),tickProgress);

        state.items.clear();
        var books = hexing.getOfferings().stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).toList();
        for (int i = 0; i < books.size(); i++) {
            ItemStackRenderState item = new ItemStackRenderState();
            models.updateForTopItem(
                item,
                books.get(i),
                ItemDisplayContext.GROUND,
                hexing.getLevel(),
                null,
                i);
            state.items.add(item);
        }
        ItemStackRenderState item = new ItemStackRenderState();
        models.updateForTopItem(
            item,
            hexing.getOfferings().stream().filter(s-> s.is(SpiritumContent.VOODOO_POPPET)).findFirst().orElse(ItemStack.EMPTY),
            ItemDisplayContext.GROUND,
            hexing.getLevel(),
            null,
            0);
        state.poppet = item;
        state.yaw = Minecraft.getInstance().player.getViewYRot(tickProgress);
    }

    @Override
    public void submit(
        State state,
        PoseStack matrices,
        SubmitNodeCollector queue,
        CameraRenderState camera) {

        for (int i = 0; i < state.items.size(); i++) {
            double angle = 2 * Math.PI * i / state.items.size()+Math.toRadians(state.yaw);
            double radius = state.items.size() == 1 ? 0 : .30;
            matrices.pushPose();
            matrices.translate(
                .5 + Math.cos(angle) * radius,
                1.01,
                .5 + Math.sin(angle) * radius
            );
            matrices.scale(0.75f,0.75f,0.75f);
            matrices.mulPose((Matrix4fc) Axis.YP.rotationDegrees(-state.yaw));
            matrices.mulPose((Matrix4fc) Axis.XP.rotationDegrees(90));
            matrices.translate(0,-.1,0);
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

        if (!state.poppet.isEmpty()) {
            double angle = Math.toRadians(state.rotation);
            matrices.pushPose();
            matrices.translate(
                .5,
                1.2 + .07 * Math.sin(angle * 2),
                .5);
            matrices.mulPose((Matrix4fc) Axis.YP.rotationDegrees(state.rotation));
            matrices.scale(.8f, .8f, .8f);
            state.poppet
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
