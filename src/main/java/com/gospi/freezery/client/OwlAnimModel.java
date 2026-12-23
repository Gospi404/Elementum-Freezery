package com.gospi.freezery.client.model;

import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.EntityModel;

import com.gospi.freezery.client.renderer.OwlRenderState;

/**
 * Сова. Анимации:
 *  - полёт: тело ложится горизонтально, крылья машут (при снижении — планирует с раскинутыми), лапки поджаты;
 *  - голова поворачивается сильнее обычного (до ~130°), в покое медленно осматривается и наклоняет голову;
 *  - уханье (дозор): сова раздувается, запрокидывает голову, крылья приоткрыты;
 *  - сон днём: голова опущена, крылья прижаты;
 *  - на земле: мелкие шажки.
 */
public class OwlAnimModel extends EntityModel<OwlRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("freezery", "owl_anim"), "main");
	/** Высота центра тела — вокруг неё сова ложится в полёте. */
	private static final float CENTER_Y = 19.5F;

	private final ModelPart rootPart;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;
	private final float baseHeadY;

	public OwlAnimModel(ModelPart root) {
		super(root);
		this.rootPart = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.leftWing = this.body.getChild("left_wing");
		this.rightWing = this.body.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
		this.baseHeadY = this.head.y;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition head = partdefinition.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 23).addBox(-4.0F, -5.9167F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(33, 20).addBox(-0.5F, -1.9167F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 15.9167F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 5.0833F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.9167F, 0.0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(34, 0).addBox(0.0F, -1.0F, -1.5F, 1.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 5.0833F, -0.5F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-1.0F, -1.0F, -1.5F, 1.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-4.0F, 5.0833F, -0.5F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(33, 16).addBox(-1.5F, 1.945F, -2.5F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(32, 26).addBox(-0.5F, 0.055F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(2.0F, 21.945F, 0.5F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(33, 16).mirror().addBox(-1.5F, 1.945F, -2.5F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(32, 26).mirror()
				.addBox(-0.5F, 0.055F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, 21.945F, 0.5F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void setupAnim(OwlRenderState state) {
		final float t = state.ageInTicks;
		final float fly = state.fly;
		final float sleep = state.sleep;
		final float hoot = state.hoot;
		final float ground = 1.0F - fly;
		final float speed = Mth.clamp(state.walkAnimationSpeed * 1.4F, 0.0F, 1.0F);
		final float glide = Mth.clamp(-state.vy * 6.0F, 0.0F, 1.0F);          // снижается -> планирует
		final float flap = Mth.sin(state.flap);
		final float pulse = 0.5F + 0.5F * Mth.sin(t * 0.8F);                    // пульс уханья

		// ---------- Поза в полёте ----------
		final float pitch = fly * Mth.clamp(0.95F - state.vy * 1.2F, 0.45F, 1.35F);
		final float lift = flap * 1.2F * fly * (1.0F - glide);
		this.rootPart.xRot = pitch;
		this.rootPart.y = CENTER_Y * (1.0F - Mth.cos(pitch)) - lift;
		this.rootPart.z = -CENTER_Y * Mth.sin(pitch);

		// ---------- Голова ----------
		final float look = state.yRot * Mth.DEG_TO_RAD;
		final float idle = ground * (1.0F - speed) * (1.0F - sleep);
		final float lookStrength = Math.min(Math.abs(look) / 1.0F, 1.0F);
		this.head.yRot = Mth.clamp(look * 1.8F, -2.3F, 2.3F) * (1.0F - sleep) + Mth.sin(t * 0.021F) * 1.1F * idle * (1.0F - lookStrength);
		this.head.xRot = (state.xRot * Mth.DEG_TO_RAD - pitch * 0.8F) * (1.0F - sleep) + sleep * 0.75F - hoot * 0.5F;
		this.head.zRot = Mth.sin(t * 0.13F) * 0.12F * lookStrength * (1.0F - sleep) + hoot * Mth.sin(t * 0.8F) * 0.08F;
		this.head.y = this.baseHeadY + sleep * 1.5F - hoot * 0.5F + Mth.sin(t * 0.07F) * 0.3F * ground;
		final float headScale = 1.0F + hoot * 0.08F * pulse;
		setScale(this.head, headScale, headScale, headScale);

		// ---------- Тело ----------
		final float puff = 1.0F + hoot * 0.15F * pulse;
		setScale(this.body, puff, 1.0F, puff);
		this.body.xRot = Mth.sin(state.walkAnimationPos * 0.9F) * 0.05F * speed * ground;

		// ---------- Крылья ----------
		final float flightWing = 0.9F + flap * 0.85F * (1.0F - glide * 0.85F) + glide * 0.15F;
		final float perchWing = (0.06F + hoot * 0.35F * pulse + Mth.sin(t * 0.05F) * 0.02F) * (1.0F - sleep * 0.6F);
		final float wing = Mth.lerp(fly, perchWing, flightWing);
		this.leftWing.zRot = -wing;
		this.rightWing.zRot = wing;
		this.leftWing.xRot = flap * 0.25F * fly;
		this.rightWing.xRot = flap * 0.25F * fly;

		// ---------- Лапки ----------
		final float step = Mth.cos(state.walkAnimationPos * 0.9F) * 0.8F * speed * ground * (1.0F - sleep);
		this.leftLeg.xRot = step + fly * 0.9F;
		this.rightLeg.xRot = -step + fly * 0.9F;
	}

	private static void setScale(ModelPart part, float x, float y, float z) {
		part.xScale = x;
		part.yScale = y;
		part.zScale = z;
	}
}