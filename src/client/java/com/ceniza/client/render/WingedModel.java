package com.ceniza.client.render;

import com.ceniza.entity.WingedZombie;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Alado: alas de dos tramos que se pliegan al batir, brazos tendidos hacia ti y piernas colgando. */
public class WingedModel extends HierarchicalModel<WingedZombie> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart rightTip;
	private final ModelPart leftTip;
	/** Segundo par de alas de la Arpía (null en el Alado). */
	private final ModelPart rightWing2;
	private final ModelPart leftWing2;

	public WingedModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
		this.rightTip = this.rightWing.getChild("right_wing_tip");
		this.leftTip = this.leftWing.getChild("left_wing_tip");
		this.rightWing2 = root.hasChild("right_wing2") ? root.getChild("right_wing2") : null;
		this.leftWing2 = root.hasChild("left_wing2") ? root.getChild("left_wing2") : null;
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(WingedZombie entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot += headPitch * Mth.DEG_TO_RAD;
		this.jaw.xRot += 0.2F * Mth.sin(ageInTicks * 0.2F) + 0.2F;

		float t = ageInTicks * 0.55F;
		float flap = Mth.cos(t);
		this.rightWing.zRot += 0.15F + flap * 0.6F;
		this.leftWing.zRot -= 0.15F + flap * 0.6F;
		this.rightWing.yRot += 0.35F;
		this.leftWing.yRot -= 0.35F;
		float fold = Mth.sin(t) * 0.45F;
		this.rightTip.zRot += fold;
		this.leftTip.zRot -= fold;

		if (this.rightWing2 != null) {
			float flap2 = Mth.cos(t - 1.2F);
			this.rightWing2.zRot += flap2 * 0.5F;
			this.leftWing2.zRot -= flap2 * 0.5F;
			this.rightWing2.yRot += 0.3F;
			this.leftWing2.yRot -= 0.3F;
		}
		float bob = Mth.sin(t) * 0.8F;
		for (ModelPart part : new ModelPart[] {this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg, this.rightWing, this.leftWing}) {
			part.y += bob;
		}
		if (this.rightWing2 != null) {
			this.rightWing2.y += bob;
			this.leftWing2.y += bob;
		}
		float reach = this.attackTime > 0.0F ? Mth.sin(this.attackTime * Mth.PI) * 0.6F : 0.0F;
		this.rightArm.xRot += -1.35F + Mth.cos(ageInTicks * 0.1F) * 0.08F - reach;
		this.leftArm.xRot += -1.35F - Mth.cos(ageInTicks * 0.1F) * 0.08F - reach;
		this.rightLeg.xRot += 0.25F + Mth.sin(ageInTicks * 0.2F) * 0.12F;
		this.leftLeg.xRot += 0.25F - Mth.sin(ageInTicks * 0.2F) * 0.12F;
	}
}
