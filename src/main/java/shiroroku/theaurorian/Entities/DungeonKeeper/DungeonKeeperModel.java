package shiroroku.theaurorian.Entities.DungeonKeeper;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.20.1 {
import net.minecraft.client.model.geom.ModelLayerLocation;
//?} else {
import net.minecraft.client.model.SkeletonModel;
//?}
import net.minecraft.client.model.geom.ModelPart;
//? if 1.20.1 {
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.Entities.AurorianSkeletonModel;
import shiroroku.theaurorian.TheAurorian;
//?} else {
import net.minecraft.world.entity.monster.AbstractSkeleton;
//?}

//? if 1.20.1 {
public class DungeonKeeperModel extends AurorianSkeletonModel<DungeonKeeperEntity> {

    public static final ModelLayerLocation MODEL_LAYER_LOCATION = layer("main");
    public static final ModelLayerLocation INNER_ARMOR_LAYER = layer("inner_armor");
    public static final ModelLayerLocation OUTER_ARMOR_LAYER = layer("outer_armor");
    public static final ModelLayerLocation CLOTHING_LAYER = layer("outer");

    public DungeonKeeperModel(ModelPart root) {
        super(root);
//?} else {
public class DungeonKeeperModel extends SkeletonModel<AbstractSkeleton> {
    public DungeonKeeperModel(ModelPart pRoot) {
        super(pRoot);
//?}
    }

//? if 1.20.1 {
    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceUtil.id(TheAurorian.MODID, "dungeon_keeper"), name);
//?} else {
    @Override
    public void setupAnim(AbstractSkeleton pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        super.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);

//?}
    }
}
