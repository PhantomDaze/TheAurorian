package shiroroku.theaurorian.DataGen;

//? if 1.19.2 {
import com.google.gson.JsonObject;
//?}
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
 * 世界生成数据生成器：把 {@link WorldgenData} 中的 {@code worldgen} / {@code dimension} /
 * {@code dimension_type} 静态 JSON 直接写成数据包文件。
 *
 * <p>1.19.2 输出前经 {@link WorldgenAdapter#toLegacy} 还原旧版 biome 格式；1.20.1 直接输出
 * canonical（额外含 {@code worldgen/template_pool/ruined_house}）；1.21.1 输出前经
 * {@link WorldgenAdapter#toModern} 拍平 uniform 包装。</p>
 */
public class DataGenWorldgen implements DataProvider {

    private static final String WORLDGEN_DIR = "worldgen";
    private static final String DIMENSION_DIR = "dimension";
    private static final String DIMENSION_TYPE_DIR = "dimension_type";

//? if 1.19.2 {
    private final DataGenerator.PathProvider worldgenPathProvider;
    private final DataGenerator.PathProvider dimensionPathProvider;
    private final DataGenerator.PathProvider dimensionTypePathProvider;

    public DataGenWorldgen(DataGenerator generator) {
        this.worldgenPathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, WORLDGEN_DIR);
        this.dimensionPathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, DIMENSION_DIR);
        this.dimensionTypePathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, DIMENSION_TYPE_DIR);
    }
//?} else {
    private final PackOutput.PathProvider worldgenPathProvider;
    private final PackOutput.PathProvider dimensionPathProvider;
    private final PackOutput.PathProvider dimensionTypePathProvider;

    public DataGenWorldgen(PackOutput output) {
        this.worldgenPathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, WORLDGEN_DIR);
        this.dimensionPathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, DIMENSION_DIR);
        this.dimensionTypePathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, DIMENSION_TYPE_DIR);
    }
//?}

    @Override
    public String getName() {
        return "Worldgen for mod: theaurorian";
    }

//? if 1.19.2 {
    @Override
    public void run(CachedOutput cache) throws IOException {
        for (WorldgenData.Entry entry : WorldgenData.all()) {
            JsonObject legacyJson = WorldgenAdapter.toLegacy(entry, entry.json());
            Path target = targetPath(entry);
            Files.createDirectories(target.getParent());
            DataProvider.saveStable(cache, legacyJson, target);
        }
    }
//?} else if 1.20.1 {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (WorldgenData.Entry entry : WorldgenData.all()) {
            Path target = targetPath(entry);
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            DataProvider.saveStable(cache, entry.json(), target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?} else {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (WorldgenData.Entry entry : WorldgenData.all()) {
            Path target = targetPath(entry);
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            JsonObject modernJson = WorldgenAdapter.toModern(entry, entry.json());
            DataProvider.saveStable(cache, modernJson, target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?}

    /** 按 {@code entry.dir()} 选择对应的路径提供器。 */
//? if 1.19.2 {
    private DataGenerator.PathProvider providerFor(String dir) {
//?} else {
    private PackOutput.PathProvider providerFor(String dir) {
//?}
        if (WORLDGEN_DIR.equals(dir)) {
            return this.worldgenPathProvider;
        }
        if (DIMENSION_DIR.equals(dir)) {
            return this.dimensionPathProvider;
        }
        if (DIMENSION_TYPE_DIR.equals(dir)) {
            return this.dimensionTypePathProvider;
        }
        throw new IllegalArgumentException("未知的世界生成目录: " + dir);
    }

    /** 计算条目对应的输出文件路径（路径相对于其目录，不含 .json）。 */
    private Path targetPath(WorldgenData.Entry entry) {
        return providerFor(entry.dir()).json(worldgenFileId(entry.path()));
    }

//? if <1.21 {
    private static ResourceLocation worldgenFileId(String path) {
        return new ResourceLocation(TheAurorian.MODID, path);
    }
//?} else {
    private static ResourceLocation worldgenFileId(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheAurorian.MODID, path);
    }
//?}
}
