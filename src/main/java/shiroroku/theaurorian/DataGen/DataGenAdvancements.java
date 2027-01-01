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
 * 进度（advancement）数据生成器：把 {@link AdvancementData} 中的 15 条 canonical 进度直接写成 JSON 文件。
 *
 * <p>不使用 AdvancementProvider 等构建器，避免改变玩家可见的进度触发条件与展示行为。
 * 1.19.2 输出前经 {@link AdvancementAdapter#toLegacy(String, JsonObject)} 转换，
 * 1.20.1 直接输出 canonical，1.21.1 输出前经
 * {@link AdvancementAdapter#toModern(String, JsonObject)} 转换。</p>
 */
public class DataGenAdvancements implements DataProvider {

//? if >=1.21 {
    private static final String ADVANCEMENT_DIR = "advancement";
//?} else {
    private static final String ADVANCEMENT_DIR = "advancements";
//?}

//? if 1.19.2 {
    private final DataGenerator.PathProvider pathProvider;

    public DataGenAdvancements(DataGenerator generator) {
        this.pathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, ADVANCEMENT_DIR);
    }
//?} else {
    private final PackOutput.PathProvider pathProvider;

    public DataGenAdvancements(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, ADVANCEMENT_DIR);
    }
//?}

    @Override
    public String getName() {
        return "Advancements for mod: theaurorian";
    }

//? if 1.19.2 {
    @Override
    public void run(CachedOutput cache) throws IOException {
        for (AdvancementData.Advancement advancement : AdvancementData.all()) {
            Path target = this.pathProvider.json(advancementId(advancement.path()));
            Files.createDirectories(target.getParent());
            DataProvider.saveStable(cache,
                    AdvancementAdapter.toLegacy(advancement.path(), advancement.json()), target);
        }
    }
//?} else if 1.20.1 {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (AdvancementData.Advancement advancement : AdvancementData.all()) {
            Path target = this.pathProvider.json(advancementId(advancement.path()));
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            DataProvider.saveStable(cache, advancement.json(), target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?} else {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (AdvancementData.Advancement advancement : AdvancementData.all()) {
            Path target = this.pathProvider.json(advancementId(advancement.path()));
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            JsonObject modernJson = AdvancementAdapter.toModern(advancement.path(), advancement.json());
            DataProvider.saveStable(cache, modernJson, target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?}

//? if <1.21 {
    private static ResourceLocation advancementId(String path) {
        return new ResourceLocation(TheAurorian.MODID, path);
    }
//?} else {
    private static ResourceLocation advancementId(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheAurorian.MODID, path);
    }
//?}
}
