package shiroroku.theaurorian.Entities.Spirit;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
//?}
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class SpiritEntityRender extends MobRenderer<SpiritEntity, SpiritModel> {
//?} else {
public class SpiritEntityRender extends MobRenderer<SpiritEntity, SpiritEntityRender.SpiritModel> {
//?}

    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/spirit.png");

    public SpiritEntityRender(EntityRendererProvider.Context context) {
//? if 1.20.1 {
        super(context, new SpiritModel(context.bakeLayer(SpiritModel.MODEL_LAYER_LOCATION)), 0.5F);
//?} else {
        super(context, new SpiritModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
//?}
    }

    @Override
//? if 1.20.1 {
    protected RenderType getRenderType(SpiritEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(this.getTextureLocation(entity));
//?} else {
    protected RenderType getRenderType(SpiritEntity pLivingEntity, boolean pBodyVisible, boolean pTranslucent, boolean pGlowing) {
        return RenderType.entityTranslucent(this.getTextureLocation(pLivingEntity));
//?}
    }

    @Override
//? if 1.20.1 {
    public ResourceLocation getTextureLocation(SpiritEntity entity) {
//?} else {
    public ResourceLocation getTextureLocation(SpiritEntity pEntity) {
//?}
        return TEXTURE;
    }
//? if 1.20.1 {
//?} else {

    static class SpiritModel extends HumanoidModel<SpiritEntity> {
        public SpiritModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(SpiritEntity pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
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
