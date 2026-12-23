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

/** Детёныш: геометрия из ModelPenguin_Kid + те же анимации. */
public class PenguinKidAnimModel extends PenguinModelBase {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("freezery", "penguin_kid_anim"), "main");

	public PenguinKidAnimModel(ModelPart root) {
		super(root, 20.5F, 1.5F);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition head = partdefinition.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 9).addBox(-1.5F, -2.9167F, -2.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(18, 3).addBox(-0.5F, -1.9167F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 17.9167F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -1.5F, -2.3333F, 5.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.5F, 0.3333F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(13, 9).addBox(0.0F, -1.0F, -1.5F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, -0.5F, 0.1667F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(13, 9).mirror().addBox(-1.0F, -1.0F, -1.5F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.5F, -0.5F, 0.1667F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(15, 0).addBox(-1.5F, 1.945F, -2.5F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(24, 8).addBox(-0.5F, 0.055F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(1.5F, 21.945F, 0.5F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(15, 0).mirror().addBox(-1.5F, 1.945F, -2.5F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(24, 8).mirror()
				.addBox(-0.5F, 0.055F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-1.5F, 21.945F, 0.5F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}