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

/** Четвероногий магмовый колосс с рогами и вулканом на спине. */
public class PyrodonModel extends HierarchicalModel<PyrodonEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PyrodonMod.id("pyrodon"), "main");
    private static final String[] LEGS = {"leg0", "leg1", "leg2", "leg3"};

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart[] legs = new ModelPart[4];

    public PyrodonModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        for (int i = 0; i < 4; i++) legs[i] = root.getChild(LEGS[i]);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-12, -4, -16, 24, 16, 32), PartPose.ZERO);
        root.addOrReplaceChild("volcano", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-8, -10, -6, 16, 6, 16)
                .texOffs(0, 50).addBox(-5, -15, -3, 10, 5, 10), PartPose.ZERO);

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(64, 50).addBox(-8, -7, -14, 16, 13, 14), PartPose.offset(0, 4, -16));
        head.addOrReplaceChild("horns", CubeListBuilder.create()
                .texOffs(64, 100).addBox(-13, -9, -8, 5, 4, 4)
                .texOffs(64, 100).addBox(8, -9, -8, 5, 4, 4)
                .texOffs(64, 100).addBox(-14, -17, -8, 3, 9, 3)
                .texOffs(64, 100).addBox(11, -17, -8, 3, 9, 3), PartPose.ZERO);
        head.addOrReplaceChild("eyes", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-6, -4, -14.5F, 4, 2, 1)
                .texOffs(0, 100).addBox(2, -4, -14.5F, 4, 2, 1), PartPose.ZERO);

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-5, 0, 16, 10, 9, 14)
                .texOffs(0, 100).addBox(-4, 0, 30, 8, 7, 6), PartPose.ZERO);

        float[][] pos = {{-10, -10}, {10, -10}, {-10, 10}, {10, 10}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild(LEGS[i], CubeListBuilder.create().texOffs(64, 50)
                    .addBox(-4, 0, -4, 8, 14, 8), PartPose.offset(pos[i][0], 10, pos[i][1]));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(PyrodonEntity entity, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;
        for (int i = 0; i < 4; i++) {
            float phase = (i == 0 || i == 3) ? 0 : Mth.PI;
            legs[i].xRot = Mth.cos(swing * 0.5F + phase) * amount;
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
