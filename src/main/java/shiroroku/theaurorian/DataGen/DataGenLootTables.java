package shiroroku.theaurorian.DataGen;

//? if >=1.21 {
import com.google.gson.JsonObject;
//?}
//? if 1.19.2 {
import net.minecraft.data.DataGenerator;
//?} else {
import net.minecraft.data.PackOutput;
//?}
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

import java.io.IOException;
//? if >=1.20.1 {
import java.io.UncheckedIOException;
//?}
import java.nio.file.Files;
import java.nio.file.Path;
//? if >=1.20.1 {
import java.util.concurrent.CompletableFuture;
//?}

/**
 * 战利品表数据生成器：把 {@link LootData} 中的 27 张静态战利品表直接写成 JSON 文件。
 *
 * <p>不使用 LootTableProvider / LootPool 构建，避免丢失原有 legacy JSON 的细节（显式 weight、
 * 未加命名空间前缀的函数名、被忽略字段等）。1.21.1 输出前经 {@link LootAdapter} 转换格式。</p>
 */
public class DataGenLootTables implements DataProvider {

//? if >=1.21 {
    private static final String LOOT_DIR = "loot_table";
//?} else {
    private static final String LOOT_DIR = "loot_tables";
//?}

//? if 1.19.2 {
    private final DataGenerator.PathProvider pathProvider;

    public DataGenLootTables(DataGenerator generator) {
        this.pathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, LOOT_DIR);
    }
//?} else {
    private final PackOutput.PathProvider pathProvider;

    public DataGenLootTables(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, LOOT_DIR);
    }
//?}

    @Override
    public String getName() {
        return "Loot tables for mod: theaurorian";
    }

//? if 1.19.2 {
    @Override
    public void run(CachedOutput cache) throws IOException {
        for (LootData.Table table : LootData.all()) {
            Path target = this.pathProvider.json(tableId(table.path()));
            Files.createDirectories(target.getParent());
            DataProvider.saveStable(cache, table.legacyJson(), target);
        }
    }
//?} else if 1.20.1 {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (LootData.Table table : LootData.all()) {
            Path target = this.pathProvider.json(tableId(table.path()));
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            DataProvider.saveStable(cache, table.legacyJson(), target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?} else {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (LootData.Table table : LootData.all()) {
            Path target = this.pathProvider.json(tableId(table.path()));
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            JsonObject modernJson = LootAdapter.toModern(table.legacyJson(), table.kind());
            DataProvider.saveStable(cache, modernJson, target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?}

//? if <1.21 {
    private static ResourceLocation tableId(String path) {
        return new ResourceLocation(TheAurorian.MODID, path);
    }
//?} else {
    private static ResourceLocation tableId(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheAurorian.MODID, path);
    }
//?}
}
