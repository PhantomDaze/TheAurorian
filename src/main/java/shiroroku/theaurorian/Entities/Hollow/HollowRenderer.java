package shiroroku.theaurorian.Entities.Hollow;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
//? if 1.20.1 {
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
//?} else {
import net.minecraft.client.renderer.entity.ZombieRenderer;
//?}
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
//?} else {
import net.minecraft.world.entity.monster.Zombie;
//?}
import shiroroku.theaurorian.TheAurorian;
//? if 1.20.1 {
import shiroroku.theaurorian.Entities.AurorianHumanoidModel;
//?} else {
//?}

//? if 1.20.1 {
public class HollowRenderer extends HumanoidMobRenderer<HollowEntity, HollowModel> {
//?} else {
public class HollowRenderer extends ZombieRenderer {
//?}

    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/hollow.png");

    public HollowRenderer(EntityRendererProvider.Context context) {
//? if 1.20.1 {
        super(context, new HollowModel(context.bakeLayer(HollowModel.MODEL_LAYER_LOCATION)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new AurorianHumanoidModel<>(context.bakeLayer(HollowModel.INNER_ARMOR_LAYER)),
                new AurorianHumanoidModel<>(context.bakeLayer(HollowModel.OUTER_ARMOR_LAYER)),
                context.getModelManager()));
//?} else {
        super(context);
//?}
    }

    @Override
//? if 1.20.1 {
    protected void scale(HollowEntity entity, PoseStack poseStack, float partialTick) {
//?} else {
    protected void scale(Zombie zombie, PoseStack poseStack, float pTick) {
//?}
        poseStack.scale(1.0625F, 1.0625F, 1.0625F);
//? if 1.20.1 {
        super.scale(entity, poseStack, partialTick);
//?} else {
        super.scale(zombie, poseStack, pTick);
//?}
    }

    @Override
//? if 1.20.1 {
    protected boolean isShaking(HollowEntity entity) {
        return super.isShaking(entity) || entity.isUnderWaterConverting();
    }

    @Override
    public ResourceLocation getTextureLocation(HollowEntity entity) {
//?} else {
    public ResourceLocation getTextureLocation(Zombie pEntity) {
//?}
        return TEXTURE;
    }
}
