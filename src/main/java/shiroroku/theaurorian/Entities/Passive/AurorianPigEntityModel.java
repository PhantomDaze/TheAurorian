package shiroroku.theaurorian.Entities.Passive;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.PigModel;
//?}
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
//? if 1.20.1 {
import net.minecraft.client.model.geom.PartPose;
//?} else {
//?}
import net.minecraft.client.model.geom.builders.CubeDeformation;
//? if 1.20.1 {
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
public class AurorianPigEntityModel extends AurorianQuadrupedModel<AurorianPigEntity> {
//?} else {
public class AurorianPigEntityModel extends PigModel<AurorianPigEntity> {
//?}

//? if 1.19.2 {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(ResourceUtil.id(TheAurorian.MODID, "aurorian_pig"), "main");
//?} else if 1.20.1 {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(
            ResourceUtil.id(TheAurorian.MODID, "aurorian_pig"), "main");
//?} else {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(ResourceUtil.id(TheAurorian.MODID, "aurorian_pig"), "main");
//?}

    public AurorianPigEntityModel(ModelPart root) {
//? if 1.20.1 {
        super(root, false, 4.0F, 4.0F, 2.0F, 2.0F, 24);
//?} else {
        super(root);
//?}
    }

    public static LayerDefinition createBodyLayer() {
//? if 1.20.1 {
        MeshDefinition mesh = createBodyMesh(6, CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(16, 16).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 12.0F, -6.0F));
        return LayerDefinition.create(mesh, 64, 32);
//?} else {
        return PigModel.createBodyLayer(CubeDeformation.NONE);
//?}
    }
}
