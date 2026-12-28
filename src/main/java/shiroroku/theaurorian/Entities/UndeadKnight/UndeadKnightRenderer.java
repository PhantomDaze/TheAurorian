package shiroroku.theaurorian.Entities.UndeadKnight;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.vertex.PoseStack;
//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
import shiroroku.theaurorian.Entities.AurorianHumanoidModel;
//?} else {
//?}
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class UndeadKnightRenderer extends HumanoidMobRenderer<UndeadKnightEntity, UndeadKnightModel> {
//?} else {
public class UndeadKnightRenderer extends HumanoidMobRenderer<UndeadKnightEntity, HumanoidModel<UndeadKnightEntity>> {
//?}

    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/undead_knight.png");

    public UndeadKnightRenderer(EntityRendererProvider.Context context) {
//? if 1.19.2 {
        this(context, ModelLayers.ZOMBIE, ModelLayers.ZOMBIE_INNER_ARMOR, ModelLayers.ZOMBIE_OUTER_ARMOR);
    }

    public UndeadKnightRenderer(EntityRendererProvider.Context context, ModelLayerLocation model, ModelLayerLocation innerArmor, ModelLayerLocation outerArmor) {
        super(context, new HumanoidModel<>(context.bakeLayer(model)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(innerArmor)), new HumanoidModel<>(context.bakeLayer(outerArmor))));
//?} else if 1.20.1 {
        super(context, new UndeadKnightModel(context.bakeLayer(UndeadKnightModel.MODEL_LAYER_LOCATION)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new AurorianHumanoidModel<>(context.bakeLayer(UndeadKnightModel.INNER_ARMOR_LAYER)),
                new AurorianHumanoidModel<>(context.bakeLayer(UndeadKnightModel.OUTER_ARMOR_LAYER)),
                context.getModelManager()));
//?} else {
        this(context, ModelLayers.ZOMBIE, ModelLayers.ZOMBIE_INNER_ARMOR, ModelLayers.ZOMBIE_OUTER_ARMOR);
    }

    public UndeadKnightRenderer(EntityRendererProvider.Context context, ModelLayerLocation model, ModelLayerLocation innerArmor, ModelLayerLocation outerArmor) {
        super(context, new HumanoidModel<>(context.bakeLayer(model)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(innerArmor)), new HumanoidModel<>(context.bakeLayer(outerArmor)), context.getModelManager()));
//?}
    }

    @Override
//? if 1.19.2 {
    protected void scale(UndeadKnightEntity pLivingEntity, PoseStack pMatrixStack, float pPartialTickTime) {
        pMatrixStack.scale(1.3F, 1.3F, 1.3F);
        super.scale(pLivingEntity, pMatrixStack, pPartialTickTime);
//?} else if 1.20.1 {
    protected void scale(UndeadKnightEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.3F, 1.3F, 1.3F);
        super.scale(entity, poseStack, partialTick);
//?} else {
    protected void scale(UndeadKnightEntity pLivingEntity, PoseStack pMatrixStack, float pPartialTickTime) {
        // UK4: upstream MobScale 1.3 (hitbox already sized with 1.3)
        pMatrixStack.scale(1.3F, 1.3F, 1.3F);
        super.scale(pLivingEntity, pMatrixStack, pPartialTickTime);
//?}
    }

    @Override
//? if 1.20.1 {
    public ResourceLocation getTextureLocation(UndeadKnightEntity entity) {
//?} else {
    public ResourceLocation getTextureLocation(UndeadKnightEntity pEntity) {
//?}
        return TEXTURE;
    }
}
