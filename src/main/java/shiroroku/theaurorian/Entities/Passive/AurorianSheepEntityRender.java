package shiroroku.theaurorian.Entities.Passive;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
import com.mojang.blaze3d.vertex.PoseStack;
//?} else {
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
//? if 1.20.1 {
import shiroroku.theaurorian.TheAurorian;
//?} else {
//?}

public class AurorianSheepEntityRender extends MobRenderer<AurorianSheepEntity, AurorianSheepEntityModel2> {

//? if 1.19.2 {
    private static final ResourceLocation TEXTURE = ResourceUtil.parse("textures/entity/sheep/sheep.png");
//?} else if 1.20.1 {
    private static final ResourceLocation TEXTURE = ResourceUtil.id(TheAurorian.MODID, "textures/entity/aurorian_sheep.png");
//?} else {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("textures/entity/sheep/sheep.png");
//?}

    public AurorianSheepEntityRender(EntityRendererProvider.Context context) {
        super(context, new AurorianSheepEntityModel2(context.bakeLayer(AurorianSheepEntityModel2.MODEL_LAYER_LOCATION)), 0.7F);
        this.addLayer(new AurorianSheepEntityLayer(this, context.getModelSet()));
    }

    @Override
//? if 1.20.1 {
    public ResourceLocation getTextureLocation(AurorianSheepEntity entity) {
//?} else {
    public ResourceLocation getTextureLocation(AurorianSheepEntity pEntity) {
//?}
        return TEXTURE;
    }
}
