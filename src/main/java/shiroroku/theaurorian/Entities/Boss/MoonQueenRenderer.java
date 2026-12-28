//? if 1.19.2 {
package shiroroku.theaurorian.Entities.Boss;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

public class MoonQueenRenderer extends HumanoidMobRenderer<MoonQueenEntity, HumanoidModel<MoonQueenEntity>> {

    public MoonQueenRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HumanoidModel<>(pContext.bakeLayer(ModelLayers.PLAYER)), 0.6F * MoonQueenEntity.MOB_SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(MoonQueenEntity pEntity) {
        return new ResourceLocation(TheAurorian.MODID, "textures/entity/moon_queen.png");
    }
}
//?} else if 1.20.1 {
package shiroroku.theaurorian.Entities.Boss;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.Entities.AurorianHumanoidModel;
import shiroroku.theaurorian.TheAurorian;

public class MoonQueenRenderer extends HumanoidMobRenderer<MoonQueenEntity, MoonQueenModel> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(TheAurorian.MODID, "textures/entity/moon_queen.png");

    public MoonQueenRenderer(EntityRendererProvider.Context context) {
        super(context, new MoonQueenModel(context.bakeLayer(MoonQueenModel.MODEL_LAYER_LOCATION)),
                0.6F * MoonQueenEntity.MOB_SCALE);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new AurorianHumanoidModel<>(context.bakeLayer(MoonQueenModel.INNER_ARMOR_LAYER)),
                new AurorianHumanoidModel<>(context.bakeLayer(MoonQueenModel.OUTER_ARMOR_LAYER)),
                context.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(MoonQueenEntity entity) {
        return TEXTURE;
    }
}
//?} else {
package shiroroku.theaurorian.Entities.Boss;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

public class MoonQueenRenderer extends HumanoidMobRenderer<MoonQueenEntity, HumanoidModel<MoonQueenEntity>> {

    public MoonQueenRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HumanoidModel<>(pContext.bakeLayer(ModelLayers.ZOMBIE)), 0.6F * MoonQueenEntity.MOB_SCALE);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(pContext.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidModel<>(pContext.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                pContext.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(MoonQueenEntity pEntity) {
        return ResourceLocation.fromNamespaceAndPath(TheAurorian.MODID, "textures/entity/moon_queen.png");
    }
}
//?}
