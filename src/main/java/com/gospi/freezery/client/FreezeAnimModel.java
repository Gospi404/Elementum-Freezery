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

import com.gospi.freezery.client.renderer.FreezeRenderState;

// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
public class FreezeAnimModel extends EntityModel<FreezeRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("freezery", "freeze_anim"), "main");
	public final ModelPart head;
	public final ModelPart body;
	public final ModelPart body2;
	public final ModelPart body3;
	public final ModelPart body4;

	public FreezeAnimModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.body2 = root.getChild("body2");
		this.body3 = root.getChild("body3");
		this.body4 = root.getChild("body4");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(2.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition body2 = partdefinition.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 17).addBox(-7.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.5F, -0.5F));
		PartDefinition body3 = partdefinition.addOrReplaceChild("body3", CubeListBuilder.create().texOffs(20, 16).addBox(-3.5F, -1.5F, 1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.5F, 8.5F, -0.5F));
		PartDefinition body4 = partdefinition.addOrReplaceChild("body4", CubeListBuilder.create().texOffs(20, 22).addBox(1.0F, -1.5F, -8.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.5F, -0.5F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	/**
	 * Анимации Freeze:
	 *  - два кольца кубиков вращаются в разные стороны вокруг головы (верхнее: body + body3, нижнее: body2 + body4),
	 *    каждое кольцо вращается как жёсткое целое, поэтому кубики не пролезают друг сквозь друга;
	 *  - покачивание вверх-вниз, лёгкий наклон кубиков;
	 *  - зарядка шара: кубики сжимаются к голове и разгоняются, голова дрожит;
	 *  - выстрел: кубики резко раздуваются (отдача), голова откидывается;
	 *  - смерть: кубики разлетаются, падают и уменьшаются, голова падает вниз.
	 */
	public void setupAnim(FreezeRenderState state) {
		final float t = state.ageInTicks;
		final float charge = state.charge;
		final float burst = Mth.sin(state.recoil * Mth.PI);
		final float death = Mth.clamp(state.deathTicks / 20.0F, 0.0F, 1.0F);
		final float deathSq = death * death;

		// ---------- Голова ----------
		final float shiver = Mth.sin(t * 2.9F) * charge;
		this.head.x = shiver * 0.6F;
		this.head.y = 3.0F + Mth.sin(t * 0.09F) * 1.2F - charge * 1.5F + burst * 1.0F + deathSq * 18.0F;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD - burst * 0.3F;
		this.head.zRot = Mth.sin(t * 0.07F) * 0.05F + shiver * 0.08F + death * 1.3F;
		setScale(this.head, 1.0F + charge * 0.06F + burst * 0.1F - death * 0.6F);

		// ---------- Кольца кубиков ----------
		final float ringScale = 1.0F - charge * 0.25F + burst * 0.35F;  // радиус и размер: сжатие при зарядке, всплеск при выстреле
		final float spread = 1.0F + deathSq * 2.5F;                       // при смерти разлетаются
		final float cubeScale = ringScale * (1.0F - death * 0.8F);
		final float posScale = ringScale * spread;

		final float ringA = state.orbit + deathSq * 6.0F;
		final float ringB = -state.orbit * 0.7F - deathSq * 6.0F;
		final float bobA = Mth.sin(t * 0.08F) * 1.0F + deathSq * 16.0F;
		final float bobB = Mth.sin(t * 0.08F + Mth.PI) * 1.0F + deathSq * 16.0F;

		// верхнее кольцо
		orbit(this.body, 0.0F, 8.0F, 0.0F, ringA, posScale, cubeScale, bobA,
				Mth.sin(t * 0.05F) * 0.10F + shiver * 0.06F, Mth.cos(t * 0.06F) * 0.10F);
		orbit(this.body3, -1.5F, 8.5F, -0.5F, ringA, posScale, cubeScale, bobA * 1.4F,
				Mth.sin(t * 0.09F + 1.3F) * 0.15F + shiver * 0.08F, Mth.cos(t * 0.08F + 0.7F) * 0.15F);
		// нижнее кольцо (крутится в обратную сторону)
		orbit(this.body2, 0.0F, 16.5F, -0.5F, ringB, posScale, cubeScale, bobB,
				Mth.sin(t * 0.05F + 2.1F) * 0.10F + shiver * 0.06F, Mth.cos(t * 0.06F + 2.1F) * 0.10F);
		orbit(this.body4, 0.0F, 14.5F, -0.5F, ringB, posScale, cubeScale, bobB * 1.4F,
				Mth.sin(t * 0.09F + 3.4F) * 0.15F + shiver * 0.08F, Mth.cos(t * 0.08F + 4.0F) * 0.15F);
	}

	/**
	 * Жёсткий поворот детали вокруг вертикальной оси головы (x = 0, z = 0):
	 * точка крепления (px, pz) поворачивается тем же углом, что и сам кубик.
	 */
	private static void orbit(ModelPart part, float px, float py, float pz, float angle, float posScale, float cubeScale, float yOffset, float tiltX, float tiltZ) {
		float cos = Mth.cos(angle);
		float sin = Mth.sin(angle);
		part.x = (px * cos + pz * sin) * posScale;
		part.z = (-px * sin + pz * cos) * posScale;
		part.y = py + yOffset;
		part.yRot = angle;
		part.xRot = tiltX;
		part.zRot = tiltZ;
		setScale(part, cubeScale);
	}

	private static void setScale(ModelPart part, float scale) {
		part.xScale = scale;
		part.yScale = scale;
		part.zScale = scale;
	}
}