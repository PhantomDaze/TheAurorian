package shiroroku.theaurorian.DataGen;

//? if 1.19.2 {
//?} else {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.data.DataGenerator;
//? if 1.19.2 {
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else if 1.20.1 {
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
//?}
import shiroroku.theaurorian.TheAurorian;
//? if 1.19.2 {
//?} else {

import java.util.concurrent.CompletableFuture;
//?}

//? if <1.21 {
@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
//?} else {
@EventBusSubscriber(modid = TheAurorian.MODID)
//?}
public class DataGen {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
//? if 1.19.2 {
        generator.addProvider(event.includeClient(), new DataGenBlocks(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeClient(), new DataGenItems(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeClient(), new DataGenLanguage(generator, "en_us"));
        generator.addProvider(event.includeClient(), new DataGenLanguage(generator, "es_es"));
        generator.addProvider(event.includeClient(), new DataGenLanguage(generator, "zh_cn"));
        generator.addProvider(event.includeServer(), new DataGenItemsTags(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DataGenBlocksTags(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DataGenBlocksLoot(generator));
        generator.addProvider(event.includeServer(), new DataGenLootTables(generator));
        generator.addProvider(event.includeServer(), new DataGenEntityTypeTags(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DataGenRecipes(generator));
        generator.addProvider(event.includeServer(), new DataGenAdvancements(generator));
        generator.addProvider(event.includeServer(), new DataGenWorldgen(generator));
//?} else if 1.20.1 {
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new DataGenBlocks(output, helper));
        generator.addProvider(event.includeClient(), new DataGenItems(output, helper));
        generator.addProvider(event.includeClient(), new DataGenLanguage(output, "en_us"));
        generator.addProvider(event.includeClient(), new DataGenLanguage(output, "es_es"));
        generator.addProvider(event.includeClient(), new DataGenLanguage(output, "zh_cn"));
        DataGenBlocksTags blockTags = new DataGenBlocksTags(output, lookup, helper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new DataGenItemsTags(output, lookup, blockTags.contentsGetter(), helper));
        generator.addProvider(event.includeServer(), new DataGenBlocksLoot(output));
        generator.addProvider(event.includeServer(), new DataGenLootTables(output));
        generator.addProvider(event.includeServer(), new DataGenEntityTypeTags(output, lookup, helper));
        generator.addProvider(event.includeServer(), new DataGenRecipes(output));
        generator.addProvider(event.includeServer(), new DataGenAdvancements(output));
        generator.addProvider(event.includeServer(), new DataGenWorldgen(output));
//?} else {
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new DataGenBlocks(output, helper));
        generator.addProvider(event.includeClient(), new DataGenItems(output, helper));
        generator.addProvider(event.includeClient(), new DataGenLanguage(output, "en_us"));
        generator.addProvider(event.includeClient(), new DataGenLanguage(output, "es_es"));
        generator.addProvider(event.includeClient(), new DataGenLanguage(output, "zh_cn"));
        DataGenBlocksTags blockTags = new DataGenBlocksTags(output, lookup, helper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new DataGenItemsTags(output, lookup, blockTags.contentsGetter(), helper));
        generator.addProvider(event.includeServer(), new DataGenBlocksLoot(output, lookup));
        generator.addProvider(event.includeServer(), new DataGenLootTables(output));
        generator.addProvider(event.includeServer(), new DataGenEntityTypeTags(output, lookup, helper));
        generator.addProvider(event.includeServer(), new DataGenRecipes(output));
        generator.addProvider(event.includeServer(), new DataGenAdvancements(output));
        generator.addProvider(event.includeServer(), new DataGenWorldgen(output));
//?}
    }

}
