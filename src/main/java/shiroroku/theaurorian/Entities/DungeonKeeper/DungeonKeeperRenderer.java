package shiroroku.theaurorian.Entities.DungeonKeeper;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.vertex.PoseStack;
//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
import shiroroku.theaurorian.Entities.AurorianHumanoidModel;
import shiroroku.theaurorian.Entities.AurorianSkeletonModel;
//?} else {
import net.minecraft.world.entity.monster.AbstractSkeleton;
//?}
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class DungeonKeeperRenderer extends HumanoidMobRenderer<DungeonKeeperEntity, DungeonKeeperModel> {
//?} else {
public class DungeonKeeperRenderer extends HumanoidMobRenderer<AbstractSkeleton, DungeonKeeperModel> {
//?}

    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/dungeon_keeper/dungeon_keeper.png");

//? if 1.19.2 {
    public DungeonKeeperRenderer(EntityRendererProvider.Context ctx) {
        this(ctx, ModelLayers.STRAY, ModelLayers.STRAY_INNER_ARMOR, ModelLayers.STRAY_OUTER_ARMOR);
    }

    public DungeonKeeperRenderer(EntityRendererProvider.Context pContext, ModelLayerLocation model, ModelLayerLocation p_174384_, ModelLayerLocation p_174385_) {
        super(pContext, new DungeonKeeperModel(pContext.bakeLayer(model)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new SkeletonModel<>(pContext.bakeLayer(p_174384_)), new SkeletonModel<>(pContext.bakeLayer(p_174385_))));
        this.addLayer(new DungeonKeeperLayer<>(this, pContext.getModelSet()));
//?} else if 1.20.1 {
    public DungeonKeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new DungeonKeeperModel(context.bakeLayer(DungeonKeeperModel.MODEL_LAYER_LOCATION)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new AurorianHumanoidModel<>(context.bakeLayer(DungeonKeeperModel.INNER_ARMOR_LAYER)),
                new AurorianHumanoidModel<>(context.bakeLayer(DungeonKeeperModel.OUTER_ARMOR_LAYER)),
                context.getModelManager()));
        this.addLayer(new DungeonKeeperLayer(this, context.getModelSet()));
//?} else {
    public DungeonKeeperRenderer(EntityRendererProvider.Context ctx) {
        this(ctx, ModelLayers.STRAY, ModelLayers.STRAY_INNER_ARMOR, ModelLayers.STRAY_OUTER_ARMOR);
    }

    public DungeonKeeperRenderer(EntityRendererProvider.Context pContext, ModelLayerLocation model, ModelLayerLocation p_174384_, ModelLayerLocation p_174385_) {
        super(pContext, new DungeonKeeperModel(pContext.bakeLayer(model)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new SkeletonModel<>(pContext.bakeLayer(p_174384_)), new SkeletonModel<>(pContext.bakeLayer(p_174385_)), pContext.getModelManager()));
        this.addLayer(new DungeonKeeperLayer<>(this, pContext.getModelSet()));
//?}
    }

    @Override
//? if 1.20.1 {
    protected void scale(DungeonKeeperEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(2.0F, 2.0F, 2.0F);
        super.scale(entity, poseStack, partialTick);
//?} else {
    protected void scale(AbstractSkeleton pLivingEntity, PoseStack pMatrixStack, float pPartialTickTime) {
        // The enlarged hitbox is independent from this visual model scale.
        pMatrixStack.scale(2.0F, 2.0F, 2.0F);
        super.scale(pLivingEntity, pMatrixStack, pPartialTickTime);
//?}
    }

    @Override
//? if 1.20.1 {
    protected boolean isShaking(DungeonKeeperEntity entity) {
        return entity.isShaking();
    }

    @Override
    public ResourceLocation getTextureLocation(DungeonKeeperEntity entity) {
//?} else {
    public ResourceLocation getTextureLocation(AbstractSkeleton dungeonSlimeEntity) {
//?}
        return TEXTURE;
    }
}
