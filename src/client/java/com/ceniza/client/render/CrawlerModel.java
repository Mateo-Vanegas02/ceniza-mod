package com.ceniza.client.render;

import com.ceniza.entity.CrawlerZombie;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Reptante: torso partido que se arrastra tirando con los brazos y arrastrando tripas y columna. */
public class CrawlerModel extends HierarchicalModel<CrawlerZombie> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart gut;

	public CrawlerModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.gut = this.body.getChild("gut0");
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(CrawlerZombie entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.5F;
		float pull = Mth.cos(limbSwing * 0.9F) * 0.9F * limbSwingAmount;
		this.rightArm.xRot += pull;
		this.leftArm.xRot -= pull;
		this.body.zRot += Mth.sin(limbSwing * 0.9F) * 0.1F * limbSwingAmount;
		this.body.y -= Mth.abs(Mth.sin(limbSwing * 0.9F)) * 0.6F * limbSwingAmount;
		this.head.y -= Mth.abs(Mth.sin(limbSwing * 0.9F)) * 0.4F * limbSwingAmount;
		this.gut.yRot += Mth.sin(ageInTicks * 0.12F + limbSwing) * 0.25F;
		this.jaw.xRot += 0.15F * Mth.sin(ageInTicks * 0.15F) + (entity.isAggressive() ? 0.3F * Mth.abs(Mth.sin(ageInTicks * 0.5F)) : 0.0F);
		if (this.attackTime > 0.0F) {
			float lunge = Mth.sin(this.attackTime * Mth.PI);
			this.head.z -= lunge * 2.5F;
			this.rightArm.xRot -= lunge * 0.8F;
			this.leftArm.xRot -= lunge * 0.8F;
		}
	}
}
