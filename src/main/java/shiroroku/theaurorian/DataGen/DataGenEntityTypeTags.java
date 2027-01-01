package shiroroku.theaurorian.DataGen;

import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.19.2 {
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
//?} else {
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
//?}
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
//? if <1.21 {
import net.minecraftforge.common.data.ExistingFileHelper;
//?} else {
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//?}
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Registry.EntityRegistry;
import shiroroku.theaurorian.TheAurorian;

//? if >=1.20.1 {
import java.util.concurrent.CompletableFuture;
//?}

/**
 * 实体类型 tag 数据生成（三版本共享源码）。
 * 1.19.2 / 1.20.1 由原版 TagManager 输出到 data/&lt;namespace&gt;/tags/entity_types/&lt;path&gt;.json；
 * 1.21.1 起原版将目录更名为 data/&lt;namespace&gt;/tags/entity_type/&lt;path&gt;.json。
 * 重写 addTags 时不调用 super，仅生成 The Aurorian 自己的实体条目（与原 provider 行为一致）。
 */
public class DataGenEntityTypeTags extends EntityTypeTagsProvider {

//? if 1.19.2 {
    // 1.19.2 没有 net.minecraft.core.registries.Registries，改用 Registry.ENTITY_TYPE_REGISTRY 创建 TagKey
    public static final TagKey<EntityType<?>> ARTHROPOD = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, ResourceUtil.id("minecraft", "arthropod"));
    public static final TagKey<EntityType<?>> SENSITIVE_TO_BANE_OF_ARTHROPODS = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, ResourceUtil.id("minecraft", "sensitive_to_bane_of_arthropods"));
    public static final TagKey<EntityType<?>> SENSITIVE_TO_SMITE = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, ResourceUtil.id("minecraft", "sensitive_to_smite"));
    public static final TagKey<EntityType<?>> UNDEAD = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, ResourceUtil.id("minecraft", "undead"));
//?} else {
    // 1.20.1 起通过 Registries.ENTITY_TYPE 创建原版实体类型 tag 的 TagKey
    public static final TagKey<EntityType<?>> ARTHROPOD = TagKey.create(Registries.ENTITY_TYPE, ResourceUtil.id("minecraft", "arthropod"));
    public static final TagKey<EntityType<?>> SENSITIVE_TO_BANE_OF_ARTHROPODS = TagKey.create(Registries.ENTITY_TYPE, ResourceUtil.id("minecraft", "sensitive_to_bane_of_arthropods"));
    public static final TagKey<EntityType<?>> SENSITIVE_TO_SMITE = TagKey.create(Registries.ENTITY_TYPE, ResourceUtil.id("minecraft", "sensitive_to_smite"));
    public static final TagKey<EntityType<?>> UNDEAD = TagKey.create(Registries.ENTITY_TYPE, ResourceUtil.id("minecraft", "undead"));
//?}

//? if 1.19.2 {
    public DataGenEntityTypeTags(DataGenerator generator, @Nullable ExistingFileHelper helper) {
        super(generator, TheAurorian.MODID, helper);
    }
//?} else {
    public DataGenEntityTypeTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, @Nullable ExistingFileHelper helper) {
        super(output, lookup, TheAurorian.MODID, helper);
    }
//?}

    @Override
//? if 1.19.2 {
    protected void addTags() {
//?} else {
    protected void addTags(HolderLookup.Provider provider) {
//?}
        // 节肢动物：幼蛛与地牢蜘蛛
        this.tag(ARTHROPOD).add(EntityRegistry.spiderling.get(), EntityRegistry.dungeon_spider.get());
        // 节肢杀手附魔的敏感实体
        this.tag(SENSITIVE_TO_BANE_OF_ARTHROPODS).add(EntityRegistry.spiderling.get(), EntityRegistry.dungeon_spider.get());
        // 亡灵杀手附魔的敏感实体
        this.tag(SENSITIVE_TO_SMITE).add(EntityRegistry.spirit.get(), EntityRegistry.undead_knight.get(), EntityRegistry.hollow.get(), EntityRegistry.disturbed_hollow.get());
        // 亡灵实体
        this.tag(UNDEAD).add(EntityRegistry.spirit.get(), EntityRegistry.undead_knight.get(), EntityRegistry.hollow.get(), EntityRegistry.disturbed_hollow.get());
    }
}
