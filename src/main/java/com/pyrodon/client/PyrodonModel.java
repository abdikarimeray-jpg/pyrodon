package com.pyrodon.client;

import com.pyrodon.PyrodonEntity;
import com.pyrodon.PyrodonMod;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class PyrodonModel extends HierarchicalModel<PyrodonEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PyrodonMod.id("pyrodon"), "main");

    private final ModelPart root, head, leftLeg, rightLeg, leftArm, rightArm, tail;

    public PyrodonModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-8, -6, -6, 16, 16, 12), PartPose.ZERO);
        root.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(0, 50)
                .addBox(-12, -10, -4, 8, 6, 8)
                .addBox(4, -10, -4, 8, 6, 8), PartPose.ZERO);

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 0)
                .addBox(-5, -10, -9, 10, 10, 12), PartPose.offset(0, -6, -2));
        head.addOrReplaceChild("horns", CubeListBuilder.create().texOffs(64, 100)
                .addBox(-8, -10, -3, 3, 3, 3)
                .addBox(5, -10, -3, 3, 3, 3)
                .addBox(-8, -16, -3, 2, 6, 2)
                .addBox(6, -16, -3, 2, 6, 2), PartPose.ZERO);
        head.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(0, 100)
                .addBox(-4, -7, -9.5F, 3, 2, 1)
                .addBox(1, -7, -9.5F, 3, 2, 1), PartPose.ZERO);

        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 50)
                .addBox(0, -2, -3, 6, 18, 6), PartPose.offset(8, -2, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(64, 50)
                .addBox(-6, -2, -3, 6, 18, 6), PartPose.offset(-8, -2, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(64, 50)
                .addBox(-3.5F, 0, -4, 7, 14, 8), PartPose.offset(5, 10, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(64, 50)
                .addBox(-3.5F, 0, -4, 7, 14, 8), PartPose.offset(-5, 10, 0));

        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 50)
                .addBox(-4, 0, 0, 8, 8, 12), PartPose.offset(0, 6, 5));
        tail.addOrReplaceChild("tail_end", CubeListBuilder.create().texOffs(0, 50)
                .addBox(-3, 0, 0, 6, 6, 12), PartPose.offset(0, 8, 10));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(PyrodonEntity entity, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;
        float step = Mth.cos(swing * 0.4F) * amount;
        leftLeg.xRot = step;
        rightLeg.xRot = -step;
        leftArm.xRot = -step * 0.6F;
        rightArm.xRot = step * 0.6F;
        tail.yRot = Mth.sin(age * 0.05F) * 0.25F;
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
