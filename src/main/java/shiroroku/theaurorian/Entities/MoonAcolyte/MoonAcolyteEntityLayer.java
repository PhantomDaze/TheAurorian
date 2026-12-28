package shiroroku.theaurorian.Entities.MoonAcolyte;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
//?}
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class MoonAcolyteEntityLayer extends RenderLayer<MoonAcolyteEntity, MoonAcolyteModel> {
//?} else {
public class MoonAcolyteEntityLayer extends RenderLayer<MoonAcolyteEntity, MoonAcolyteEntityRender.MoonAcolyteModel> {
//?}

//? if 1.19.2 {
    private static final ResourceLocation LAYER_TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/moon_acolyte_layer.png");
    private final HumanoidModel<MoonAcolyteEntity> model;
//?} else if 1.20.1 {
    private static final ResourceLocation LAYER_TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/moon_acolyte_layer.png");
    private final MoonAcolyteModel model;
//?} else {
    private static final ResourceLocation LAYER_TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/moon_acolyte_layer.png");
    private final HumanoidModel<MoonAcolyteEntity> model;
//?}

//? if 1.20.1 {
    public MoonAcolyteEntityLayer(RenderLayerParent<MoonAcolyteEntity, MoonAcolyteModel> renderer,
                                  net.minecraft.client.model.geom.EntityModelSet modelSet) {
        super(renderer);
        this.model = new MoonAcolyteModel(modelSet.bakeLayer(MoonAcolyteModel.OVERLAY_LAYER));
//?} else {
    public MoonAcolyteEntityLayer(RenderLayerParent<MoonAcolyteEntity, MoonAcolyteEntityRender.MoonAcolyteModel> pRenderer, EntityModelSet set) {
        super(pRenderer);
        this.model = new HumanoidModel<>(set.bakeLayer(ModelLayers.ZOMBIE));
//?}
    }

    @Override
//? if 1.20.1 {
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MoonAcolyteEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(LAYER_TEXTURE));
//?} else {
    public void render(PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight, MoonAcolyteEntity pEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        VertexConsumer vertexconsumer = pBuffer.getBuffer(RenderType.entityTranslucent(LAYER_TEXTURE));
//?}
        this.getParentModel().copyPropertiesTo(this.model);
//? if 1.19.2 {
        this.model.prepareMobModel(pEntity, pLimbSwing, pLimbSwingAmount, pPartialTicks);
        this.model.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
        this.model.renderToBuffer(pMatrixStack, vertexconsumer, pPackedLight, LivingEntityRenderer.getOverlayCoords(pEntity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
//?} else if 1.20.1 {
        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
//?} else {
        this.model.prepareMobModel(pEntity, pLimbSwing, pLimbSwingAmount, pPartialTicks);
        this.model.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
        this.model.renderToBuffer(pMatrixStack, vertexconsumer, pPackedLight, LivingEntityRenderer.getOverlayCoords(pEntity, 0.0F), -1);
//?}
    }
}
