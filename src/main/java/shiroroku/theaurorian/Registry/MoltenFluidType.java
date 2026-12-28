package shiroroku.theaurorian.Registry;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if <1.21 {
import net.minecraft.resources.ResourceLocation;
//?} else {
//?}
import net.minecraft.sounds.SoundEvents;
//? if <1.21 {
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
//?} else {
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
//?}
import shiroroku.theaurorian.TheAurorian;
//? if <1.21 {

import java.util.function.Consumer;
//?} else {
//?}

/**
 * Lava-like fluid type for the molten metals used by the Tinkers' Construct smeltery.
 * Values mirror upstream's 1.12 molten fluids (density 2000, viscosity 10000, temperature 800, luminosity 10).
//? if <1.21 {
//?} else {
 *
 * <p>Client textures are registered separately via {@code RegisterClientExtensionsEvent}
 * (see {@link shiroroku.theaurorian.EventsClient#onRegisterClientExtensions}) because
 * {@code FluidType#initializeClient} is deprecated for removal in NeoForge 1.21.1.</p>
//?}
 */
public class MoltenFluidType extends FluidType {
//? if <1.21 {

    private final String name;
//?} else {
//?}

    public MoltenFluidType(String name) {
        super(FluidType.Properties.create()
                .density(2000)
                .viscosity(10000)
                .temperature(800)
                .lightLevel(10)
                .descriptionId("fluid." + TheAurorian.MODID + ".molten_" + name)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .motionScale(0.0023333333333333335D)
                .canSwim(false)
                .canDrown(false)
//? if <1.21 {
                .pathType(BlockPathTypes.LAVA)
//?} else {
                .pathType(PathType.LAVA)
//?}
                .adjacentPathType(null));
//? if <1.21 {
        this.name = name;
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceUtil.id(TheAurorian.MODID, "block/molten_" + name);
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceUtil.id(TheAurorian.MODID, "block/molten_" + name + "_flow");
            }
        });
//?} else {
//?}
    }
}
