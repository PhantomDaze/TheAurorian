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
 * 配方数据生成器：把 {@link RecipeData} 中的 274 条配方直接写成 JSON 文件。
 *
 * <p>不使用 RecipeProvider / RecipeBuilder，避免自动生成配方进度（advancement）。
 * 1.21+ 只输出 248 条通用配方（跳过 Tinkers），并在输出前经 {@link RecipeAdapter} 转换格式。</p>
 */
public class DataGenRecipes implements DataProvider {

//? if >=1.21 {
    private static final String RECIPE_DIR = "recipe";
//?} else {
    private static final String RECIPE_DIR = "recipes";
//?}

//? if 1.19.2 {
    private final DataGenerator.PathProvider pathProvider;

    public DataGenRecipes(DataGenerator generator) {
        this.pathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, RECIPE_DIR);
    }
//?} else {
    private final PackOutput.PathProvider pathProvider;

    public DataGenRecipes(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, RECIPE_DIR);
    }
//?}

    @Override
    public String getName() {
        return "Recipes for mod: theaurorian";
    }

//? if 1.19.2 {
    @Override
    public void run(CachedOutput cache) throws IOException {
        for (RecipeData.Recipe recipe : RecipeData.all()) {
            Path target = this.pathProvider.json(recipeId(recipe.path()));
            Files.createDirectories(target.getParent());
            DataProvider.saveStable(cache, recipe.legacyJson(), target);
        }
    }
//?} else if 1.20.1 {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (RecipeData.Recipe recipe : RecipeData.all()) {
            Path target = this.pathProvider.json(recipeId(recipe.path()));
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            DataProvider.saveStable(cache, recipe.legacyJson(), target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?} else {
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        for (RecipeData.Recipe recipe : RecipeData.all()) {
            // Tinkers 配方在 1.21+ 不输出（legacyJson 中也仍使用 forge: 标签）
            if (recipe.tinkersOnly()) {
                continue;
            }
            Path target = this.pathProvider.json(recipeId(recipe.path()));
            try {
                Files.createDirectories(target.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            JsonObject modernJson = RecipeAdapter.toModern(recipe.legacyJson());
            DataProvider.saveStable(cache, modernJson, target).join();
        }
        return CompletableFuture.completedFuture(null);
    }
//?}

//? if <1.21 {
    private static ResourceLocation recipeId(String path) {
        return new ResourceLocation(TheAurorian.MODID, path);
    }
//?} else {
    private static ResourceLocation recipeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheAurorian.MODID, path);
    }
//?}
}
