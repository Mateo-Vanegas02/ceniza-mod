package com.ceniza.client.render;

import com.ceniza.entity.ScreamerZombie;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Zombie;

/**
 * Modelo humanoide de las divisiones (cuerpo encorvado, codos y rodillas doblados, mandíbula suelta).
 * HumanoidModel coloca cada pieza como un humano normal en cada frame; aquí devolvemos cada pieza a su
 * pivote propio y le SUMAMOS su rotación de reposo (joroba, cabeza ladeada...) encima de la animación.
 */
public class DivisionZombieModel<T extends Zombie> extends ZombieModel<T> {
	private final ModelPart[] main;
	private final ModelPart jaw;
	private final ModelPart rightShin;
	private final ModelPart leftShin;

	public DivisionZombieModel(ModelPart root) {
		super(root);
		this.main = new ModelPart[] {this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg};
		this.jaw = this.head.hasChild("jaw") ? this.head.getChild("jaw") : null;
		this.rightShin = this.rightLeg.hasChild("right_shin") ? this.rightLeg.getChild("right_shin") : null;
		this.leftShin = this.leftLeg.hasChild("left_shin") ? this.leftLeg.getChild("left_shin") : null;
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		for (ModelPart part : this.main) {
			part.xRot = 0.0F;
			part.yRot = 0.0F;
			part.zRot = 0.0F;
		}
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		for (ModelPart part : this.main) {
			PartPose rest = part.getInitialPose();
			part.x = rest.x;
			part.y = rest.y;
			part.z = rest.z;
			part.xRot += rest.xRot;
			part.yRot += rest.yRot;
			part.zRot += rest.zRot;
		}
		// rodillas: la espinilla se dobla al levantar la pierna, así el pie se despega y no "patina"
		if (this.rightShin != null && this.leftShin != null) {
			float k = limbSwing * 0.6662F;
			this.rightShin.xRot = this.rightShin.getInitialPose().xRot + Math.max(0.0F, Mth.sin(k)) * 1.1F * limbSwingAmount;
			this.leftShin.xRot = this.leftShin.getInitialPose().xRot + Math.max(0.0F, -Mth.sin(k)) * 1.1F * limbSwingAmount;
			// cojera: una pierna arrastra un poco más que la otra
			this.leftLeg.xRot *= 0.85F;
		}
		// tambaleo de cabeza, como si el cuello no la sostuviera bien
		this.head.zRot += Mth.sin(ageInTicks * 0.07F) * 0.08F;
		if (this.jaw != null) {
			float open = 0.12F * Mth.sin(ageInTicks * 0.13F);
			if (entity.isAggressive()) {
				open += 0.25F * Mth.abs(Mth.sin(ageInTicks * 0.5F));
			}
			this.jaw.xRot = this.jaw.getInitialPose().xRot + open;
		}
		if (entity instanceof ScreamerZombie screamer && screamer.screamAnim > 0) {
			float k = Math.min(1.0F, screamer.screamAnim / 8.0F);
			if (this.jaw != null) {
				this.jaw.xRot = this.jaw.getInitialPose().xRot + 0.9F * k;
			}
			this.head.xRot -= 0.6F * k;
			this.head.zRot += Mth.sin(ageInTicks * 2.5F) * 0.12F * k;
			this.rightArm.zRot += 0.7F * k;
			this.leftArm.zRot -= 0.7F * k;
			this.rightArm.xRot += 0.9F * k;
			this.leftArm.xRot += 0.9F * k;
		}
		this.hat.copyFrom(this.head);
	}
}
