package shiroroku.theaurorian.DataGen;

//? if 1.19.2 {
import net.minecraft.data.DataGenerator;
//?} else {
import net.minecraft.data.PackOutput;
//?}
//? if <1.21 {
import net.minecraftforge.common.data.LanguageProvider;
//?} else {
import net.neoforged.neoforge.common.data.LanguageProvider;
//?}
import shiroroku.theaurorian.TheAurorian;

import java.util.Map;

/**
 * 语言文件数据生成器，输出 {@code assets/theaurorian/lang/<locale>.json}。
 * 译文统一维护在 LangData，每个 locale 注册一个实例；1.19.2 使用 DataGenerator 构造，
 * 1.20.1/1.21.1 使用 PackOutput 构造，其余逻辑三版本共享。
 */
public class DataGenLanguage extends LanguageProvider {
    private final Map<String, String> translations;

//? if 1.19.2 {
    public DataGenLanguage(DataGenerator generator, String locale) {
        super(generator, TheAurorian.MODID, locale);
        this.translations = LangData.byLocale(locale);
    }
//?} else {
    public DataGenLanguage(PackOutput output, String locale) {
        super(output, TheAurorian.MODID, locale);
        this.translations = LangData.byLocale(locale);
    }
//?}

    @Override
    protected void addTranslations() {
        this.translations.forEach((key, value) -> add(key, value));
    }
}
