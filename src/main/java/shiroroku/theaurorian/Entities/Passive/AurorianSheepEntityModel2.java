package shiroroku.theaurorian.Entities.Passive;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.SheepModel;
//?}
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
//? if 1.20.1 {
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
//?} else {
//?}
import net.minecraft.client.model.geom.builders.LayerDefinition;
//? if 1.20.1 {
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
//?} else {
//?}
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
import shiroroku.theaurorian.Entities.AurorianQuadrupedModel;
//?} else {
//?}
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class AurorianSheepEntityModel2 extends AurorianQuadrupedModel<AurorianSheepEntity> {
//?} else {
public class AurorianSheepEntityModel2 extends SheepModel<AurorianSheepEntity> {
//?}

//? if 1.20.1 {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(
            ResourceUtil.id(TheAurorian.MODID, "aurorian_sheep"), "main");
    private float headXRot;
//?} else {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(ResourceUtil.id(TheAurorian.MODID, "aurorian_sheep"), "main");
//?}

    public AurorianSheepEntityModel2(ModelPart root) {
//? if 1.20.1 {
        super(root, false, 8.0F, 4.0F, 2.0F, 2.0F, 24);
//?} else {
        super(root);
//?}
    }

    public static LayerDefinition createBodyLayer() {
//? if 1.20.1 {
        MeshDefinition mesh = createBodyMesh(12, CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -4.0F, -6.0F, 6.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 6.0F, -8.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 8)
                .addBox(-4.0F, -10.0F, -7.0F, 8.0F, 16.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, (float) Math.PI / 2.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void prepareMobModel(AurorianSheepEntity entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.head.y = 6.0F + entity.getHeadEatPositionScale(partialTick) * 9.0F;
        this.headXRot = entity.getHeadEatAngleScale(partialTick);
    }

    @Override
    public void setupAnim(AurorianSheepEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.head.xRot = this.headXRot;
//?} else {
        return SheepModel.createBodyLayer();
//?}
    }
}
