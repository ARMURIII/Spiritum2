package net.dark.spiritum.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.*;

/** Converted from supplied Blockbench files by tools/import_assets.py. */
public final class SuppliedDemonModels {
    public static LayerDefinition leech() {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition part1 =
                root.addOrReplaceChild(
                        "mouthrot",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, 22.5f, -7.5f, -0.0f, -0.0f, 0.0f));
        PartDefinition part2 =
                part1.addOrReplaceChild(
                        "body",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, 0.0f, 7.0f, -0.0f, -0.0f, 0.0f));
        part2.addOrReplaceChild(
                "cube_3",
                CubeListBuilder.create()
                        .texOffs(0, 10)
                        .mirror(false)
                        .addBox(-2.5f, -0.5f, -5.5f, 5.0f, 2.0f, 11.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        part2.addOrReplaceChild(
                "cube_4",
                CubeListBuilder.create()
                        .texOffs(30, 13)
                        .mirror(false)
                        .addBox(-2.5f, -0.5f, -6.5f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        part2.addOrReplaceChild(
                "cube_5",
                CubeListBuilder.create()
                        .texOffs(30, 13)
                        .mirror(true)
                        .addBox(0.5f, -0.5f, -6.5f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part6 =
                part2.addOrReplaceChild(
                        "tail",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, -0.5f, 5.5f, -0.0f, -0.0f, 0.0f));
        part6.addOrReplaceChild(
                "cube_7",
                CubeListBuilder.create()
                        .texOffs(0, 23)
                        .mirror(false)
                        .addBox(-2.5f, 0.0f, 0.0f, 5.0f, 0.0f, 10.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part8 =
                part2.addOrReplaceChild(
                        "leftwing",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-2.5f, -0.5f, -3.0f, -0.0f, -0.0f, 0.0f));
        part8.addOrReplaceChild(
                "cube_9",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .mirror(false)
                        .addBox(-9.0f, 0.0f, -4.5f, 9.0f, 0.0f, 10.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part10 =
                part2.addOrReplaceChild(
                        "rightwing",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(2.5f, -0.5f, -3.0f, -0.0f, -0.0f, 0.0f));
        part10.addOrReplaceChild(
                "cube_11",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .mirror(true)
                        .addBox(0.0f, 0.0f, -4.5f, 9.0f, 0.0f, 10.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        return LayerDefinition.create(data, 64, 64);
    }

    public static Map<String, AnimationDefinition> leechAnimations() {
        Map<String, AnimationDefinition> result = new LinkedHashMap<>();
        AnimationDefinition.Builder fly = AnimationDefinition.Builder.withLength(0.5f).looping();
        fly.addAnimation(
                "body",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-1.56f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(12.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(-12.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-1.56f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.625f,
                                KeyframeAnimations.degreeVec(12.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        fly.addAnimation(
                "body",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, 2.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        fly.addAnimation(
                "tail",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.08333f,
                                KeyframeAnimations.degreeVec(-13.73f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.20833f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(13.73f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        fly.addAnimation(
                "leftwing",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, -67.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.08333f,
                                KeyframeAnimations.degreeVec(27.9538f, 30.2258f, 3.3129f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(-0.0f, -22.5f, 67.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, -67.5f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        fly.addAnimation(
                "rightwing",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, 67.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.08333f,
                                KeyframeAnimations.degreeVec(
                                        27.9538f, -30.2258f, -3.3129f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(-0.0f, 22.5f, -67.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, 67.5f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        result.put("fly", fly.build());
        AnimationDefinition.Builder latch = AnimationDefinition.Builder.withLength(0.5f).looping();
        latch.addAnimation(
                "tail",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(-0.0f, 10.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(-0.0f, -10.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.625f,
                                KeyframeAnimations.degreeVec(-0.0f, 10.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        latch.addAnimation(
                "leftwing",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(38.73f, -67.13f, 7.93f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(
                                        45.2662f, -74.5665f, -0.0505f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(38.73f, -67.13f, 7.93f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(
                                        33.5831f, -59.7719f, 14.1562f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(38.73f, -67.13f, 7.93f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        latch.addAnimation(
                "leftwing",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        latch.addAnimation(
                "rightwing",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(38.73f, 67.13f, -7.93f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(
                                        33.5831f, 59.7719f, -14.1562f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(38.73f, 67.13f, -7.93f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(45.2662f, 74.5665f, 0.0505f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(38.73f, 67.13f, -7.93f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        latch.addAnimation(
                "mouthrot",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(
                                        -67.6048f, 8.4369f, -7.3454f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(-62.6f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(
                                        -67.6048f, -8.4369f, 7.3454f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(-73.23f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(
                                        -67.6048f, 8.4369f, -7.3454f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        latch.addAnimation(
                "mouthrot",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 5.0f, 1.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        result.put("latch", latch.build());
        return result;
    }

    public static LayerDefinition imp() {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition part1 =
                root.addOrReplaceChild(
                        "main",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, 24.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        PartDefinition part2 =
                part1.addOrReplaceChild(
                        "body",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, -5.5f, 0.0f, -0.0f, -0.0f, 0.0f));
        part2.addOrReplaceChild(
                "cube_3",
                CubeListBuilder.create()
                        .texOffs(0, 11)
                        .mirror(false)
                        .addBox(-3.0f, -5.5f, -2.0f, 6.0f, 6.0f, 4.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part4 =
                part2.addOrReplaceChild(
                        "leftarm",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-3.5f, -4.5f, 0.0f, -0.0f, -0.0f, 0.0f));
        part4.addOrReplaceChild(
                "cube_5",
                CubeListBuilder.create()
                        .texOffs(0, 21)
                        .mirror(false)
                        .addBox(-1.5f, -1.0f, -1.5f, 2.0f, 6.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part6 =
                part2.addOrReplaceChild(
                        "rightarm",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(3.5f, -4.5f, 0.0f, -0.0f, -0.0f, 0.0f));
        part6.addOrReplaceChild(
                "cube_7",
                CubeListBuilder.create()
                        .texOffs(0, 21)
                        .mirror(true)
                        .addBox(-0.5f, -1.0f, -1.5f, 2.0f, 6.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part8 =
                part2.addOrReplaceChild(
                        "head",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, -5.5f, 0.0f, -0.0f, -0.0f, 0.0f));
        part8.addOrReplaceChild(
                "cube_9",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .mirror(false)
                        .addBox(-4.0f, -6.0f, -2.5f, 8.0f, 6.0f, 5.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part10 =
                part8.addOrReplaceChild(
                        "lefthorn",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-6.0f, -3.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part10.addOrReplaceChild(
                "cube_11",
                CubeListBuilder.create()
                        .texOffs(10, 21)
                        .mirror(false)
                        .addBox(2.0f, -6.0f, -1.0f, 1.0f, 1.0f, 2.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        part10.addOrReplaceChild(
                "cube_12",
                CubeListBuilder.create()
                        .texOffs(20, 19)
                        .mirror(false)
                        .addBox(0.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part13 =
                part8.addOrReplaceChild(
                        "righthorn",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(6.0f, -3.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part13.addOrReplaceChild(
                "cube_14",
                CubeListBuilder.create()
                        .texOffs(10, 21)
                        .mirror(true)
                        .addBox(-3.0f, -6.0f, -1.0f, 1.0f, 1.0f, 2.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        part13.addOrReplaceChild(
                "cube_15",
                CubeListBuilder.create()
                        .texOffs(20, 19)
                        .mirror(true)
                        .addBox(-2.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part16 =
                part8.addOrReplaceChild(
                        "eyes",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        PartDefinition part17 =
                part16.addOrReplaceChild(
                        "lefteye",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-2.5f, -2.5f, -2.5f, -0.0f, -0.0f, 0.0f));
        part17.addOrReplaceChild(
                "cube_18",
                CubeListBuilder.create()
                        .texOffs(10, 24)
                        .mirror(false)
                        .addBox(-1.5f, -0.5f, 0.0f, 3.0f, 1.0f, 0.0f, new CubeDeformation(0.01f)),
                PartPose.ZERO);
        PartDefinition part19 =
                part16.addOrReplaceChild(
                        "righteye",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(2.5f, -1.5f, -2.5f, -0.0f, -0.0f, 0.0f));
        part19.addOrReplaceChild(
                "cube_20",
                CubeListBuilder.create()
                        .texOffs(10, 24)
                        .mirror(true)
                        .addBox(-1.5f, -0.5f, 0.0f, 3.0f, 1.0f, 0.0f, new CubeDeformation(0.01f)),
                PartPose.ZERO);
        PartDefinition part21 =
                part1.addOrReplaceChild(
                        "leftleg",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-2.0f, -5.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part21.addOrReplaceChild(
                "cube_22",
                CubeListBuilder.create()
                        .texOffs(20, 11)
                        .mirror(false)
                        .addBox(-1.5f, 0.0f, -1.5f, 3.0f, 5.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part23 =
                part1.addOrReplaceChild(
                        "rightleg",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(2.0f, -5.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part23.addOrReplaceChild(
                "cube_24",
                CubeListBuilder.create()
                        .texOffs(20, 11)
                        .mirror(true)
                        .addBox(-1.5f, 0.0f, -1.5f, 3.0f, 5.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        return LayerDefinition.create(data, 32, 32);
    }

    public static Map<String, AnimationDefinition> impAnimations() {
        Map<String, AnimationDefinition> result = new LinkedHashMap<>();
        AnimationDefinition.Builder run = AnimationDefinition.Builder.withLength(0.5f).looping();
        run.addAnimation(
                "body",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-0.0f, 5.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(0.0545f, -0.6226f, -5.0002f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(-0.0f, -5.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(0.0545f, 0.6226f, 5.0002f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-0.0f, 5.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "main",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "leftleg",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(12.19f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "leftleg",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.posVec(0.0f, 0.5f, 0.06f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "leftarm",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-90.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-90.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "leftarm",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "head",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(0.0545f, 0.6226f, 5.0002f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(-0.0f, 5.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(0.0545f, -0.6226f, -5.0002f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.375f,
                                KeyframeAnimations.degreeVec(-0.0f, -5.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(0.0545f, 0.6226f, 5.0002f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "rightleg",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.degreeVec(12.19f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(-22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(22.5f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "rightleg",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.125f,
                                KeyframeAnimations.posVec(0.0f, 0.5f, 0.06f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.5f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "rightarm",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(-90.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-90.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        run.addAnimation(
                "rightarm",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -0.5f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        result.put("run", run.build());
        AnimationDefinition.Builder eyes = AnimationDefinition.Builder.withLength(1.0f).looping();
        eyes.addAnimation(
                "lefteye",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.75f,
                                KeyframeAnimations.posVec(0.0f, -0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        eyes.addAnimation(
                "righteye",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, -0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.75f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        result.put("eyes", eyes.build());
        return result;
    }

    public static LayerDefinition lemure() {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition part1 =
                root.addOrReplaceChild(
                        "main",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, 18.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        PartDefinition part2 =
                part1.addOrReplaceChild(
                        "body",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part2.addOrReplaceChild(
                "cube_3",
                CubeListBuilder.create()
                        .texOffs(0, 11)
                        .mirror(false)
                        .addBox(-2.5f, -3.0f, -2.0f, 5.0f, 9.0f, 4.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part4 =
                part2.addOrReplaceChild(
                        "head",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-0.25f, -3.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part4.addOrReplaceChild(
                "cube_5",
                CubeListBuilder.create()
                        .texOffs(1, 0)
                        .mirror(false)
                        .addBox(-4.25f, -5.0f, -3.0f, 9.0f, 5.0f, 6.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part6 =
                part4.addOrReplaceChild(
                        "lefthorn",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-2.25f, -5.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part6.addOrReplaceChild(
                "cube_7",
                CubeListBuilder.create()
                        .texOffs(0, 24)
                        .mirror(false)
                        .addBox(-4.0f, -6.0f, -1.5f, 2.0f, 1.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        part6.addOrReplaceChild(
                "cube_8",
                CubeListBuilder.create()
                        .texOffs(18, 18)
                        .mirror(false)
                        .addBox(-2.0f, -6.0f, -1.5f, 3.0f, 6.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part9 =
                part4.addOrReplaceChild(
                        "righthorn",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(2.75f, -5.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part9.addOrReplaceChild(
                "cube_10",
                CubeListBuilder.create()
                        .texOffs(0, 24)
                        .mirror(true)
                        .addBox(2.0f, -6.0f, -1.5f, 2.0f, 1.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        part9.addOrReplaceChild(
                "cube_11",
                CubeListBuilder.create()
                        .texOffs(18, 18)
                        .mirror(true)
                        .addBox(-1.0f, -6.0f, -1.5f, 3.0f, 6.0f, 3.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        PartDefinition part12 =
                part4.addOrReplaceChild(
                        "eyes",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.75f, -2.0f, -3.5f, -0.0f, -0.0f, 0.0f));
        PartDefinition part13 =
                part12.addOrReplaceChild(
                        "lefteye",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-3.5f, 0.5f, 0.5f, -0.0f, -0.0f, 0.0f));
        part13.addOrReplaceChild(
                "cube_14",
                CubeListBuilder.create()
                        .texOffs(10, 24)
                        .mirror(false)
                        .addBox(-1.5f, -0.5f, 0.0f, 3.0f, 1.0f, 0.0f, new CubeDeformation(0.01f)),
                PartPose.ZERO);
        PartDefinition part15 =
                part12.addOrReplaceChild(
                        "righteye",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(3.0f, 0.0f, 0.0f, -0.0f, -0.0f, 0.0f));
        part15.addOrReplaceChild(
                "cube_16",
                CubeListBuilder.create()
                        .texOffs(10, 25)
                        .mirror(false)
                        .addBox(-2.0f, -1.0f, 0.5f, 3.0f, 1.0f, 0.0f, new CubeDeformation(0.01f)),
                PartPose.ZERO);
        PartDefinition part17 =
                part12.addOrReplaceChild(
                        "mideye",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-1.5f, -1.5f, 0.5f, -0.0f, -0.0f, 0.0f));
        part17.addOrReplaceChild(
                "cube_18",
                CubeListBuilder.create()
                        .texOffs(10, 26)
                        .mirror(false)
                        .addBox(-1.5f, -0.5f, 0.0f, 3.0f, 1.0f, 0.0f, new CubeDeformation(0.01f)),
                PartPose.ZERO);
        PartDefinition part19 =
                part2.addOrReplaceChild(
                        "arms",
                        CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.0f, -0.5f, -0.5f, 0.3491666f, -0.002736f, 0.0011996f));
        part19.addOrReplaceChild(
                "cube_20",
                CubeListBuilder.create()
                        .texOffs(18, 11)
                        .mirror(false)
                        .addBox(-3.5f, -1.5f, -3.0f, 7.0f, 3.0f, 4.0f, new CubeDeformation(0.0f)),
                PartPose.ZERO);
        return LayerDefinition.create(data, 64, 64);
    }

    public static Map<String, AnimationDefinition> lemureAnimations() {
        Map<String, AnimationDefinition> result = new LinkedHashMap<>();
        AnimationDefinition.Builder hover = AnimationDefinition.Builder.withLength(2.0f).looping();
        hover.addAnimation(
                "head",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.degreeVec(-0.0f, -0.0f, -5.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.degreeVec(-5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.5f,
                                KeyframeAnimations.degreeVec(-0.0f, -0.0f, 5.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.0f,
                                KeyframeAnimations.degreeVec(5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.5f,
                                KeyframeAnimations.degreeVec(-0.0f, -0.0f, -5.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        hover.addAnimation(
                "body",
                new AnimationChannel(
                        AnimationChannel.Targets.ROTATION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.degreeVec(2.81f, -0.0f, -2.81f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.degreeVec(-0.0f, -0.0f, -5.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.75f,
                                KeyframeAnimations.degreeVec(-5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.25f,
                                KeyframeAnimations.degreeVec(-0.0f, -0.0f, 5.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.75f,
                                KeyframeAnimations.degreeVec(5.0f, -0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.0f,
                                KeyframeAnimations.degreeVec(2.81f, -0.0f, -2.81f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.25f,
                                KeyframeAnimations.degreeVec(-0.0f, -0.0f, -5.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        hover.addAnimation(
                "body",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(1.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 1.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.posVec(-1.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.5f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, -1.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.0f,
                                KeyframeAnimations.posVec(1.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        hover.addAnimation(
                "main",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, -1.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.5f,
                                KeyframeAnimations.posVec(0.0f, 1.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.0f,
                                KeyframeAnimations.posVec(0.0f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                2.5f,
                                KeyframeAnimations.posVec(0.0f, -1.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        result.put("hover", hover.build());
        AnimationDefinition.Builder eyes = AnimationDefinition.Builder.withLength(1.0f).looping();
        eyes.addAnimation(
                "lefteye",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.75f,
                                KeyframeAnimations.posVec(0.0f, -0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        eyes.addAnimation(
                "righteye",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.0f, -0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.75f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.posVec(0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        eyes.addAnimation(
                "mideye",
                new AnimationChannel(
                        AnimationChannel.Targets.POSITION,
                        new Keyframe(
                                0.0f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.25f,
                                KeyframeAnimations.posVec(0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.5f,
                                KeyframeAnimations.posVec(0.0f, -0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                0.75f,
                                KeyframeAnimations.posVec(-0.25f, 0.0f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM),
                        new Keyframe(
                                1.0f,
                                KeyframeAnimations.posVec(0.0f, 0.25f, 0.0f),
                                AnimationChannel.Interpolations.CATMULLROM)));
        result.put("eyes", eyes.build());
        return result;
    }

    private SuppliedDemonModels() {}
}
