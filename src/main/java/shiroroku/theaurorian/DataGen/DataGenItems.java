package shiroroku.theaurorian.DataGen;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.19.2 {
import net.minecraft.data.DataGenerator;
//?} else {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
//? if <1.21 {
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
//?} else {
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.core.registries.BuiltInRegistries;
//?}
import shiroroku.theaurorian.Registry.ItemRegistry;
import shiroroku.theaurorian.TheAurorian;

import java.util.Objects;
import java.util.function.Supplier;

public class DataGenItems extends ItemModelProvider {

//? if 1.19.2 {
    public DataGenItems(DataGenerator output, ExistingFileHelper existingFileHelper) {
//?} else {
    public DataGenItems(PackOutput output, ExistingFileHelper existingFileHelper) {
//?}
        super(output, TheAurorian.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // AUTO GENERATED
        ItemRegistry.ITEMS_GEN_TEA.getEntries().stream().map(Supplier::get).forEach(this::teaItem);
        ItemRegistry.ITEMS_GEN.getEntries().stream().map(Supplier::get).forEach(this::basicItem);
        ItemRegistry.ITEMS_GEN_HANDHELD.getEntries().stream().map(Supplier::get).forEach(this::basicItemHandheld);
        ItemRegistry.ITEMS_GEN_SHIELD.getEntries().stream().map(Supplier::get).forEach(this::shieldItem);
        ItemRegistry.ITEMS_GEN_KEY.getEntries().stream().map(Supplier::get).forEach(this::keyItem);
//? if <1.21 {
        ItemRegistry.ITEMS_SPAWN_EGGS.getEntries().stream().map(Supplier::get).forEach(e -> getBuilder(Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(e)).toString()).parent(new ModelFile.UncheckedModelFile("item/template_spawn_egg")));
//?} else {
        ItemRegistry.ITEMS_SPAWN_EGGS.getEntries().stream().map(Supplier::get).forEach(e -> getBuilder(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(e)).toString()).parent(new ModelFile.UncheckedModelFile("item/template_spawn_egg")));
//?}
    }

    public void teaItem(Item item) {
//? if <1.21 {
        getBuilder(Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item)).toString()).parent(getExistingFile(modLoc("item/tea")));
//?} else {
        getBuilder(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).toString()).parent(getExistingFile(modLoc("item/tea")));
//?}
    }

    public void basicItemHandheld(Item item) {
//? if <1.21 {
        ResourceLocation location = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item));
//?} else {
        ResourceLocation location = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));
//?}
        getBuilder(location.toString())
                .parent(new ModelFile.UncheckedModelFile("item/handheld"))
                .texture("layer0", ResourceUtil.id(location.getNamespace(), "item/" + location.getPath()));
    }

    private void keyItem(Item item){
//? if <1.21 {
        ResourceLocation location = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item));
//?} else {
        ResourceLocation location = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));
//?}
        getBuilder(location.toString())
                .parent(new ModelFile.UncheckedModelFile(modLoc("item/key")))
                .texture("layer0", ResourceUtil.id(location.getNamespace(), "item/" + location.getPath()));
    }

    private void shieldItem(Item item) {
//? if <1.21 {
        ResourceLocation location = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item));
//?} else {
        ResourceLocation location = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));
//?}
        getBuilder(item.toString() + "_blocking")
                .parent(getExistingFile(modLoc("item/shield_blocking")))
                .texture("layer0", ResourceUtil.id(location.getNamespace(), "item/" + location.getPath()));
        getBuilder(item.toString())
                .parent(getExistingFile(modLoc("item/shield")))
                .texture("layer0", ResourceUtil.id(location.getNamespace(), "item/" + location.getPath()))
                .override()
//? if <1.21 {
                .predicate(ResourceUtil.parse("blocking"), 1)
                .model(new ModelFile.UncheckedModelFile(ResourceUtil.id(location.getNamespace(), "item/" + location.getPath() + "_blocking")));
//?} else {
                .predicate(ResourceLocation.withDefaultNamespace("blocking"), 1)
                .model(new ModelFile.UncheckedModelFile(ResourceUtil.id(location.getNamespace(), "item/" + location.getPath() + "_blocking")));
//?}
    }

}
