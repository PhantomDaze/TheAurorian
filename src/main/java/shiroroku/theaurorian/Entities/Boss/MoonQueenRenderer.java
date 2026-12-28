package shiroroku.theaurorian.Entities.Boss;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
import com.mojang.blaze3d.vertex.PoseStack;
//?} else {
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
//? if 1.19.2 {
//?} else {
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
//?}
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
import shiroroku.theaurorian.Entities.AurorianHumanoidModel;
//?} else {
//?}
import shiroroku.theaurorian.TheAurorian;

//? if 1.20.1 {
public class MoonQueenRenderer extends HumanoidMobRenderer<MoonQueenEntity, MoonQueenModel> {
//?} else {
public class MoonQueenRenderer extends HumanoidMobRenderer<MoonQueenEntity, HumanoidModel<MoonQueenEntity>> {
//?}

//? if 1.19.2 {
    public MoonQueenRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HumanoidModel<>(pContext.bakeLayer(ModelLayers.PLAYER)), 0.6F * MoonQueenEntity.MOB_SCALE);
//?} else if 1.20.1 {
    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/moon_queen.png");

    public MoonQueenRenderer(EntityRendererProvider.Context context) {
        super(context, new MoonQueenModel(context.bakeLayer(MoonQueenModel.MODEL_LAYER_LOCATION)),
                0.6F * MoonQueenEntity.MOB_SCALE);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new AurorianHumanoidModel<>(context.bakeLayer(MoonQueenModel.INNER_ARMOR_LAYER)),
                new AurorianHumanoidModel<>(context.bakeLayer(MoonQueenModel.OUTER_ARMOR_LAYER)),
                context.getModelManager()));
//?} else {
    public MoonQueenRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HumanoidModel<>(pContext.bakeLayer(ModelLayers.ZOMBIE)), 0.6F * MoonQueenEntity.MOB_SCALE);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(pContext.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidModel<>(pContext.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                pContext.getModelManager()));
//?}
    }

    @Override
//? if 1.19.2 {
    public ResourceLocation getTextureLocation(MoonQueenEntity pEntity) {
        return ResourceUtil.id(TheAurorian.MODID, "textures/entity/moon_queen.png");
//?} else if 1.20.1 {
    public ResourceLocation getTextureLocation(MoonQueenEntity entity) {
        return TEXTURE;
//?} else {
    public ResourceLocation getTextureLocation(MoonQueenEntity pEntity) {
        return ResourceUtil.id(TheAurorian.MODID, "textures/entity/moon_queen.png");
//?}
    }
}
