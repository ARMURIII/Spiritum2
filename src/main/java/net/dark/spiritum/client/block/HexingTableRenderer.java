package net.dark.spiritum.client.block;

import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.dark.spiritum.client.AnimationAngles;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class HexingTableRenderer
    implements BlockEntityRenderer<HexingTableBlockEntity, HexingTableRenderer.State> {
    public static class State extends BlockEntityRenderState {
        final List<ItemRenderState> items = new ArrayList<>();
        ItemRenderState poppet = new ItemRenderState();
        float yaw = 0;
        float rotation;
    }

    private final ItemModelManager models;

    public HexingTableRenderer(BlockEntityRendererFactory.Context context) {
        models = context.itemModelManager();
    }

    @Override
    public HexingTableRenderer.State createRenderState() {
        return new State();
    }

    @Override
    public void updateRenderState(
        HexingTableBlockEntity hexing,
        HexingTableRenderer.State state,
        float tickProgress,
        Vec3d cameraPos,
        ModelCommandRenderer.CrumblingOverlayCommand overlay) {

        BlockEntityRenderer.super.updateRenderState(
            hexing, state, tickProgress, cameraPos, overlay);

        state.lightmapCoordinates = WorldRenderer.BrightnessGetter.DEFAULT.packedBrightness(hexing.getWorld(),hexing.getPos().up());

        state.rotation = AnimationAngles.pedestal(MinecraftClient.getInstance().inGameHud.getTicks(),tickProgress);

        state.items.clear();
        var books = hexing.getOfferings().stream().filter(s -> s.isOf(Items.ENCHANTED_BOOK)).toList();
        for (int i = 0; i < books.size(); i++) {
            ItemRenderState item = new ItemRenderState();
            models.clearAndUpdate(
                item,
                books.get(i),
                ItemDisplayContext.GROUND,
                hexing.getWorld(),
                null,
                i);
            state.items.add(item);
        }
        ItemRenderState item = new ItemRenderState();
        models.clearAndUpdate(
            item,
            hexing.getOfferings().stream().filter(s-> s.isOf(SpiritumContent.VOODOO_POPPET)).findFirst().orElse(ItemStack.EMPTY),
            ItemDisplayContext.GROUND,
            hexing.getWorld(),
            null,
            0);
        state.poppet = item;
        state.yaw = MinecraftClient.getInstance().player.getYaw(tickProgress);
    }

    @Override
    public void render(
        State state,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        CameraRenderState camera) {

        for (int i = 0; i < state.items.size(); i++) {
            double angle = 2 * Math.PI * i / state.items.size()+Math.toRadians(state.yaw);
            double radius = state.items.size() == 1 ? 0 : .30;
            matrices.push();
            matrices.translate(
                .5 + Math.cos(angle) * radius,
                1.01,
                .5 + Math.sin(angle) * radius
            );
            matrices.scale(0.75f,0.75f,0.75f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-state.yaw));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            matrices.translate(0,-.1,0);
            state.items
                .get(i)
                .render(
                    matrices,
                    queue,
                    state.lightmapCoordinates,
                    OverlayTexture.DEFAULT_UV,
                    0);
            matrices.pop();
        }

        if (!state.poppet.isEmpty()) {
            double angle = Math.toRadians(state.rotation);
            matrices.push();
            matrices.translate(
                .5,
                1.2 + .07 * Math.sin(angle * 2),
                .5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.rotation));
            matrices.scale(.8f, .8f, .8f);
            state.poppet
                .render(
                    matrices,
                    queue,
                    state.lightmapCoordinates,
                    OverlayTexture.DEFAULT_UV,
                    0);
            matrices.pop();
        }
    }
}
