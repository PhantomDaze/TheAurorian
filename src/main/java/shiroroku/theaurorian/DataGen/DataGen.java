//? if 1.19.2 {
package shiroroku.theaurorian.DataGen;

import net.minecraft.data.DataGenerator;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import shiroroku.theaurorian.TheAurorian;

@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGen {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        generator.addProvider(event.includeClient(), new DataGenBlocks(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeClient(), new DataGenItems(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DataGenItemsTags(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DataGenBlocksTags(generator, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DataGenBlocksLoot(generator));
    }

}
//?} else if 1.20.1 {
package shiroroku.theaurorian.DataGen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import shiroroku.theaurorian.TheAurorian;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGen {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new DataGenBlocks(output, helper));
        generator.addProvider(event.includeClient(), new DataGenItems(output, helper));
        DataGenBlocksTags blockTags = new DataGenBlocksTags(output, lookup, helper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new DataGenItemsTags(output, lookup, blockTags.contentsGetter(), helper));
        generator.addProvider(event.includeServer(), new DataGenBlocksLoot(output));
    }

}
//?} else {
package shiroroku.theaurorian.DataGen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import shiroroku.theaurorian.TheAurorian;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = TheAurorian.MODID)
public class DataGen {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new DataGenBlocks(output, helper));
        generator.addProvider(event.includeClient(), new DataGenItems(output, helper));
        DataGenBlocksTags blockTags = new DataGenBlocksTags(output, lookup, helper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new DataGenItemsTags(output, lookup, blockTags.contentsGetter(), helper));
        generator.addProvider(event.includeServer(), new DataGenBlocksLoot(output, lookup));
    }

}
//?}
