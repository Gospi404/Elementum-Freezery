package com.gospi.freezery.client.model;

import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;

/** Взрослый пингвин: геометрия из ModelPenguin + анимации из PenguinModelBase. */
public class PenguinAnimModel extends PenguinModelBase {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("freezery", "penguin_anim"), "main");

	public PenguinAnimModel(ModelPart root) {
		super(root, 17.0F, 4.0F);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 29).addBox(-3.5F, -4.9167F, -3.0F, 7.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(32, 19)
				.addBox(-0.5F, -2.9167F, -5.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(1, 19).addBox(-4.5F, -6.9167F, -3.25F, 9.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.9167F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, 0.0833F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.9167F, 0.0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(26, 29).addBox(0.0F, -1.0F, -1.5F, 1.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, 1.0833F, 0.5F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(26, 29).mirror().addBox(-1.0F, -1.0F, -1.5F, 1.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(-4.5F, 1.0833F, 0.5F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(33, 16).addBox(-1.5F, 1.945F, -2.5F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(32, 26).addBox(-0.5F, 0.055F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(2.0F, 21.945F, 0.5F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(33, 16).mirror().addBox(-1.5F, 1.945F, -2.5F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(32, 26).mirror()
				.addBox(-0.5F, 0.055F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, 21.945F, 0.5F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}