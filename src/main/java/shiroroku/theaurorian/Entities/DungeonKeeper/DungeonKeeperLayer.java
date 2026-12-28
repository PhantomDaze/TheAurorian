package shiroroku.theaurorian.Entities.DungeonKeeper;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.vertex.PoseStack;
//? if 1.20.1 {
import net.minecraft.client.renderer.MultiBufferSource;
//?} else {
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SkeletonModel;
//?}
import net.minecraft.client.model.geom.EntityModelSet;
//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
import shiroroku.theaurorian.Entities.AurorianSkeletonModel;
//?} else {
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
//?}
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class DungeonKeeperLayer extends RenderLayer<DungeonKeeperEntity, DungeonKeeperModel> {
//?} else {
public class DungeonKeeperLayer<T extends Mob & RangedAttackMob, M extends EntityModel<T>> extends RenderLayer<T, M> {
//?}

//? if 1.19.2 {
    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/dungeon_keeper/dungeon_keeper_layer.png");
    private final SkeletonModel<T> layerModel;
//?} else if 1.20.1 {
    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/dungeon_keeper/dungeon_keeper_layer.png");
    private final AurorianSkeletonModel<DungeonKeeperEntity> layerModel;
//?} else {
    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/dungeon_keeper/dungeon_keeper_layer.png");
    private final SkeletonModel<T> layerModel;
//?}

//? if 1.20.1 {
    public DungeonKeeperLayer(RenderLayerParent<DungeonKeeperEntity, DungeonKeeperModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.layerModel = new AurorianSkeletonModel<>(modelSet.bakeLayer(DungeonKeeperModel.CLOTHING_LAYER));
//?} else {
    public DungeonKeeperLayer(RenderLayerParent<T, M> pRenderer, EntityModelSet model) {
        super(pRenderer);
        this.layerModel = new SkeletonModel<>(model.bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
//?}
    }

//? if 1.19.2 {
    public void render(PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        coloredCutoutModelCopyLayerRender(this.getParentModel(), this.layerModel, TEXTURE, pMatrixStack, pBuffer, pPackedLight, pLivingEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch, pPartialTicks, 1.0F, 1.0F, 1.0F);
//?} else if 1.20.1 {
    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, DungeonKeeperEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        coloredCutoutModelCopyLayerRender(this.getParentModel(), this.layerModel, TEXTURE, poseStack, buffer,
                packedLight, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTicks,
                1.0F, 1.0F, 1.0F);
//?} else {
    public void render(PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        coloredCutoutModelCopyLayerRender(this.getParentModel(), this.layerModel, TEXTURE, pMatrixStack, pBuffer, pPackedLight, pLivingEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch, pPartialTicks, net.minecraft.util.FastColor.ARGB32.color(255, (int)(1.0*255), (int)(1.0*255), (int)(1.0*255)));
//?}
    }
}
