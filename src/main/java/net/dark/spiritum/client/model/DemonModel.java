package net.dark.spiritum.client.model;

import net.dark.spiritum.client.entity.DemonRenderers.State;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DemonModel extends EntityModel<State> implements ArmedModel<State> {
    private final String kind;
    private final Map<String, KeyframeAnimation> animations = new LinkedHashMap<>();

    public DemonModel(ModelPart root, String kind) {
        super(root);
        this.kind = kind;
        var definitions =
                switch (kind) {
                    case "leech" -> SuppliedDemonModels.leechAnimations();
                    case "imp" -> SuppliedDemonModels.impAnimations();
                    default -> SuppliedDemonModels.lemureAnimations();
                };
        definitions.forEach(
                (name, definition) -> animations.put(name, definition.bake(root)));
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        long time = (long) (state.ageInTicks * 50);
        if (kind.equals("leech")) animations.get(state.latched ? "latch" : "fly").apply(time, 1);
        else if (kind.equals("lemure")) animations.get("hover").apply(time, 1);
        else
            animations
                    .get("run")
                    .applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1, 1);
        if (animations.containsKey("eyes")) animations.get("eyes").apply(time, 1);
    }

    public void showOnlyEyes() {
        root.getAllParts().forEach(part -> part.skipDraw = true);
        ModelPart eyes = root.createPartLookup().apply("eyes");
        if (eyes != null) eyes.getAllParts().forEach(part -> part.skipDraw = false);
    }

    @Override
    public void translateToHand(State state, HumanoidArm arm, PoseStack matrices) {
        root.translateAndRotate(matrices);
        ModelPart main = root.getChild("main");
        main.translateAndRotate(matrices);
        ModelPart body = main.getChild("body");
        body.translateAndRotate(matrices);
        body.getChild(arm == HumanoidArm.RIGHT ? "rightarm" : "leftarm").translateAndRotate(matrices);
        matrices.translate(0, .25, 0);
        matrices.scale(.6f, .6f, .6f);
    }
}
