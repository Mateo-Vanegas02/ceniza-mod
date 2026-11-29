package com.ceniza.client.render;

import com.ceniza.entity.StalkerZombie;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Acechador: anda a cuatro patas con la cabeza colgando del revés y espasmos en el cuello. */
public class StalkerModel extends HierarchicalModel<StalkerZombie> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public StalkerModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(StalkerZombie entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		// la cabeza está girada 180°: el giro lateral va al revés
		this.head.yRot -= netHeadYaw * Mth.DEG_TO_RAD * 0.7F;
		this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.4F;
		float twitch = ((int) (ageInTicks / 15.0F)) % 4 == 0 ? Mth.sin(ageInTicks * 3.1F) * 0.18F : Mth.sin(ageInTicks * 0.08F) * 0.05F;
		this.head.zRot += twitch;
		this.jaw.xRot += 0.18F * Mth.sin(ageInTicks * 0.3F) + (entity.isAggressive() ? 0.35F * Mth.abs(Mth.sin(ageInTicks * 0.7F)) : 0.0F);

		float w = limbSwing * 0.8F;
		float a = Math.min(limbSwingAmount, 1.0F);
		this.rightArm.xRot += Mth.cos(w) * 0.9F * a;
		this.leftLeg.xRot += Mth.cos(w) * 0.9F * a;
		this.leftArm.xRot += Mth.cos(w + Mth.PI) * 0.9F * a;
		this.rightLeg.xRot += Mth.cos(w + Mth.PI) * 0.9F * a;
		float bounce = Mth.abs(Mth.sin(w)) * 0.8F * a;
		this.body.y -= bounce;
		this.head.y -= bounce;
		this.body.zRot += Mth.sin(w) * 0.06F * a;
		// respiración agitada
		this.body.xRot += Mth.sin(ageInTicks * 0.25F) * 0.02F;
		if (this.attackTime > 0.0F) {
			float lunge = Mth.sin(this.attackTime * Mth.PI);
			this.rightArm.xRot -= lunge * 1.2F;
			this.leftArm.xRot -= lunge * 1.2F;
			this.head.z -= lunge * 2.0F;
		}
	}
}
