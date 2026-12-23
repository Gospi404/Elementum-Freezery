package com.gospi.freezery.client.model;

import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.EntityModel;

import com.gospi.freezery.client.renderer.PenguinRenderState;

/**
 * Общие анимации пингвина (взрослый и детёныш имеют одинаковые названия частей):
 *  - ходьба: переваливается с боку на бок (качание вокруг ступней), шаги мелкие, крылья в стороны;
 *  - покой: дышит, поглядывает по сторонам, крылья чуть подрагивают;
 *  - плавание: тело ложится горизонтально, крылья гребут, лапки болтаются сзади;
 *  - падение: падает на живот, машет крыльями и дрыгает лапками;
 *  - прыжок из воды: наклон по траектории (вверх -> вперёд -> вниз головой).
 */
public abstract class PenguinModelBase extends EntityModel<PenguinRenderState> {
	private final ModelPart rootPart;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	/** Высота центра тела (в координатах модели) — вокруг неё пингвин ложится при плавании/падении. */
	private final float centerY;
	/** На сколько опустить тело, когда пингвин лежит на животе, чтобы оно касалось земли. */
	private final float groundDrop;
	private final float baseHeadY;

	protected PenguinModelBase(ModelPart root, float centerY, float groundDrop) {
		super(root);
		this.rootPart = root;
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.leftWing = this.body.getChild("left_wing");
		this.rightWing = this.body.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
		this.centerY = centerY;
		this.groundDrop = groundDrop;
		this.baseHeadY = this.head.y;
	}

	public void setupAnim(PenguinRenderState state) {
		final float t = state.ageInTicks;
		final float pos = state.walkAnimationPos;
		final float speed = Mth.clamp(state.walkAnimationSpeed * 1.4F, 0.0F, 1.0F);
		final float swim = state.swim;
		final float fall = state.fall;
		final float leap = state.leap;
		final float land = (1.0F - swim) * (1.0F - fall) * (1.0F - leap); // 1 = просто стоит/идёт

		// ---------- Поворот всего пингвина ----------
		final float leapPitch = Mth.clamp(0.9F - state.vy * 1.3F, -0.25F, 1.5F);
		final float pitch = Mth.lerp(leap, swim * 1.45F + fall * 1.5F, leapPitch);
		final float sway = Mth.sin(pos * 0.55F) * 0.14F * speed * land;   // переваливание
		final float bob = Mth.sin(t * 0.3F) * 0.8F * swim;                // покачивание на воде

		// Поворот вокруг центра тела (pitch) и вокруг ступней (sway): компенсируем смещение точки опоры
		this.rootPart.xRot = pitch;
		this.rootPart.zRot = sway;
		this.rootPart.x = 24.0F * Mth.sin(sway);
		this.rootPart.y = this.centerY * (1.0F - Mth.cos(pitch)) + 24.0F * (1.0F - Mth.cos(sway)) + fall * this.groundDrop + bob;
		this.rootPart.z = -this.centerY * Mth.sin(pitch);

		// ---------- Голова ----------
		final float idle = land * (1.0F - speed);
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * (1.0F - fall * 0.7F) + Mth.sin(t * 0.035F) * 0.3F * idle;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD - pitch * 0.75F;
		this.head.zRot = -sway * 0.6F + Mth.sin(t * 0.05F) * 0.03F;
		this.head.y = this.baseHeadY + Mth.sin(t * 0.08F) * 0.4F * land;

		// ---------- Тело ----------
		this.body.zRot = Mth.sin(pos * 0.55F) * 0.05F * speed * land;

		// ---------- Лапки ----------
		final float step = Mth.cos(pos * 0.55F) * 0.9F * speed * land;
		final float kick = Mth.sin(t * 0.8F) * 0.5F * Math.max(swim, fall);
		this.leftLeg.xRot = step + kick;
		this.rightLeg.xRot = -step - kick;

		// ---------- Крылья ----------
		final float walkWing = 0.10F + Mth.sin(t * 0.07F) * 0.04F + Mth.abs(Mth.sin(pos * 0.55F)) * 0.45F * speed;
		final float swimWing = 0.55F + Mth.sin(t * 0.9F) * 0.55F;
		final float fallWing = 0.95F + Mth.sin(t * 0.6F) * 0.35F;
		final float leapWing = 0.55F;
		final float wing = Mth.lerp(leap, Mth.lerp(fall, Mth.lerp(swim, walkWing, swimWing), fallWing), leapWing);
		this.leftWing.zRot = -wing;
		this.rightWing.zRot = wing;
		this.leftWing.xRot = swim * 0.2F;
		this.rightWing.xRot = swim * 0.2F;
	}
}