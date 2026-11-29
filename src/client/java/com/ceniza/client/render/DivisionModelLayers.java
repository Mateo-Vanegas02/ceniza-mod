package com.ceniza.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Geometría de todas las divisiones de zombi.
 * GENERADO por tools/z3d/build.py, que también pinta las texturas HD (4x) con las mismas UV:
 * no edites a mano, cambia el diseño en tools/z3d/models.py y vuelve a generar.
 */
@SuppressWarnings("unused")
public final class DivisionModelLayers {
	private DivisionModelLayers() {
	}

	public static LayerDefinition walker() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(82, 0).addBox(-3.5F, -5.5F, -2F, 7F, 5.5F, 4F).texOffs(28, 0).addBox(-4.5F, -12F, -2.5F, 9F, 6.5F, 5F).texOffs(106, 13).addBox(-1.5F, -14F, -1.6F, 3F, 2.5F, 3F).texOffs(76, 28).addBox(-0.75F, -11F, 2.3F, 1.5F, 1F, 0.75F).texOffs(81, 28).addBox(-0.75F, -9F, 2.6F, 1.5F, 1F, 0.75F).texOffs(86, 28).addBox(-0.75F, -7F, 2.3F, 1.5F, 1F, 0.75F).texOffs(91, 28).addBox(-0.75F, -5F, 2.6F, 1.5F, 1F, 0.75F).texOffs(96, 28).addBox(-0.75F, -3F, 2.3F, 1.5F, 1F, 0.75F).texOffs(82, 23).addBox(3.6F, -10.5F, -2F, 1.25F, 0.5F, 3.5F).texOffs(92, 23).addBox(3.6F, -9.1F, -2F, 1.25F, 0.5F, 3.5F).texOffs(102, 23).addBox(3.6F, -7.7F, -2F, 1.25F, 0.5F, 3.5F), PartPose.offsetAndRotation(0F, 11.2444F, 1F, 0.4189F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("shirt_flap", CubeListBuilder.create().texOffs(41, 23).addBox(-1.5F, 0F, -0.25F, 3F, 4F, 0.25F), PartPose.offsetAndRotation(1F, -0.2F, -2F, -0.1396F, 0F, 0.1745F));
		PartDefinition p2 = p0.addOrReplaceChild("mold_growth", CubeListBuilder.create().texOffs(17, 23).addBox(-1.5F, -1.5F, -2F, 3F, 1.5F, 3.5F).texOffs(0, 28).addBox(-0.5F, -2.5F, -1F, 2F, 1F, 2F), PartPose.offsetAndRotation(-3.5F, -12F, 0F, 0F, 0F, -0.2618F));
		PartDefinition p3 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -8F, -3.5F, 7F, 6F, 7F).texOffs(48, 13).addBox(-3F, -2F, -3.3F, 6F, 1.5F, 6F).texOffs(62, 28).addBox(-3.4F, -5.5F, -3.9F, 3F, 1F, 0.5F).texOffs(69, 28).addBox(0.6F, -5.3F, -3.8F, 2.75F, 0.75F, 0.5F).texOffs(30, 23).addBox(1F, -9.2F, -2F, 2.5F, 1.25F, 3F).texOffs(112, 23).addBox(2.2F, -8.6F, 0.5F, 1.5F, 2F, 1.5F), PartPose.offsetAndRotation(0F, -1.2556F, -4.8F, 0.1047F, 0F, -0.2443F));
		PartDefinition p4 = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
		PartDefinition p5 = p3.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 23).addBox(-2.5F, 0F, -3.2F, 5F, 1.5F, 3.5F), PartPose.offsetAndRotation(0F, -0.8F, -0.5F, 0.5585F, 0F, 0.1047F));
		PartDefinition p6 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(14, 13).addBox(-1.5F, -1.5F, -1.5F, 3F, 6.5F, 3F), PartPose.offsetAndRotation(-5.6F, 0.7444F, -3.4F, 0F, 0F, 0.1047F));
		PartDefinition p7 = p6.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(38, 13).addBox(-1.25F, 0F, -1.25F, 2.5F, 6F, 2.5F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0.384F, 0F, 0F));
		PartDefinition p8 = p7.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(62, 23).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F), PartPose.offsetAndRotation(0F, 5.7F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p9 = p8.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(118, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.25F, 0.5F), PartPose.offsetAndRotation(-1.1F, 1.7F, -0.65F, 0.3142F, 0F, -0.1571F));
		PartDefinition p10 = p8.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(54, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.75F, 0.5F), PartPose.offsetAndRotation(-0.3667F, 1.7F, -0.65F, 0.4538F, 0F, -0.0524F));
		PartDefinition p11 = p8.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(56, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.75F, 0.5F), PartPose.offsetAndRotation(0.3667F, 1.7F, -0.65F, 0.3142F, 0F, 0.0524F));
		PartDefinition p12 = p8.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(120, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.25F, 0.5F), PartPose.offsetAndRotation(1.1F, 1.7F, -0.65F, 0.4538F, 0F, 0.1571F));
		PartDefinition p13 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(26, 13).addBox(-1.5F, -1.5F, -1.5F, 3F, 6.5F, 3F), PartPose.offsetAndRotation(5.6F, 0.9444F, -3.4F, 0.1745F, 0F, -0.0698F));
		PartDefinition p14 = p13.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(118, 13).addBox(-1.25F, 0F, -1.25F, 2.5F, 3F, 2.5F).texOffs(48, 23).addBox(-1.05F, 2.925F, -0.4F, 0.75F, 4F, 0.75F).texOffs(51, 23).addBox(0.3F, 2.925F, -0.2F, 0.75F, 4F, 0.75F).texOffs(8, 28).addBox(-1.05F, 2.925F, -1.05F, 2F, 1F, 2F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p15 = p14.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(72, 23).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p16 = p15.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(122, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.5F, 0.5F), PartPose.offsetAndRotation(-1.1F, 1.7F, -0.65F, 0.3142F, 0F, -0.1571F));
		PartDefinition p17 = p15.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(58, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 4F, 0.5F), PartPose.offsetAndRotation(-0.3667F, 1.7F, -0.65F, 0.4538F, 0F, -0.0524F));
		PartDefinition p18 = p15.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(60, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 4F, 0.5F), PartPose.offsetAndRotation(0.3667F, 1.7F, -0.65F, 0.3142F, 0F, 0.0524F));
		PartDefinition p19 = p15.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(124, 23).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.5F, 0.5F), PartPose.offsetAndRotation(1.1F, 1.7F, -0.65F, 0.4538F, 0F, 0.1571F));
		PartDefinition p20 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(104, 0).addBox(-1.8F, 0F, -1.8F, 3.5F, 6.5F, 3.5F), PartPose.offsetAndRotation(-2F, 10.7444F, 0.5F, -0.1047F, 0F, 0.0524F));
		PartDefinition p21 = p20.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(56, 0).addBox(-1.6F, 0F, -1.6F, 3.25F, 7F, 3.25F).texOffs(72, 13).addBox(-1.8F, 5.4F, -3.4F, 3.5F, 1.5F, 5F), PartPose.offsetAndRotation(0F, 6F, 0F, 0.2094F, 0F, 0F));
		PartDefinition p22 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 13).addBox(-1.8F, 0F, -1.8F, 3.5F, 6.5F, 3.5F), PartPose.offsetAndRotation(2F, 10.7444F, 0.5F, -0.0349F, 0F, -0.0349F));
		PartDefinition p23 = p22.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(69, 0).addBox(-1.6F, 0F, -1.6F, 3.25F, 7F, 3.25F).texOffs(89, 13).addBox(-1.8F, 5.4F, -3.4F, 3.5F, 1.5F, 5F), PartPose.offsetAndRotation(0F, 6F, 0F, 0.1047F, 0F, 0F));
		PartDefinition p24 = p0.addOrReplaceChild("chest_rib0", CubeListBuilder.create().texOffs(16, 28).addBox(-2.6F, 0F, -0.6F, 5F, 0.5F, 0.75F), PartPose.offsetAndRotation(0F, -10.6F, -2.6F, 0F, 0F, -0.0349F));
		PartDefinition p25 = p0.addOrReplaceChild("chest_rib1", CubeListBuilder.create().texOffs(40, 28).addBox(-2.3F, 0F, -0.6F, 4.5F, 0.5F, 0.75F), PartPose.offsetAndRotation(0F, -9.35F, -2.6F, 0F, 0F, 0.0349F));
		PartDefinition p26 = p0.addOrReplaceChild("chest_rib2", CubeListBuilder.create().texOffs(28, 28).addBox(-2.6F, 0F, -0.6F, 5F, 0.5F, 0.75F), PartPose.offsetAndRotation(0F, -8.1F, -2.6F, 0F, 0F, -0.0349F));
		PartDefinition p27 = p0.addOrReplaceChild("chest_rib3", CubeListBuilder.create().texOffs(51, 28).addBox(-2.3F, 0F, -0.6F, 4.5F, 0.5F, 0.75F), PartPose.offsetAndRotation(0F, -6.85F, -2.6F, 0F, 0F, 0.0349F));
		return LayerDefinition.create(mesh, 128, 32);
	}

	public static LayerDefinition runner() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 12).addBox(-2.75F, -5F, -1.5F, 5.5F, 5F, 3F).texOffs(25, 0).addBox(-3.5F, -11F, -2F, 7F, 6F, 4F).texOffs(113, 12).addBox(-1F, -13.5F, -1F, 2F, 2.5F, 2F).texOffs(86, 12).addBox(-0.5F, -11F, -2.3F, 1F, 5.5F, 0.5F).texOffs(66, 20).addBox(-3.4F, -10.6F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(73, 20).addBox(-3.4F, -9.3F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(80, 20).addBox(-3.4F, -8F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(87, 20).addBox(-3.4F, -6.7F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(94, 20).addBox(0.6F, -10.6F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(101, 20).addBox(0.6F, -9.3F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(108, 20).addBox(0.6F, -8F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(115, 20).addBox(0.6F, -6.7F, -2.35F, 2.75F, 0.5F, 0.5F).texOffs(36, 20).addBox(-0.6F, -11.5F, 1.8F, 1.25F, 1F, 1F).texOffs(41, 20).addBox(-0.6F, -9.6F, 1.8F, 1.25F, 1F, 1F).texOffs(46, 20).addBox(-0.6F, -7.7F, 1.8F, 1.25F, 1F, 1F).texOffs(51, 20).addBox(-0.6F, -5.8F, 1.8F, 1.25F, 1F, 1F).texOffs(56, 20).addBox(-0.6F, -3.9F, 1.8F, 1.25F, 1F, 1F).texOffs(61, 20).addBox(-0.6F, -2F, 1.8F, 1.25F, 1F, 1F).texOffs(39, 12).addBox(-3F, -1.6F, -1.7F, 6F, 2F, 3.5F), PartPose.offsetAndRotation(0F, 10.7255F, 1F, 0.5934F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("rag_flap", CubeListBuilder.create().texOffs(121, 12).addBox(-1.5F, 0F, -0.2F, 3F, 4.5F, 0.25F), PartPose.offsetAndRotation(-1F, 0.3F, -1.7F, -0.1047F, 0F, -0.1396F));
		PartDefinition p2 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -6.6F, -3.2F, 6F, 5.5F, 6.25F).texOffs(17, 12).addBox(-2.6F, -1.2F, -3.4F, 5.25F, 1.5F, 5.5F).texOffs(24, 20).addBox(-3.1F, -4.9F, -3.7F, 2.5F, 0.75F, 0.5F).texOffs(30, 20).addBox(0.5F, -4.9F, -3.7F, 2.5F, 0.75F, 0.5F), PartPose.offsetAndRotation(0F, 0.2671F, -7.486F, 0.1745F, 0F, 0.1571F));
		PartDefinition p3 = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
		PartDefinition p4 = p2.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(97, 12).addBox(-2.3F, 0F, -2.9F, 4.5F, 1.25F, 3.25F), PartPose.offsetAndRotation(0F, 0.2F, -0.6F, 0.4189F, 0F, -0.0873F));
		PartDefinition p5 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(101, 0).addBox(-1.1F, -1.5F, -1.1F, 2.25F, 6.75F, 2.25F), PartPose.offsetAndRotation(-4.6F, 2.0206F, -4.8715F, 0F, 0F, 0.0698F));
		PartDefinition p6 = p5.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(65, 0).addBox(-1F, 0F, -1F, 2F, 7.5F, 2F), PartPose.offsetAndRotation(0F, 4.8F, 0F, 0.3142F, 0F, 0F));
		PartDefinition p7 = p6.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(8, 20).addBox(-1.2F, 0F, -0.8F, 2.5F, 1.5F, 1.5F), PartPose.offsetAndRotation(0F, 7.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p8 = p7.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(0, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(-0.8F, 1.3F, -0.5F, 0.3142F, 0F, -0.1571F));
		PartDefinition p9 = p7.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(89, 12).addBox(-0.25F, 0F, -0.25F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(-0.2667F, 1.3F, -0.5F, 0.4538F, 0F, -0.0524F));
		PartDefinition p10 = p7.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(91, 12).addBox(-0.25F, 0F, -0.25F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(0.2667F, 1.3F, -0.5F, 0.3142F, 0F, 0.0524F));
		PartDefinition p11 = p7.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(2, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(0.8F, 1.3F, -0.5F, 0.4538F, 0F, 0.1571F));
		PartDefinition p12 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(110, 0).addBox(-1.1F, -1.5F, -1.1F, 2.25F, 6.75F, 2.25F), PartPose.offsetAndRotation(4.6F, 2.0206F, -4.8715F, 0.1047F, 0F, -0.0698F));
		PartDefinition p13 = p12.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(73, 0).addBox(-1F, 0F, -1F, 2F, 7.5F, 2F), PartPose.offsetAndRotation(0F, 4.8F, 0F, 0.4189F, 0F, 0F));
		PartDefinition p14 = p13.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(16, 20).addBox(-1.2F, 0F, -0.8F, 2.5F, 1.5F, 1.5F), PartPose.offsetAndRotation(0F, 7.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p15 = p14.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(4, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(-0.8F, 1.3F, -0.5F, 0.3142F, 0F, -0.1571F));
		PartDefinition p16 = p14.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(93, 12).addBox(-0.25F, 0F, -0.25F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(-0.2667F, 1.3F, -0.5F, 0.4538F, 0F, -0.0524F));
		PartDefinition p17 = p14.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(95, 12).addBox(-0.25F, 0F, -0.25F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(0.2667F, 1.3F, -0.5F, 0.3142F, 0F, 0.0524F));
		PartDefinition p18 = p14.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(6, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(0.8F, 1.3F, -0.5F, 0.4538F, 0F, 0.1571F));
		PartDefinition p19 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(81, 0).addBox(-1.3F, 0F, -1.3F, 2.5F, 6.5F, 2.5F), PartPose.offsetAndRotation(-1.7F, 10.2255F, 0.8F, -0.1745F, 0F, 0.0698F));
		PartDefinition p20 = p19.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(47, 0).addBox(-1.1F, 0F, -1.1F, 2.25F, 7.25F, 2.25F).texOffs(58, 12).addBox(-1.2F, 6.1F, -3.1F, 2.5F, 1.25F, 4.25F), PartPose.offsetAndRotation(0F, 6.1F, 0F, 0.3142F, 0F, 0F));
		PartDefinition p21 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(91, 0).addBox(-1.3F, 0F, -1.3F, 2.5F, 6.5F, 2.5F), PartPose.offsetAndRotation(1.7F, 10.2255F, 0.8F, -0.0349F, 0F, -0.0524F));
		PartDefinition p22 = p21.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(56, 0).addBox(-1.1F, 0F, -1.1F, 2.25F, 7.25F, 2.25F).texOffs(72, 12).addBox(-1.2F, 6.1F, -3.1F, 2.5F, 1.25F, 4.25F), PartPose.offsetAndRotation(0F, 6.1F, 0F, 0.1396F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 32);
	}

	public static LayerDefinition brute() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 17).addBox(-5F, -5F, -3.5F, 10F, 5F, 7F).texOffs(0, 0).addBox(-7F, -12.5F, -4.5F, 14F, 7.5F, 9F).texOffs(92, 29).addBox(-5F, -14.5F, 0F, 10F, 4F, 5.5F).texOffs(56, 29).addBox(-5.2F, -1F, -3.8F, 10.5F, 2.5F, 7.5F), PartPose.offsetAndRotation(0F, 12.0836F, 1.5F, 0.5236F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("spike0", CubeListBuilder.create().texOffs(38, 49).addBox(-0.7F, -4.5F, -0.7F, 1.5F, 4.5F, 1.5F), PartPose.offsetAndRotation(-3.5F, -13.5F, 3F, -0.4363F, 0F, -0.3491F));
		PartDefinition p2 = p0.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(56, 49).addBox(-0.7F, -3.5F, -0.7F, 1.5F, 3.5F, 1.5F), PartPose.offsetAndRotation(-0.6F, -13.5F, 3F, -0.4363F, 0F, 0F));
		PartDefinition p3 = p0.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(44, 49).addBox(-0.7F, -4.5F, -0.7F, 1.5F, 4.5F, 1.5F), PartPose.offsetAndRotation(2.4F, -13.5F, 3F, -0.4363F, 0F, 0.3142F));
		PartDefinition p4 = p0.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(62, 49).addBox(-0.7F, -3.5F, -0.7F, 1.5F, 3.5F, 1.5F), PartPose.offsetAndRotation(-2F, -11F, 3.5F, -0.7854F, 0F, -0.1396F));
		PartDefinition p5 = p0.addOrReplaceChild("spike4", CubeListBuilder.create().texOffs(50, 49).addBox(-0.7F, -4.5F, -0.7F, 1.5F, 4.5F, 1.5F), PartPose.offsetAndRotation(1.2F, -11F, 3.5F, -0.7854F, 0F, 0.1745F));
		PartDefinition p6 = p0.addOrReplaceChild("plate0", CubeListBuilder.create().texOffs(72, 40).addBox(-2.5F, -1.5F, -3F, 5F, 1.5F, 6F), PartPose.offsetAndRotation(-6F, -12.5F, -0.5F, 0F, 0F, -0.3142F));
		PartDefinition p7 = p0.addOrReplaceChild("plate2", CubeListBuilder.create().texOffs(94, 40).addBox(-2.5F, -1.5F, -3F, 5F, 1.5F, 6F), PartPose.offsetAndRotation(6F, -12.5F, -0.5F, 0F, 0F, 0.3142F));
		PartDefinition p8 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(69, 17).addBox(-3F, -5.5F, -3F, 6F, 5F, 6F).texOffs(0, 56).addBox(-3.2F, -4.1F, -3.5F, 6.5F, 1F, 0.75F), PartPose.offsetAndRotation(0F, 6.3073F, -8.8971F, -0.0698F, 0F, 0F));
		PartDefinition p9 = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
		PartDefinition p10 = p8.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 49).addBox(-3.4F, 0F, -3.8F, 6.75F, 2.25F, 4.5F).texOffs(114, 49).addBox(-2.6F, -1.6F, -3.7F, 0.75F, 1.5F, 0.75F).texOffs(117, 49).addBox(1.8F, -1.6F, -3.7F, 0.75F, 1.5F, 0.75F), PartPose.offsetAndRotation(0F, -0.8F, 0F, 0.1396F, 0F, 0F));
		PartDefinition p11 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(74, 0).addBox(-3F, -1.5F, -3F, 6F, 7.5F, 6F), PartPose.offsetAndRotation(-9F, 3.0573F, -4.5F, 0F, 0F, 0.1396F));
		PartDefinition p12 = p11.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(46, 0).addBox(-3.5F, 0F, -3.5F, 7F, 8F, 7F), PartPose.offsetAndRotation(0F, 5.5F, 0F, 0.2793F, 0F, 0F));
		PartDefinition p13 = p12.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(0, 40).addBox(-3.25F, 0F, -2.75F, 6.5F, 3.5F, 5.5F), PartPose.offsetAndRotation(0F, 7.7F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p14 = p13.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(68, 49).addBox(-0.75F, 0F, -0.75F, 1.5F, 3F, 1.5F), PartPose.offsetAndRotation(-2.85F, 3.2F, -1.95F, 0.3142F, 0F, -0.1047F));
		PartDefinition p15 = p13.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(74, 49).addBox(-0.75F, 0F, -0.75F, 1.5F, 3.5F, 1.5F), PartPose.offsetAndRotation(0F, 3.2F, -1.95F, 0.4538F, 0F, 0F));
		PartDefinition p16 = p13.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(80, 49).addBox(-0.75F, 0F, -0.75F, 1.5F, 3.5F, 1.5F), PartPose.offsetAndRotation(2.85F, 3.2F, -1.95F, 0.3142F, 0F, 0.1047F));
		PartDefinition p17 = p12.addOrReplaceChild("arm_spike0", CubeListBuilder.create().texOffs(94, 49).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F), PartPose.offsetAndRotation(-3.5F, 1.5F, 0.5F, 0F, 0F, 0.9599F));
		PartDefinition p18 = p12.addOrReplaceChild("arm_spike1", CubeListBuilder.create().texOffs(98, 49).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F), PartPose.offsetAndRotation(-3.5F, 3.9F, 0.5F, 0F, 0F, 1.0472F));
		PartDefinition p19 = p12.addOrReplaceChild("arm_spike2", CubeListBuilder.create().texOffs(102, 49).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F), PartPose.offsetAndRotation(-3.5F, 6.3F, 0.5F, 0F, 0F, 1.1345F));
		PartDefinition p20 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(34, 17).addBox(-2.2F, -1.5F, -2.2F, 4.5F, 7F, 4.5F), PartPose.offsetAndRotation(7.6F, 3.5573F, -4.5F, 0.1047F, 0F, -0.1047F));
		PartDefinition p21 = p20.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(52, 17).addBox(-2.1F, 0F, -2.1F, 4.25F, 7.5F, 4.25F), PartPose.offsetAndRotation(0F, 5F, 0F, 0.3491F, 0F, 0F));
		PartDefinition p22 = p21.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(23, 49).addBox(-2.1F, 0F, -1.6F, 4.25F, 2.5F, 3.25F), PartPose.offsetAndRotation(0F, 7.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p23 = p22.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(106, 49).addBox(-0.5F, 0F, -0.5F, 1F, 2.75F, 1F), PartPose.offsetAndRotation(-1.7F, 2.1F, -1.05F, 0.3142F, 0F, -0.1571F));
		PartDefinition p24 = p22.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(86, 49).addBox(-0.5F, 0F, -0.5F, 1F, 3.25F, 1F), PartPose.offsetAndRotation(-0.5667F, 2.1F, -1.05F, 0.4538F, 0F, -0.0524F));
		PartDefinition p25 = p22.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(90, 49).addBox(-0.5F, 0F, -0.5F, 1F, 3.25F, 1F), PartPose.offsetAndRotation(0.5667F, 2.1F, -1.05F, 0.3142F, 0F, 0.0524F));
		PartDefinition p26 = p22.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(110, 49).addBox(-0.5F, 0F, -0.5F, 1F, 2.75F, 1F), PartPose.offsetAndRotation(1.7F, 2.1F, -1.05F, 0.4538F, 0F, 0.1571F));
		PartDefinition p27 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(93, 17).addBox(-2.5F, 0F, -2.5F, 5F, 5.5F, 5F), PartPose.offsetAndRotation(-3.4F, 12.0836F, 1.5F, -0.1047F, 0F, 0.0698F));
		PartDefinition p28 = p27.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(20, 29).addBox(-2.3F, 0F, -2.3F, 4.5F, 6.5F, 4.5F).texOffs(24, 40).addBox(-2.5F, 5F, -4.5F, 5F, 1.5F, 6.75F), PartPose.offsetAndRotation(0F, 5F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p29 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 29).addBox(-2.5F, 0F, -2.5F, 5F, 5.5F, 5F), PartPose.offsetAndRotation(3.4F, 12.0836F, 1.5F, -0.0349F, 0F, -0.0524F));
		PartDefinition p30 = p29.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(38, 29).addBox(-2.3F, 0F, -2.3F, 4.5F, 6.5F, 4.5F).texOffs(48, 40).addBox(-2.5F, 5F, -4.5F, 5F, 1.5F, 6.75F), PartPose.offsetAndRotation(0F, 5F, 0F, 0.1047F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition bloater() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -9F, -6F, 12F, 8.5F, 10.5F).texOffs(58, 30).addBox(-5F, -8F, -7.5F, 10F, 6.5F, 1.5F).texOffs(73, 0).addBox(-7F, -7.5F, -4.5F, 1F, 6F, 7.5F).texOffs(90, 0).addBox(6F, -7.5F, -4.5F, 1F, 6F, 7.5F).texOffs(16, 19).addBox(-4F, -1F, -5F, 8F, 1.25F, 8F).texOffs(48, 19).addBox(-4.5F, -13F, -3F, 9F, 4.5F, 5.5F).texOffs(0, 30).addBox(-4.4F, -1.2F, -3.2F, 8.75F, 2.5F, 6.5F).texOffs(64, 39).addBox(0.9F, -7.6F, -9.3F, 2.25F, 2.25F, 2.25F).texOffs(15, 46).addBox(-4.8F, -4.8F, -8.8F, 1.5F, 1.5F, 1.5F).texOffs(112, 39).addBox(5.4F, -6F, -2.7F, 2F, 2F, 2F).texOffs(0, 46).addBox(-7.5F, -6.9F, -1.2F, 1.75F, 1.75F, 1.75F).texOffs(21, 46).addBox(-1.75F, -10.35F, -4.45F, 1.5F, 1.5F, 1.5F).texOffs(27, 46).addBox(2.9F, -3.4F, -7.5F, 1.25F, 1.25F, 1.25F).texOffs(120, 39).addBox(-3.5F, -8F, 2.7F, 2F, 2F, 2F).texOffs(32, 46).addBox(3.4F, -12.1F, -2.8F, 1.25F, 1.25F, 1.25F), PartPose.offsetAndRotation(0F, 11.988F, 0.5F, 0.1396F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("gut0", CubeListBuilder.create().texOffs(73, 39).addBox(-0.9F, 0F, -0.9F, 1.75F, 3F, 1.75F), PartPose.offsetAndRotation(-0.5F, -1.2F, -6.8F, 0.2618F, 0F, 0.1745F));
		PartDefinition p2 = p1.addOrReplaceChild("gut1", CubeListBuilder.create().texOffs(80, 39).addBox(-0.9F, 0F, -0.9F, 1.75F, 3F, 1.75F), PartPose.offsetAndRotation(0F, 2.6F, 0F, 0.3491F, 0F, -0.0349F));
		PartDefinition p3 = p2.addOrReplaceChild("gut2", CubeListBuilder.create().texOffs(87, 39).addBox(-0.9F, 0F, -0.9F, 1.75F, 3F, 1.75F), PartPose.offsetAndRotation(0F, 2.6F, 0F, 0.3491F, 0F, -0.2443F));
		PartDefinition p4 = p0.addOrReplaceChild("gut_b", CubeListBuilder.create().texOffs(40, 39).addBox(-0.7F, 0F, -0.7F, 1.5F, 4.5F, 1.5F), PartPose.offsetAndRotation(1.6F, -1.2F, -6.5F, 0.1396F, 0F, -0.1047F));
		PartDefinition p5 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(45, 0).addBox(-3.5F, -6.5F, -3.5F, 7F, 6.5F, 7F).texOffs(31, 30).addBox(-3.9F, -3.2F, -3F, 7.75F, 2.5F, 5.5F), PartPose.offsetAndRotation(0F, 0.1821F, -2.3765F, 0.0698F, 0F, 0.1047F));
		PartDefinition p6 = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
		PartDefinition p7 = p5.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(46, 39).addBox(-2.6F, 0F, -3.3F, 5.25F, 1.25F, 3.5F), PartPose.offsetAndRotation(0F, -0.3F, -0.2F, 0.3142F, 0F, 0F));
		PartDefinition p8 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(81, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 5F, 3F), PartPose.offsetAndRotation(-6.4F, 0.6048F, -1.1701F, 0F, 0F, 0.2443F));
		PartDefinition p9 = p8.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(105, 30).addBox(-1.3F, 0F, -1.3F, 2.5F, 4.75F, 2.5F), PartPose.offsetAndRotation(0F, 3F, 0F, 0.2094F, 0F, 0F));
		PartDefinition p10 = p9.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(94, 39).addBox(-1.3F, 0F, -1F, 2.5F, 1.5F, 2F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p11 = p10.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(37, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.25F, 0.5F), PartPose.offsetAndRotation(-0.9F, 1.3F, -0.65F, 0.3142F, 0F, -0.1571F));
		PartDefinition p12 = p10.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(7, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.75F, 0.5F), PartPose.offsetAndRotation(-0.3F, 1.3F, -0.65F, 0.4538F, 0F, -0.0524F));
		PartDefinition p13 = p10.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(9, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.75F, 0.5F), PartPose.offsetAndRotation(0.3F, 1.3F, -0.65F, 0.3142F, 0F, 0.0524F));
		PartDefinition p14 = p10.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(39, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.25F, 0.5F), PartPose.offsetAndRotation(0.9F, 1.3F, -0.65F, 0.4538F, 0F, 0.1571F));
		PartDefinition p15 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(93, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 5F, 3F), PartPose.offsetAndRotation(6.4F, 0.6048F, -1.1701F, 0F, 0F, -0.2443F));
		PartDefinition p16 = p15.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(115, 30).addBox(-1.3F, 0F, -1.3F, 2.5F, 4.75F, 2.5F), PartPose.offsetAndRotation(0F, 3F, 0F, 0.2793F, 0F, 0F));
		PartDefinition p17 = p16.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(103, 39).addBox(-1.3F, 0F, -1F, 2.5F, 1.5F, 2F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p18 = p17.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(41, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.25F, 0.5F), PartPose.offsetAndRotation(-0.9F, 1.3F, -0.65F, 0.3142F, 0F, -0.1571F));
		PartDefinition p19 = p17.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(11, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.75F, 0.5F), PartPose.offsetAndRotation(-0.3F, 1.3F, -0.65F, 0.4538F, 0F, -0.0524F));
		PartDefinition p20 = p17.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(13, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.75F, 0.5F), PartPose.offsetAndRotation(0.3F, 1.3F, -0.65F, 0.3142F, 0F, 0.0524F));
		PartDefinition p21 = p17.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(43, 46).addBox(-0.3F, 0F, -0.3F, 0.5F, 2.25F, 0.5F), PartPose.offsetAndRotation(0.9F, 1.3F, -0.65F, 0.4538F, 0F, 0.1571F));
		PartDefinition p22 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(77, 19).addBox(-2.3F, 0F, -2.3F, 4.5F, 5.5F, 4.5F), PartPose.offsetAndRotation(-2.9F, 11.988F, 0.5F, -0.0698F, 0F, 0.0524F));
		PartDefinition p23 = p22.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(107, 0).addBox(-2F, 0F, -2F, 4F, 6.5F, 4F).texOffs(0, 39).addBox(-2.1F, 5.2F, -3.6F, 4.25F, 1.5F, 5.5F), PartPose.offsetAndRotation(0F, 5.1F, 0F, 0.1047F, 0F, 0F));
		PartDefinition p24 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(95, 19).addBox(-2.3F, 0F, -2.3F, 4.5F, 5.5F, 4.5F), PartPose.offsetAndRotation(2.9F, 11.988F, 0.5F, -0.0349F, 0F, -0.0524F));
		PartDefinition p25 = p24.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(0, 19).addBox(-2F, 0F, -2F, 4F, 6.5F, 4F).texOffs(20, 39).addBox(-2.1F, 5.2F, -3.6F, 4.25F, 1.5F, 5.5F), PartPose.offsetAndRotation(0F, 5.1F, 0F, 0.0698F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition crawler() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -2.6F, -5.5F, 9F, 5F, 8.5F).texOffs(21, 14).addBox(-3.6F, -2.2F, 3F, 7.25F, 4F, 2F).texOffs(107, 14).addBox(4.4F, -1.8F, -4.5F, 0.5F, 0.5F, 3.5F).texOffs(115, 14).addBox(4.4F, -0.4F, -4.5F, 0.5F, 0.5F, 3.5F).texOffs(0, 21).addBox(4.4F, 1F, -4.5F, 0.5F, 0.5F, 3.5F), PartPose.offsetAndRotation(0F, 19.5246F, 0.5F, 0.0698F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("vert0", CubeListBuilder.create().texOffs(16, 21).addBox(-0.7F, -0.6F, 0F, 1.5F, 1.25F, 1.5F), PartPose.offsetAndRotation(0F, -0.6F, 4.6F, 0.1396F, 0.1047F, 0F));
		PartDefinition p2 = p1.addOrReplaceChild("vert1", CubeListBuilder.create().texOffs(22, 21).addBox(-0.7F, -0.6F, 0F, 1.5F, 1.25F, 1.5F), PartPose.offsetAndRotation(0F, 0F, 1.5F, 0.1396F, 0.0349F, 0F));
		PartDefinition p3 = p2.addOrReplaceChild("vert2", CubeListBuilder.create().texOffs(28, 21).addBox(-0.7F, -0.6F, 0F, 1.5F, 1.25F, 1.5F), PartPose.offsetAndRotation(0F, 0F, 1.5F, 0.1396F, -0.0349F, 0F));
		PartDefinition p4 = p3.addOrReplaceChild("vert3", CubeListBuilder.create().texOffs(34, 21).addBox(-0.7F, -0.6F, 0F, 1.5F, 1.25F, 1.5F), PartPose.offsetAndRotation(0F, 0F, 1.5F, 0.1396F, -0.1047F, 0F));
		PartDefinition p5 = p0.addOrReplaceChild("gut0", CubeListBuilder.create().texOffs(52, 14).addBox(-0.9F, -0.9F, 0F, 1.75F, 1.75F, 2.75F), PartPose.offsetAndRotation(1.2F, 1F, 4.4F, -0.1047F, -0.3491F, 0F));
		PartDefinition p6 = p5.addOrReplaceChild("gut1", CubeListBuilder.create().texOffs(61, 14).addBox(-0.9F, -0.9F, 0F, 1.75F, 1.75F, 2.75F), PartPose.offsetAndRotation(0F, 0F, 2.6F, 0F, -0.0349F, 0F));
		PartDefinition p7 = p6.addOrReplaceChild("gut2", CubeListBuilder.create().texOffs(70, 14).addBox(-0.9F, -0.9F, 0F, 1.75F, 1.75F, 2.75F), PartPose.offsetAndRotation(0F, 0F, 2.6F, 0.1047F, 0.2793F, 0F));
		PartDefinition p8 = p0.addOrReplaceChild("gut_b", CubeListBuilder.create().texOffs(40, 14).addBox(-0.7F, -0.7F, 0F, 1.5F, 1.5F, 4.5F), PartPose.offsetAndRotation(-1.5F, 1.4F, 4.4F, -0.1745F, 0.4363F, 0F));
		PartDefinition p9 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(35, 0).addBox(-3.5F, -6F, -6.6F, 7F, 6F, 7F).texOffs(101, 0).addBox(-3.2F, -0.2F, -6.4F, 6.5F, 1.5F, 6F), PartPose.offsetAndRotation(0F, 17.5246F, -5.2F, -0.2094F, 0F, 0.1396F));
		PartDefinition p10 = p9.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 14).addBox(-2.6F, 0F, -5F, 5.25F, 1.25F, 5F), PartPose.offsetAndRotation(0F, 0.8F, -1F, 0.5934F, 0F, -0.1047F));
		PartDefinition p11 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(63, 0).addBox(-1.3F, -1F, -1.3F, 2.5F, 7F, 2.5F), PartPose.offsetAndRotation(-5.4F, 17.7246F, -3.6F, -1.3265F, 0F, 0.1745F));
		PartDefinition p12 = p11.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(83, 0).addBox(-1.15F, 0F, -1.15F, 2.25F, 6.5F, 2.25F), PartPose.offsetAndRotation(0F, 5.8F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p13 = p12.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(87, 14).addBox(-1.5F, 0F, -1F, 3F, 1.5F, 2F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.5934F, 0F, 0F));
		PartDefinition p14 = p13.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(8, 21).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.25F, 0.5F), PartPose.offsetAndRotation(-1.1F, 1.3F, -0.65F, -1.3963F, 0F, -0.1571F));
		PartDefinition p15 = p13.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(79, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.75F, 0.5F), PartPose.offsetAndRotation(-0.3667F, 1.3F, -0.65F, -1.2566F, 0F, -0.0524F));
		PartDefinition p16 = p13.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(81, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.75F, 0.5F), PartPose.offsetAndRotation(0.3667F, 1.3F, -0.65F, -1.3963F, 0F, 0.0524F));
		PartDefinition p17 = p13.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(10, 21).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.25F, 0.5F), PartPose.offsetAndRotation(1.1F, 1.3F, -0.65F, -1.2566F, 0F, 0.1571F));
		PartDefinition p18 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(73, 0).addBox(-1.3F, -1F, -1.3F, 2.5F, 7F, 2.5F), PartPose.offsetAndRotation(5.4F, 17.7246F, -3.6F, -1.3265F, 0F, -0.1745F));
		PartDefinition p19 = p18.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(92, 0).addBox(-1.15F, 0F, -1.15F, 2.25F, 6.5F, 2.25F), PartPose.offsetAndRotation(0F, 5.8F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p20 = p19.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(97, 14).addBox(-1.5F, 0F, -1F, 3F, 1.5F, 2F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.5934F, 0F, 0F));
		PartDefinition p21 = p20.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(12, 21).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.25F, 0.5F), PartPose.offsetAndRotation(-1.1F, 1.3F, -0.65F, -1.3963F, 0F, -0.1571F));
		PartDefinition p22 = p20.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(83, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.75F, 0.5F), PartPose.offsetAndRotation(-0.3667F, 1.3F, -0.65F, -1.2566F, 0F, -0.0524F));
		PartDefinition p23 = p20.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(85, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.75F, 0.5F), PartPose.offsetAndRotation(0.3667F, 1.3F, -0.65F, -1.3963F, 0F, 0.0524F));
		PartDefinition p24 = p20.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(14, 21).addBox(-0.275F, 0F, -0.275F, 0.5F, 3.25F, 0.5F), PartPose.offsetAndRotation(1.1F, 1.3F, -0.65F, -1.2566F, 0F, 0.1571F));
		return LayerDefinition.create(mesh, 128, 32);
	}

	public static LayerDefinition winged() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 13).addBox(-3.2F, 0F, -2F, 6.5F, 6.5F, 4F).texOffs(75, 13).addBox(-2.4F, 6.5F, -1.6F, 4.75F, 4F, 3.25F).texOffs(69, 30).addBox(-3F, 0.8F, -2.3F, 6F, 0.5F, 0.5F).texOffs(82, 30).addBox(-3F, 2.2F, -2.3F, 6F, 0.5F, 0.5F).texOffs(95, 30).addBox(-3F, 3.6F, -2.3F, 6F, 0.5F, 0.5F).texOffs(108, 30).addBox(-3F, 5F, -2.3F, 6F, 0.5F, 0.5F).texOffs(44, 30).addBox(-0.6F, 0.5F, 1.8F, 1.25F, 1F, 1F).texOffs(49, 30).addBox(-0.6F, 2.5F, 1.8F, 1.25F, 1F, 1F).texOffs(54, 30).addBox(-0.6F, 4.5F, 1.8F, 1.25F, 1F, 1F).texOffs(59, 30).addBox(-0.6F, 6.5F, 1.8F, 1.25F, 1F, 1F).texOffs(64, 30).addBox(-0.6F, 8.5F, 1.8F, 1.25F, 1F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p1 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.2F, -6.8F, -3.4F, 6.5F, 5.75F, 6.5F).texOffs(107, 13).addBox(-2.6F, -1.2F, -3.2F, 5.25F, 1.25F, 5F), PartPose.offset(0F, 0.2F, -0.8F));
		PartDefinition p2 = p1.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(8, 24).addBox(-2.4F, 0F, -2.8F, 4.75F, 1.25F, 3.25F), PartPose.offsetAndRotation(0F, -0.2F, -0.6F, 0.5236F, 0F, 0F));
		PartDefinition p3 = p1.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(44, 24).addBox(-0.5F, -3.5F, -0.5F, 1F, 3.5F, 1F), PartPose.offsetAndRotation(-1.8F, -6.4F, 0.5F, -0.6109F, 0F, -0.4363F));
		PartDefinition p4 = p1.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(48, 24).addBox(-0.5F, -3.5F, -0.5F, 1F, 3.5F, 1F), PartPose.offsetAndRotation(1.8F, -6.4F, 0.5F, -0.6109F, 0F, 0.4363F));
		PartDefinition p5 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(91, 13).addBox(-1F, -1.5F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(-4.2F, 1.2F, 0F, 0F, 0F, -0.0698F));
		PartDefinition p6 = p5.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(43, 13).addBox(-0.9F, 0F, -0.9F, 1.75F, 6.5F, 1.75F), PartPose.offsetAndRotation(0F, 4F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p7 = p6.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(110, 24).addBox(-1.1F, 0F, -0.7F, 2.25F, 1.5F, 1.5F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p8 = p7.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(52, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(-0.7F, 1.1F, -0.425F, 0.3142F, 0F, -0.1571F));
		PartDefinition p9 = p7.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(0, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(-0.2333F, 1.1F, -0.425F, 0.4538F, 0F, -0.0524F));
		PartDefinition p10 = p7.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(2, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(0.2333F, 1.1F, -0.425F, 0.3142F, 0F, 0.0524F));
		PartDefinition p11 = p7.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(54, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(0.7F, 1.1F, -0.425F, 0.4538F, 0F, 0.1571F));
		PartDefinition p12 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(25, 13).addBox(-1.1F, 0F, -1.1F, 2.25F, 6F, 2.25F), PartPose.offset(-1.5F, 10F, 0F));
		PartDefinition p13 = p12.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(50, 13).addBox(-0.9F, 0F, -0.9F, 1.75F, 6.5F, 1.75F).texOffs(24, 24).addBox(-0.9F, 5.5F, -2.3F, 1.75F, 1F, 3.25F), PartPose.offsetAndRotation(0F, 5.5F, 0F, 0.3491F, 0F, 0F));
		PartDefinition p14 = root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(60, 24).addBox(-11F, -0.6F, -0.6F, 11F, 1.25F, 1.25F).texOffs(70, 0).addBox(-11F, 0.6F, 0F, 11F, 11F, 0F), PartPose.offset(-1.6F, 1.6F, 2F));
		PartDefinition p15 = p14.addOrReplaceChild("right_wing_tip", CubeListBuilder.create().texOffs(0, 30).addBox(-10F, -0.5F, -0.5F, 10F, 1F, 1F).texOffs(26, 0).addBox(-10F, 0.5F, 0F, 10F, 13F, 0F), PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, 0.1745F));
		PartDefinition p16 = p15.addOrReplaceChild("right_wing_finger0", CubeListBuilder.create().texOffs(66, 0).addBox(-0.3F, 0F, -0.3F, 0.5F, 11F, 0.5F), PartPose.offsetAndRotation(-3F, 0.5F, 0F, 0F, 0F, -0.1396F));
		PartDefinition p17 = p15.addOrReplaceChild("right_wing_finger1", CubeListBuilder.create().texOffs(21, 13).addBox(-0.3F, 0F, -0.3F, 0.5F, 9.5F, 0.5F), PartPose.offsetAndRotation(-6.2F, 0.5F, 0F, 0F, 0F, -0.3142F));
		PartDefinition p18 = p15.addOrReplaceChild("right_wing_finger2", CubeListBuilder.create().texOffs(71, 13).addBox(-0.3F, 0F, -0.3F, 0.5F, 8F, 0.5F), PartPose.offsetAndRotation(-9.4F, 0.5F, 0F, 0F, 0F, -0.4887F));
		PartDefinition p19 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(99, 13).addBox(-1F, -1.5F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(4.2F, 1.2F, 0F, 0F, 0F, 0.0698F));
		PartDefinition p20 = p19.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(57, 13).addBox(-0.9F, 0F, -0.9F, 1.75F, 6.5F, 1.75F), PartPose.offsetAndRotation(0F, 4F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p21 = p20.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(118, 24).addBox(-1.1F, 0F, -0.7F, 2.25F, 1.5F, 1.5F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p22 = p21.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(56, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(-0.7F, 1.1F, -0.425F, 0.3142F, 0F, -0.1571F));
		PartDefinition p23 = p21.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(4, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(-0.2333F, 1.1F, -0.425F, 0.4538F, 0F, -0.0524F));
		PartDefinition p24 = p21.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(6, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 5F, 0.5F), PartPose.offsetAndRotation(0.2333F, 1.1F, -0.425F, 0.3142F, 0F, 0.0524F));
		PartDefinition p25 = p21.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(58, 24).addBox(-0.225F, 0F, -0.225F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(0.7F, 1.1F, -0.425F, 0.4538F, 0F, 0.1571F));
		PartDefinition p26 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(34, 13).addBox(-1.1F, 0F, -1.1F, 2.25F, 6F, 2.25F), PartPose.offset(1.5F, 10F, 0F));
		PartDefinition p27 = p26.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(64, 13).addBox(-0.9F, 0F, -0.9F, 1.75F, 6.5F, 1.75F).texOffs(34, 24).addBox(-0.9F, 5.5F, -2.3F, 1.75F, 1F, 3.25F), PartPose.offsetAndRotation(0F, 5.5F, 0F, 0.3491F, 0F, 0F));
		PartDefinition p28 = root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(85, 24).addBox(0F, -0.6F, -0.6F, 11F, 1.25F, 1.25F).texOffs(92, 0).addBox(0F, 0.6F, 0F, 11F, 11F, 0F), PartPose.offset(1.6F, 1.6F, 2F));
		PartDefinition p29 = p28.addOrReplaceChild("left_wing_tip", CubeListBuilder.create().texOffs(22, 30).addBox(0F, -0.5F, -0.5F, 10F, 1F, 1F).texOffs(46, 0).addBox(0F, 0.5F, 0F, 10F, 13F, 0F), PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, -0.1745F));
		PartDefinition p30 = p29.addOrReplaceChild("left_wing_finger0", CubeListBuilder.create().texOffs(68, 0).addBox(-0.3F, 0F, -0.3F, 0.5F, 11F, 0.5F), PartPose.offsetAndRotation(3F, 0.5F, 0F, 0F, 0F, 0.1396F));
		PartDefinition p31 = p29.addOrReplaceChild("left_wing_finger1", CubeListBuilder.create().texOffs(23, 13).addBox(-0.3F, 0F, -0.3F, 0.5F, 9.5F, 0.5F), PartPose.offsetAndRotation(6.2F, 0.5F, 0F, 0F, 0F, 0.3142F));
		PartDefinition p32 = p29.addOrReplaceChild("left_wing_finger2", CubeListBuilder.create().texOffs(73, 13).addBox(-0.3F, 0F, -0.3F, 0.5F, 8F, 0.5F), PartPose.offsetAndRotation(9.4F, 0.5F, 0F, 0F, 0F, 0.4887F));
		return LayerDefinition.create(mesh, 128, 32);
	}

	public static LayerDefinition spitter() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 11).addBox(-3F, -5F, -1.8F, 6F, 5F, 3.5F).texOffs(0, 0).addBox(-4F, -11F, -2.2F, 8F, 6F, 4.5F).texOffs(103, 20).addBox(-0.6F, -11F, 2F, 1.25F, 1F, 0.75F).texOffs(107, 20).addBox(-0.6F, -9F, 2F, 1.25F, 1F, 0.75F).texOffs(111, 20).addBox(-0.6F, -7F, 2F, 1.25F, 1F, 0.75F).texOffs(115, 20).addBox(-0.6F, -5F, 2F, 1.25F, 1F, 0.75F).texOffs(119, 20).addBox(-0.6F, -3F, 2F, 1.25F, 1F, 0.75F), PartPose.offsetAndRotation(0F, 10.7294F, 1F, 0.4887F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(69, 11).addBox(-1.4F, -3.5F, -1.4F, 2.75F, 3.75F, 2.75F), PartPose.offsetAndRotation(0F, -11F, -0.5F, 0.2094F, 0F, 0F));
		PartDefinition p2 = p1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(80, 11).addBox(-1.2F, -3.5F, -1.2F, 2.5F, 3.75F, 2.5F), PartPose.offsetAndRotation(0F, -3.3F, 0F, 0.2793F, 0F, 0.1047F));
		PartDefinition p3 = p2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(0, 20).addBox(-1.1F, -3F, -1.1F, 2.25F, 3.25F, 2.25F), PartPose.offsetAndRotation(0F, -3.3F, 0F, 0.1745F, 0F, -0.1396F));
		PartDefinition p4 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(25, 0).addBox(-3F, -6F, -3.2F, 6F, 5F, 6F).texOffs(48, 11).addBox(-2.6F, -1F, -3F, 5.25F, 1F, 5.25F), PartPose.offsetAndRotation(0.2016F, -3.1341F, -11.5865F, -0.2443F, 0F, -0.1745F));
		PartDefinition p5 = p4.addOrReplaceChild("sac", CubeListBuilder.create().texOffs(93, 0).addBox(-2.8F, 0F, -2F, 5.5F, 4.25F, 4.75F).texOffs(34, 20).addBox(-2F, 3.8F, -1.4F, 4F, 1.5F, 3.5F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p6 = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
		PartDefinition p7 = p4.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(18, 20).addBox(-2.4F, 0F, -3F, 4.75F, 1F, 3.25F), PartPose.offsetAndRotation(0F, -0.2F, -0.8F, 0.733F, 0F, 0F));
		PartDefinition p8 = p7.addOrReplaceChild("drool0", CubeListBuilder.create().texOffs(83, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 3F, 0.5F), PartPose.offsetAndRotation(-1F, 0.8F, -2.6F, -0.733F, 0F, 0F));
		PartDefinition p9 = p7.addOrReplaceChild("drool1", CubeListBuilder.create().texOffs(55, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.5F, 0.5F), PartPose.offsetAndRotation(0.6F, 0.8F, -2.6F, -0.733F, 0F, 0F));
		PartDefinition p10 = p7.addOrReplaceChild("drool2", CubeListBuilder.create().texOffs(101, 20).addBox(-0.25F, 0F, -0.25F, 0.5F, 2.25F, 0.5F), PartPose.offsetAndRotation(1.4F, 0.8F, -2.6F, -0.733F, 0F, 0F));
		PartDefinition p11 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(19, 11).addBox(-1.3F, -1.5F, -1.3F, 2.5F, 6.5F, 2.5F), PartPose.offsetAndRotation(-5.2F, 1.4585F, -3.9295F, 0F, 0F, 0.1047F));
		PartDefinition p12 = p11.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(39, 11).addBox(-1.15F, 0F, -1.15F, 2.25F, 6.5F, 2.25F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0.3491F, 0F, 0F));
		PartDefinition p13 = p12.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(65, 20).addBox(-1.3F, 0F, -0.9F, 2.5F, 1.75F, 1.75F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p14 = p13.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(85, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.5F, 0.5F), PartPose.offsetAndRotation(-0.9F, 1.5F, -0.55F, 0.3142F, 0F, -0.1571F));
		PartDefinition p15 = p13.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(57, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 4F, 0.5F), PartPose.offsetAndRotation(-0.3F, 1.5F, -0.55F, 0.4538F, 0F, -0.0524F));
		PartDefinition p16 = p13.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(59, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 4F, 0.5F), PartPose.offsetAndRotation(0.3F, 1.5F, -0.55F, 0.3142F, 0F, 0.0524F));
		PartDefinition p17 = p13.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(87, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.5F, 0.5F), PartPose.offsetAndRotation(0.9F, 1.5F, -0.55F, 0.4538F, 0F, 0.1571F));
		PartDefinition p18 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(29, 11).addBox(-1.3F, -1.5F, -1.3F, 2.5F, 6.5F, 2.5F), PartPose.offsetAndRotation(5.2F, 1.4585F, -3.9295F, 0.1396F, 0F, -0.1047F));
		PartDefinition p19 = p18.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(9, 20).addBox(-1.15F, 0F, -1.15F, 2.25F, 3F, 2.25F).texOffs(49, 20).addBox(-0.95F, 2.925F, -0.4F, 0.75F, 4F, 0.75F).texOffs(52, 20).addBox(0.2F, 2.925F, -0.2F, 0.75F, 4F, 0.75F).texOffs(93, 20).addBox(-0.95F, 2.925F, -0.95F, 2F, 1F, 2F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0.4538F, 0F, 0F));
		PartDefinition p20 = p19.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(74, 20).addBox(-1.3F, 0F, -0.9F, 2.5F, 1.75F, 1.75F), PartPose.offsetAndRotation(0F, 6.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p21 = p20.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(89, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.5F, 0.5F), PartPose.offsetAndRotation(-0.9F, 1.5F, -0.55F, 0.3142F, 0F, -0.1571F));
		PartDefinition p22 = p20.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(61, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 4F, 0.5F), PartPose.offsetAndRotation(-0.3F, 1.5F, -0.55F, 0.4538F, 0F, -0.0524F));
		PartDefinition p23 = p20.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(63, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 4F, 0.5F), PartPose.offsetAndRotation(0.3F, 1.5F, -0.55F, 0.3142F, 0F, 0.0524F));
		PartDefinition p24 = p20.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(91, 20).addBox(-0.3F, 0F, -0.3F, 0.5F, 3.5F, 0.5F), PartPose.offsetAndRotation(0.9F, 1.5F, -0.55F, 0.4538F, 0F, 0.1571F));
		PartDefinition p25 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(49, 0).addBox(-1.5F, 0F, -1.5F, 3F, 6.5F, 3F), PartPose.offsetAndRotation(-1.8F, 10.2294F, 0.8F, -0.1396F, 0F, 0.0524F));
		PartDefinition p26 = p25.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(73, 0).addBox(-1.3F, 0F, -1.3F, 2.5F, 7.25F, 2.5F).texOffs(90, 11).addBox(-1.4F, 6.1F, -3.1F, 2.75F, 1.25F, 4.5F), PartPose.offsetAndRotation(0F, 6.1F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p27 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(61, 0).addBox(-1.5F, 0F, -1.5F, 3F, 6.5F, 3F), PartPose.offsetAndRotation(1.8F, 10.2294F, 0.8F, -0.0349F, 0F, -0.0349F));
		PartDefinition p28 = p27.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(83, 0).addBox(-1.3F, 0F, -1.3F, 2.5F, 7.25F, 2.5F).texOffs(105, 11).addBox(-1.4F, 6.1F, -3.1F, 2.75F, 1.25F, 4.5F), PartPose.offsetAndRotation(0F, 6.1F, 0F, 0.1396F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 32);
	}

	public static LayerDefinition screamer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(52, 15).addBox(-3F, -5.5F, -1.7F, 6F, 5.5F, 3.5F).texOffs(60, 0).addBox(-3.6F, -12F, -2F, 7.25F, 6.5F, 4F).texOffs(46, 25).addBox(-1F, -15F, -1F, 2F, 3.5F, 2F), PartPose.offsetAndRotation(0F, 10.1237F, 1F, 0.3142F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("open_rib00", CubeListBuilder.create().texOffs(98, 25).addBox(-3.2F, 0F, -0.35F, 3.25F, 0.5F, 0.75F), PartPose.offsetAndRotation(-0.8F, -11F, -2F, 0F, -0.6632F, 0F));
		PartDefinition p2 = p0.addOrReplaceChild("open_rib01", CubeListBuilder.create().texOffs(106, 25).addBox(-3.2F, 0F, -0.35F, 3.25F, 0.5F, 0.75F), PartPose.offsetAndRotation(-0.8F, -9.4F, -2F, 0F, -0.6632F, 0F));
		PartDefinition p3 = p0.addOrReplaceChild("open_rib02", CubeListBuilder.create().texOffs(114, 25).addBox(-3.2F, 0F, -0.35F, 3.25F, 0.5F, 0.75F), PartPose.offsetAndRotation(-0.8F, -7.8F, -2F, 0F, -0.6632F, 0F));
		PartDefinition p4 = p0.addOrReplaceChild("open_rib20", CubeListBuilder.create().texOffs(0, 31).addBox(0F, 0F, -0.35F, 3.25F, 0.5F, 0.75F), PartPose.offsetAndRotation(0.8F, -11F, -2F, 0F, 0.6632F, 0F));
		PartDefinition p5 = p0.addOrReplaceChild("open_rib21", CubeListBuilder.create().texOffs(8, 31).addBox(0F, 0F, -0.35F, 3.25F, 0.5F, 0.75F), PartPose.offsetAndRotation(0.8F, -9.4F, -2F, 0F, 0.6632F, 0F));
		PartDefinition p6 = p0.addOrReplaceChild("open_rib22", CubeListBuilder.create().texOffs(16, 31).addBox(0F, 0F, -0.35F, 3.25F, 0.5F, 0.75F), PartPose.offsetAndRotation(0.8F, -7.8F, -2F, 0F, 0.6632F, 0F));
		PartDefinition p7 = p0.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(83, 0).addBox(-3.4F, 0F, -2F, 6.75F, 5.5F, 4F), PartPose.offsetAndRotation(0F, -0.5F, 0F, -0.1745F, 0F, 0F));
		PartDefinition p8 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-3F, -7F, -3F, 6F, 5F, 6F).texOffs(71, 15).addBox(-3F, -2F, -2.2F, 6F, 2F, 5.25F).texOffs(94, 15).addBox(-3.2F, -7.3F, -3F, 6.5F, 0.5F, 6.5F), PartPose.offsetAndRotation(0F, -3.5519F, -3.8735F, -0.1396F, 0F, 0F));
		PartDefinition p9 = p8.addOrReplaceChild("hair0", CubeListBuilder.create().texOffs(30, 0).addBox(0F, 0F, -1.2F, 0.25F, 9F, 2.5F), PartPose.offsetAndRotation(-3.2F, -6.8F, -1F, 0.0698F, 0F, -0.1396F));
		PartDefinition p10 = p8.addOrReplaceChild("hair1", CubeListBuilder.create().texOffs(12, 0).addBox(0F, 0F, -1.2F, 0.25F, 11F, 2.5F), PartPose.offsetAndRotation(-3.2F, -6.8F, 1.5F, 0.0698F, 0F, -0.1396F));
		PartDefinition p11 = p8.addOrReplaceChild("hair2", CubeListBuilder.create().texOffs(24, 0).addBox(0F, 0F, -1.2F, 0.25F, 10F, 2.5F), PartPose.offsetAndRotation(3F, -6.8F, -0.8F, 0.0698F, 0F, 0.1396F));
		PartDefinition p12 = p8.addOrReplaceChild("hair3", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, -1.2F, 0.25F, 12F, 2.5F), PartPose.offsetAndRotation(3F, -6.8F, 1.6F, 0.0698F, 0F, 0.1396F));
		PartDefinition p13 = p8.addOrReplaceChild("hair4", CubeListBuilder.create().texOffs(18, 0).addBox(-1.4F, 0F, 0F, 2.75F, 12F, 0.25F), PartPose.offsetAndRotation(-1.5F, -6.8F, 3.1F, 0.1396F, 0F, 0F));
		PartDefinition p14 = p8.addOrReplaceChild("hair5", CubeListBuilder.create().texOffs(6, 0).addBox(-1.4F, 0F, 0F, 2.75F, 13F, 0.25F), PartPose.offsetAndRotation(1F, -6.8F, 3.1F, 0.1396F, 0F, 0F));
		PartDefinition p15 = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
		PartDefinition p16 = p8.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 25).addBox(-2.8F, 0F, -3.6F, 5.5F, 1.5F, 4.25F).texOffs(70, 25).addBox(-2.5F, 1.6F, -3.3F, 5F, 3F, 1F), PartPose.offsetAndRotation(0F, -1F, 0.4F, 0.5236F, 0F, 0F));
		PartDefinition p17 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 15).addBox(-1.1F, -1.5F, -1.1F, 2.25F, 7.25F, 2.25F), PartPose.offsetAndRotation(-4.6F, -0.8134F, -2.5537F, 0F, 0F, 0.0873F));
		PartDefinition p18 = p17.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(36, 15).addBox(-1F, 0F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p19 = p18.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(82, 25).addBox(-1.2F, 0F, -0.8F, 2.5F, 1.5F, 1.5F), PartPose.offsetAndRotation(0F, 7.7F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p20 = p19.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(54, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(-0.8F, 1.3F, -0.5F, 0.3142F, 0F, -0.1571F));
		PartDefinition p21 = p19.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(56, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 5.25F, 0.5F), PartPose.offsetAndRotation(-0.2667F, 1.3F, -0.5F, 0.4538F, 0F, -0.0524F));
		PartDefinition p22 = p19.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(58, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 5.25F, 0.5F), PartPose.offsetAndRotation(0.2667F, 1.3F, -0.5F, 0.3142F, 0F, 0.0524F));
		PartDefinition p23 = p19.addOrReplaceChild("right_hand_f3", CubeListBuilder.create().texOffs(60, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(0.8F, 1.3F, -0.5F, 0.4538F, 0F, 0.1571F));
		PartDefinition p24 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(9, 15).addBox(-1.1F, -1.5F, -1.1F, 2.25F, 7.25F, 2.25F), PartPose.offsetAndRotation(4.6F, -0.8134F, -2.5537F, 0F, 0F, -0.0873F));
		PartDefinition p25 = p24.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(44, 15).addBox(-1F, 0F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p26 = p25.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(90, 25).addBox(-1.2F, 0F, -0.8F, 2.5F, 1.5F, 1.5F), PartPose.offsetAndRotation(0F, 7.7F, 0F, 0.1745F, 0F, 0F));
		PartDefinition p27 = p26.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(62, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(-0.8F, 1.3F, -0.5F, 0.3142F, 0F, -0.1571F));
		PartDefinition p28 = p26.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(64, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 5.25F, 0.5F), PartPose.offsetAndRotation(-0.2667F, 1.3F, -0.5F, 0.4538F, 0F, -0.0524F));
		PartDefinition p29 = p26.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(66, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 5.25F, 0.5F), PartPose.offsetAndRotation(0.2667F, 1.3F, -0.5F, 0.3142F, 0F, 0.0524F));
		PartDefinition p30 = p26.addOrReplaceChild("left_hand_f3", CubeListBuilder.create().texOffs(68, 25).addBox(-0.25F, 0F, -0.25F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(0.8F, 1.3F, -0.5F, 0.4538F, 0F, 0.1571F));
		PartDefinition p31 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(105, 0).addBox(-1.3F, 0F, -1.3F, 2.5F, 6.75F, 2.5F), PartPose.offsetAndRotation(-1.6F, 10.1237F, 0.8F, -0.0698F, 0F, 0.0349F));
		PartDefinition p32 = p31.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(18, 15).addBox(-1.1F, 0F, -1.1F, 2.25F, 7.5F, 2.25F).texOffs(20, 25).addBox(-1.2F, 6.2F, -2.9F, 2.5F, 1.25F, 4F), PartPose.offsetAndRotation(0F, 6.3F, 0F, 0.1047F, 0F, 0F));
		PartDefinition p33 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(115, 0).addBox(-1.3F, 0F, -1.3F, 2.5F, 6.75F, 2.5F), PartPose.offsetAndRotation(1.6F, 10.1237F, 0.8F, -0.0349F, 0F, -0.0349F));
		PartDefinition p34 = p33.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(27, 15).addBox(-1.1F, 0F, -1.1F, 2.25F, 7.5F, 2.25F).texOffs(33, 25).addBox(-1.2F, 6.2F, -2.9F, 2.5F, 1.25F, 4F), PartPose.offsetAndRotation(0F, 6.3F, 0F, 0.0698F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition stalker() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.2F, -2.6F, -6F, 6.5F, 5F, 9F).texOffs(57, 0).addBox(-4F, -3.2F, -11F, 8F, 6F, 5.25F).texOffs(22, 24).addBox(-3.8F, -2F, -5.5F, 0.5F, 0.5F, 3.5F).texOffs(30, 24).addBox(-3.8F, -0.7F, -5.1F, 0.5F, 0.5F, 3.5F).texOffs(38, 24).addBox(-3.8F, 0.6F, -4.7F, 0.5F, 0.5F, 3.5F).texOffs(46, 24).addBox(-3.8F, 1.9F, -4.3F, 0.5F, 0.5F, 3.5F).texOffs(54, 24).addBox(3.3F, -2F, -5.5F, 0.5F, 0.5F, 3.5F).texOffs(62, 24).addBox(3.3F, -0.7F, -5.1F, 0.5F, 0.5F, 3.5F).texOffs(70, 24).addBox(3.3F, 0.6F, -4.7F, 0.5F, 0.5F, 3.5F).texOffs(78, 24).addBox(3.3F, 1.9F, -4.3F, 0.5F, 0.5F, 3.5F), PartPose.offsetAndRotation(0F, 11.4105F, 3F, 0.1745F, 0F, 0F));
		PartDefinition p1 = p0.addOrReplaceChild("spike0", CubeListBuilder.create().texOffs(86, 24).addBox(-0.6F, -2.6F, -0.6F, 1.25F, 2.5F, 1.25F), PartPose.offsetAndRotation(0F, -3.2F, -9.5F, -0.6109F, 0F, 0F));
		PartDefinition p2 = p0.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(108, 14).addBox(-0.6F, -3.4F, -0.6F, 1.25F, 3.5F, 1.25F), PartPose.offsetAndRotation(0F, -3.2F, -7.5F, -0.6109F, 0F, 0F));
		PartDefinition p3 = p0.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(91, 24).addBox(-0.6F, -2.6F, -0.6F, 1.25F, 2.5F, 1.25F), PartPose.offsetAndRotation(0F, -3.2F, -5.5F, -0.6109F, 0F, 0F));
		PartDefinition p4 = p0.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(113, 14).addBox(-0.6F, -3.4F, -0.6F, 1.25F, 3.5F, 1.25F), PartPose.offsetAndRotation(0F, -2.8F, -3.5F, -0.6109F, 0F, 0F));
		PartDefinition p5 = p0.addOrReplaceChild("spike4", CubeListBuilder.create().texOffs(96, 24).addBox(-0.6F, -2.6F, -0.6F, 1.25F, 2.5F, 1.25F), PartPose.offsetAndRotation(0F, -2.8F, -1.5F, -0.6109F, 0F, 0F));
		PartDefinition p6 = p0.addOrReplaceChild("spike5", CubeListBuilder.create().texOffs(118, 14).addBox(-0.6F, -3.4F, -0.6F, 1.25F, 3.5F, 1.25F), PartPose.offsetAndRotation(0F, -2.8F, 0.5F, -0.6109F, 0F, 0F));
		PartDefinition p7 = p0.addOrReplaceChild("spike6", CubeListBuilder.create().texOffs(101, 24).addBox(-0.6F, -2.6F, -0.6F, 1.25F, 2.5F, 1.25F), PartPose.offsetAndRotation(0F, -2.8F, 2.5F, -0.6109F, 0F, 0F));
		PartDefinition p8 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(31, 0).addBox(-3.2F, -6.4F, -3.2F, 6.5F, 5.75F, 6.5F).texOffs(46, 14).addBox(-2.8F, -0.8F, -3F, 5.5F, 1.25F, 5.25F), PartPose.offsetAndRotation(0F, 13.4105F, -9.2F, 0.3491F, 0F, 3.1416F));
		PartDefinition p9 = p8.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(92, 14).addBox(-2.4F, 0F, -2.8F, 4.75F, 1F, 3.25F), PartPose.offsetAndRotation(0F, 0.2F, -0.6F, 0.6981F, 0F, 0F));
		PartDefinition p10 = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(110, 0).addBox(-1.2F, -1F, -1.2F, 2.5F, 7F, 2.5F), PartPose.offsetAndRotation(-4.4F, 10.4105F, -7.5F, -0.384F, 0F, 0.1047F));
		PartDefinition p11 = p10.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(30, 14).addBox(-1.05F, 0F, -1.05F, 2F, 6.5F, 2F), PartPose.offsetAndRotation(0F, 5.8F, 0F, 0.1396F, 0F, 0F));
		PartDefinition p12 = p11.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, 0F, -1.4F, 3F, 1.25F, 2.25F), PartPose.offsetAndRotation(0F, 6F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p13 = p12.addOrReplaceChild("right_hand_f0", CubeListBuilder.create().texOffs(123, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 4.25F, 0.5F), PartPose.offsetAndRotation(-1F, 0.6F, -1.1F, -1.3614F, 0F, -0.1745F));
		PartDefinition p14 = p12.addOrReplaceChild("right_hand_f1", CubeListBuilder.create().texOffs(84, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(0F, 0.6F, -1.1F, -1.2217F, 0F, 0F));
		PartDefinition p15 = p12.addOrReplaceChild("right_hand_f2", CubeListBuilder.create().texOffs(86, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(1F, 0.6F, -1.1F, -1.3614F, 0F, 0.1745F));
		PartDefinition p16 = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(84, 0).addBox(-1.6F, -1F, -1.6F, 3.25F, 6.5F, 3.25F), PartPose.offsetAndRotation(-3.2F, 10.8105F, 4.6F, -0.6981F, 0F, 0.0698F));
		PartDefinition p17 = p16.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(10, 14).addBox(-1.2F, 0F, -1.2F, 2.5F, 6F, 2.5F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 1.5359F, 0F, 0F));
		PartDefinition p18 = p17.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(68, 14).addBox(-1.3F, 0F, -1F, 2.5F, 4.5F, 1.5F), PartPose.offsetAndRotation(0F, 5.6F, 0F, -0.8029F, 0F, 0F));
		PartDefinition p19 = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 14).addBox(-1.2F, -1F, -1.2F, 2.5F, 7F, 2.5F), PartPose.offsetAndRotation(4.4F, 10.4105F, -7.5F, -0.384F, 0F, -0.1047F));
		PartDefinition p20 = p19.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(38, 14).addBox(-1.05F, 0F, -1.05F, 2F, 6.5F, 2F), PartPose.offsetAndRotation(0F, 5.8F, 0F, 0.1396F, 0F, 0F));
		PartDefinition p21 = p20.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(11, 24).addBox(-1.5F, 0F, -1.4F, 3F, 1.25F, 2.25F), PartPose.offsetAndRotation(0F, 6F, 0F, 0.2443F, 0F, 0F));
		PartDefinition p22 = p21.addOrReplaceChild("left_hand_f0", CubeListBuilder.create().texOffs(125, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 4.25F, 0.5F), PartPose.offsetAndRotation(-1F, 0.6F, -1.1F, -1.3614F, 0F, -0.1745F));
		PartDefinition p23 = p21.addOrReplaceChild("left_hand_f1", CubeListBuilder.create().texOffs(88, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(0F, 0.6F, -1.1F, -1.2217F, 0F, 0F));
		PartDefinition p24 = p21.addOrReplaceChild("left_hand_f2", CubeListBuilder.create().texOffs(90, 14).addBox(-0.275F, 0F, -0.275F, 0.5F, 4.75F, 0.5F), PartPose.offsetAndRotation(1F, 0.6F, -1.1F, -1.3614F, 0F, 0.1745F));
		PartDefinition p25 = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(97, 0).addBox(-1.6F, -1F, -1.6F, 3.25F, 6.5F, 3.25F), PartPose.offsetAndRotation(3.2F, 10.8105F, 4.6F, -0.6981F, 0F, -0.0698F));
		PartDefinition p26 = p25.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(20, 14).addBox(-1.2F, 0F, -1.2F, 2.5F, 6F, 2.5F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 1.5359F, 0F, 0F));
		PartDefinition p27 = p26.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(76, 14).addBox(-1.3F, 0F, -1F, 2.5F, 4.5F, 1.5F), PartPose.offsetAndRotation(0F, 5.6F, 0F, -0.8029F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 32);
	}
}
