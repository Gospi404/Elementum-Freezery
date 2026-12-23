package com.gospi.freezery.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import com.gospi.freezery.client.renderer.IceologerRenderState;

/**
 * КОПИЯ геометрии ModelIceologer (Blockbench) со своей анимацией и своим layer id,
 * чтобы MCreator не мог её перезаписать. Геометрия не изменена.
 *
 * Анимации: дыхание и покачивание в покое, ходьба, радость при рейде и два каста с фазами:
 *  - шипы: руки взмывают V-образно, дрожат, затем резкий выброс вперёд;
 *  - глыбы: руки поднимаются высоко над головой, голова запрокидывается к небу, затем удар вниз на цель.
 */
public class IceologerAnimModel extends EntityModel<IceologerRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("freezery", "iceologer_anim"), "main");
	private final ModelPart head, nose, headwear, body, arms, left_arm, right_arm, left_leg, right_leg;

	public IceologerAnimModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.nose = root.getChild("nose");
		this.headwear = root.getChild("headwear");
		this.body = root.getChild("body");
		this.arms = root.getChild("arms");
		this.left_arm = root.getChild("left_arm");
		this.right_arm = root.getChild("right_arm");
		this.left_leg = root.getChild("left_leg");
		this.right_leg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		partdefinition.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));
		partdefinition.addOrReplaceChild("headwear", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.45F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition arms = partdefinition.addOrReplaceChild("arms",
				CubeListBuilder.create().texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 2.95F, -1.05F, -0.7505F, 0.0F, 0.0F));
		arms.addOrReplaceChild("mirrored", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(4.0F, -23.05F, -3.05F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 21.05F, 1.05F));
		partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));
		partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
		partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, 12.0F, 0.0F));
		partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 12.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(IceologerRenderState state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		float swing = state.walkAnimationPos;
		float amount = state.walkAnimationSpeed;

		// ноги
		right_leg.xRot = Mth.cos(swing * 0.6662F) * 1.4F * amount * 0.5F;
		left_leg.xRot = Mth.cos(swing * 0.6662F + Mth.PI) * 1.4F * amount * 0.5F;

		float headTilt = 0.0F;
		float headRoll = 0.0F;
		boolean raised = state.casting || state.celebrating;
		arms.visible = !raised;
		left_arm.visible = raised;
		right_arm.visible = raised;

		if (state.casting) {
			headTilt = poseCast(state);
		} else if (state.celebrating) {
			right_arm.xRot = Mth.cos(age * 0.6662F) * 0.05F;
			left_arm.xRot = Mth.cos(age * 0.6662F) * 0.05F;
			right_arm.zRot = 2.670354F;
			left_arm.zRot = -2.3561945F;
		} else {
			// покой: дыхание скрещенных рук и лёгкое покачивание головы
			arms.xRot += Mth.sin(age * 0.08F) * 0.04F;
			arms.y += Mth.sin(age * 0.08F) * 0.15F;
			headRoll = Mth.sin(age * 0.05F) * 0.04F;
		}

		// голова (нос и шапка вращаются вокруг пивота головы)
		float yaw = state.yRot * Mth.DEG_TO_RAD;
		float pitch = state.xRot * Mth.DEG_TO_RAD + headTilt;
		head.yRot = yaw;
		head.xRot = pitch;
		head.zRot = headRoll;
		headwear.yRot = yaw;
		headwear.xRot = pitch;
		headwear.zRot = headRoll;
		nose.yRot = yaw;
		nose.xRot = pitch;
		nose.zRot = headRoll;
		nose.x = -2.0F * Mth.sin(pitch) * Mth.sin(yaw);
		nose.y = -2.0F * Mth.cos(pitch);
		nose.z = -2.0F * Mth.sin(pitch) * Mth.cos(yaw);
	}

	/** Анимация каста по фазам. Возвращает дополнительный наклон головы. */
	private float poseCast(IceologerRenderState s) {
		boolean chunks = s.chunks;
		float t = s.castTicks;
		float wob = Mth.cos(s.ageInTicks * 0.6662F);
		float warm = chunks ? 25.0F : 20.0F;
		float raiseTime = chunks ? 14.0F : 10.0F;
		float upZ = chunks ? 2.85F : 2.3561945F;
		float upX = chunks ? -0.45F : 0.0F;
		float rx, rz, headTilt;

		if (t < warm) {
			// фаза 1: подъём рук и нарастающая дрожь
			float p = smooth(t / raiseTime);
			float shake = Mth.clamp((t - raiseTime + 4.0F) / 8.0F, 0.0F, 1.0F);
			rz = Mth.lerp(p, 0.15F, upZ);
			rx = Mth.lerp(p, 0.0F, upX) + wob * (chunks ? 0.35F : 0.25F) * shake;
			headTilt = chunks ? -0.4F * p : 0.0F;
		} else {
			// фаза 2: резкий выброс магии: шипы вперёд, глыбы вниз на цель
			float p = smooth((t - warm) / 5.0F);
			rz = Mth.lerp(p, upZ, 0.3F);
			rx = Mth.lerp(p, upX, -1.45F);
			headTilt = chunks ? Mth.lerp(p, -0.4F, 0.25F) : 0.0F;
		}
		right_arm.xRot = rx;
		left_arm.xRot = rx;
		right_arm.zRot = rz;
		left_arm.zRot = -rz;
		return headTilt;
	}

	private static float smooth(float x) {
		x = Mth.clamp(x, 0.0F, 1.0F);
		return x * x * (3.0F - 2.0F * x);
	}
}