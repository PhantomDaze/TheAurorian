package shiroroku.theaurorian.Entities.Passive;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.vertex.PoseStack;
//? if 1.20.1 {
//?} else {
import net.minecraft.client.model.geom.EntityModelSet;
//?}
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
//? if 1.20.1 {
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.model.geom.EntityModelSet;
//?} else {
//?}
import net.minecraft.resources.ResourceLocation;
//? if <1.21 {
//?} else {
import net.minecraft.util.FastColor;
//?}
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
//? if 1.20.1 {
import shiroroku.theaurorian.TheAurorian;
//?} else {
//?}

public class AurorianSheepEntityLayer extends RenderLayer<AurorianSheepEntity, AurorianSheepEntityModel2> {

//? if 1.19.2 {
    private static final ResourceLocation LAYER_TEXTURE = ResourceUtil.parse("textures/entity/sheep/sheep_fur.png");

//?} else if 1.20.1 {
    private static final ResourceLocation LAYER_TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/aurorian_sheep_fur.png");
//?} else {
    private static final ResourceLocation LAYER_TEXTURE = ResourceLocation.parse("textures/entity/sheep/sheep_fur.png");
//?}
    private final AurorianSheepEntityModel1 layerModel;

    public AurorianSheepEntityLayer(RenderLayerParent<AurorianSheepEntity, AurorianSheepEntityModel2> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.layerModel = new AurorianSheepEntityModel1(modelSet.bakeLayer(AurorianSheepEntityModel1.MODEL_LAYER_LOCATION));
    }

    @Override
//? if 1.19.2 {
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AurorianSheepEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
//?} else {
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AurorianSheepEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
//?}
        if (!entity.isSheared() && !entity.isInvisible()) {
//? if <1.21 {
            float red;
            float green;
            float blue;
//?} else {
            int color;
//?}
            if (entity.getColor() == DyeColor.PURPLE) {
//? if <1.21 {
                red = 117.0F / 255.0F;
                green = 69.0F / 255.0F;
                blue = 254.0F / 255.0F;
//?} else {
                color = FastColor.ARGB32.color(255, 117, 69, 254);
//?}
            } else if (entity.getColor() == DyeColor.LIGHT_BLUE) {
//? if <1.21 {
                red = 95.0F / 255.0F;
                green = 169.0F / 255.0F;
                blue = 237.0F / 255.0F;
//?} else {
                color = FastColor.ARGB32.color(255, 95, 169, 237);
//?}
            } else {
//? if <1.21 {
                float[] rgb = Sheep.getColorArray(entity.getColor());
                red = rgb[0];
                green = rgb[1];
                blue = rgb[2];
//?} else {
                color = Sheep.getColor(entity.getColor());
//?}
            }
//? if 1.19.2 {
            coloredCutoutModelCopyLayerRender(this.getParentModel(), this.layerModel, LAYER_TEXTURE, poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTicks, red, green, blue);
//?} else if 1.20.1 {
            coloredCutoutModelCopyLayerRender(this.getParentModel(), this.layerModel, LAYER_TEXTURE, poseStack,
                    buffer, packedLight, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch,
                    partialTicks, red, green, blue);
//?} else {
            coloredCutoutModelCopyLayerRender(
                    this.getParentModel(), this.layerModel, LAYER_TEXTURE,
                    poseStack, buffer, packedLight, entity,
                    limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTicks, color);
//?}
        }
    }
}
