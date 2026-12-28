package shiroroku.theaurorian.Entities.DisturbedHollow;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class DisturbedHollowEntityRender extends MobRenderer<DisturbedHollowEntity, DisturbedHollowModel> {
//?} else {
public class DisturbedHollowEntityRender extends MobRenderer<DisturbedHollowEntity, DisturbedHollowEntityRender.DisturbedHollowModel> {
//?}

    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/disturbed_hollow.png");

    public DisturbedHollowEntityRender(EntityRendererProvider.Context context) {
//? if 1.20.1 {
        super(context, new DisturbedHollowModel(context.bakeLayer(DisturbedHollowModel.MODEL_LAYER_LOCATION)), 0.5F);
//?} else {
        super(context, new DisturbedHollowModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
//?}
    }

    @Override
//? if 1.20.1 {
    public ResourceLocation getTextureLocation(DisturbedHollowEntity entity) {
//?} else {
    public ResourceLocation getTextureLocation(DisturbedHollowEntity pEntity) {
//?}
        return TEXTURE;
    }
//? if 1.20.1 {
//?} else {

    static class DisturbedHollowModel extends HumanoidModel<DisturbedHollowEntity> {
        public DisturbedHollowModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(DisturbedHollowEntity pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
            super.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
            if (pEntity.isArmsRaised()) {
                this.rightArm.xRot = -1.4F;
                this.leftArm.xRot = -1.4F;
                this.rightArm.zRot = 0.0F;
                this.leftArm.zRot = 0.0F;
            }
        }
    }
//?}
}
