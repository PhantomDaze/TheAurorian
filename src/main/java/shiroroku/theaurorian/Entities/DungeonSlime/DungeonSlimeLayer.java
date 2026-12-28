package shiroroku.theaurorian.Entities.DungeonSlime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SlimeModel;
//?}
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class DungeonSlimeLayer extends RenderLayer<DungeonSlimeEntity, DungeonSlimeModel> {

//? if 1.20.1 {
    private final DungeonSlimeOuterModel<DungeonSlimeEntity> model;
//?} else {
    private final EntityModel<DungeonSlimeEntity> model;
//?}

//? if 1.20.1 {
    public DungeonSlimeLayer(RenderLayerParent<DungeonSlimeEntity, DungeonSlimeModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new DungeonSlimeOuterModel<>(modelSet.bakeLayer(DungeonSlimeModel.MODEL_LAYER_LOCATION_OUTER));
//?} else {
    public DungeonSlimeLayer(RenderLayerParent<DungeonSlimeEntity, DungeonSlimeModel> pRenderer, EntityModelSet set) {
        super(pRenderer);
        this.model = new SlimeModel<>(set.bakeLayer(DungeonSlimeModel.MODEL_LAYER_LOCATION_OUTER));
//?}
    }

//? if 1.20.1 {
    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, DungeonSlimeEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        boolean glowing = Minecraft.getInstance().shouldEntityAppearGlowing(entity) && entity.isInvisible();
        if (!entity.isInvisible() || glowing) {
            VertexConsumer vertexConsumer = glowing
                    ? buffer.getBuffer(RenderType.outline(this.getTextureLocation(entity)))
                    : buffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entity)));
//?} else {
    public void render(PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight, DungeonSlimeEntity dungeonSlimeEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        boolean glowing = Minecraft.getInstance().shouldEntityAppearGlowing(dungeonSlimeEntity) && dungeonSlimeEntity.isInvisible();
        if (!dungeonSlimeEntity.isInvisible() || glowing) {
            VertexConsumer vertexconsumer = glowing ? pBuffer.getBuffer(RenderType.outline(this.getTextureLocation(dungeonSlimeEntity))) : pBuffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(dungeonSlimeEntity)));
//?}
            this.getParentModel().copyPropertiesTo(this.model);
//? if 1.19.2 {
            this.model.prepareMobModel(dungeonSlimeEntity, pLimbSwing, pLimbSwingAmount, pPartialTicks);
            this.model.setupAnim(dungeonSlimeEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
            this.model.renderToBuffer(pMatrixStack, vertexconsumer, pPackedLight, LivingEntityRenderer.getOverlayCoords(dungeonSlimeEntity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
//?} else if 1.20.1 {
            this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.model.renderToBuffer(poseStack, vertexConsumer, packedLight,
                    LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
//?} else {
            this.model.prepareMobModel(dungeonSlimeEntity, pLimbSwing, pLimbSwingAmount, pPartialTicks);
            this.model.setupAnim(dungeonSlimeEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
            this.model.renderToBuffer(pMatrixStack, vertexconsumer, pPackedLight, LivingEntityRenderer.getOverlayCoords(dungeonSlimeEntity, 0.0F), -1);
//?}
        }
    }
}
