package shiroroku.theaurorian.Registry;
import shiroroku.theaurorian.Util.ResourceUtil;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
//? if 1.19.2 {
import net.minecraft.world.entity.EquipmentSlot;
//?}
//? if <1.21 {
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.Tags;
//?} else {
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
//?}
import shiroroku.theaurorian.TheAurorian;

import java.util.function.Supplier;

public class MaterialTiers {

    /**
     * 工具等级共享数据：挖掘等级、耐久、挖掘速度、攻击伤害加成、附魔值、
     * 错误掉落方块标签与修复材料。
     */
    private record TierData(int level, int uses, float speed, float attackDamageBonus, int enchantmentValue,
                            TagKey<Block> tag, Supplier<Ingredient> repairIngredient) {
    }

//? if <1.21 {
    private static ForgeTier buildTier(TierData pData) {
        return new ForgeTier(pData.level(), pData.uses(), pData.speed(), pData.attackDamageBonus(), pData.enchantmentValue(), pData.tag(), pData.repairIngredient());
    }
//?} else {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, TheAurorian.MODID);

    private static SimpleTier buildTier(TierData pData) {
        return new SimpleTier(pData.tag(), pData.uses(), pData.speed(), pData.attackDamageBonus(), pData.enchantmentValue(), pData.repairIngredient());
    }
//?}

    private static final TierData AURORIANITE_TIER = new TierData(3, 500, 8f, 3f, 20, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(ItemRegistry.aurorianite_ingot.get()));
    private static final TierData AURORIAN_STEEL_TIER = new TierData(3, 1500, 8.5f, 3.5f, 10, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(ItemRegistry.aurorian_steel_ingot.get()));
    private static final TierData AURORIAN_STONE_TIER = new TierData(1, 131, 4.5f, 1.5f, 14, BlockTags.NEEDS_STONE_TOOL, () -> Ingredient.of(BlockRegistry.aurorian_cobblestone.get()));
    private static final TierData CERULEAN_TIER = new TierData(2, 150, 7, 2.5f, 20, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(ItemRegistry.cerulean_ingot.get()));
    private static final TierData CRYSTALLINE_TIER = new TierData(3, 500, 8f, 3f, 20, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(ItemRegistry.crystalline_ingot.get()));
    private static final TierData MOONSTONE_TIER = new TierData(2, 300, 7, 2.5f, 14, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(ItemRegistry.moonstone_ingot.get()));
    private static final TierData MOON_SHIELD_TIER = new TierData(2, 512, 7, 2.5f, 14, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(ItemRegistry.moonstone_ingot.get()));
    private static final TierData SILENTWOOD_TIER = new TierData(0, 59, 3, 0, 20, Tags.Blocks.NEEDS_WOOD_TOOL, () -> Ingredient.of(BlockRegistry.silentwood_planks.get()));
    private static final TierData UMBRA_TIER = new TierData(3, 500, 8f, 3f, 20, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(ItemRegistry.umbra_ingot.get()));

//? if <1.21 {
    public static final ForgeTier AURORIANITE = buildTier(AURORIANITE_TIER);
    public static final ForgeTier AURORIAN_STEEL = buildTier(AURORIAN_STEEL_TIER);
    public static final ForgeTier AURORIAN_STONE = buildTier(AURORIAN_STONE_TIER);
    public static final ForgeTier CERULEAN = buildTier(CERULEAN_TIER);
    public static final ForgeTier CRYSTALLINE = buildTier(CRYSTALLINE_TIER);
    public static final ForgeTier MOONSTONE = buildTier(MOONSTONE_TIER);
    public static final ForgeTier MOON_SHIELD = buildTier(MOON_SHIELD_TIER);
    public static final ForgeTier SILENTWOOD = buildTier(SILENTWOOD_TIER);
    public static final ForgeTier UMBRA = buildTier(UMBRA_TIER);

    public static final ArmorMaterial AURORIAN_STEEL_ARMOR = armorBuilder(AURORIAN_STEEL, "aurorian_steel", 33, new int[]{4, 7, 8, 4}, SoundEvents.ARMOR_EQUIP_NETHERITE, 1.0F, 0.1F);
    public static final ArmorMaterial CERULEAN_ARMOR = armorBuilder(CERULEAN, "cerulean", 20, new int[]{3, 6, 5, 3}, SoundEvents.ARMOR_EQUIP_DIAMOND, 1.0F, 0.0F);
    public static final ArmorMaterial KNIGHT_ARMOR = armorBuilder("knight", 20, new int[]{3, 6, 5, 3}, 5, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, () -> Ingredient.EMPTY);
    public static final ArmorMaterial SPECTRAL_ARMOR = armorBuilder("spectral", 20, new int[]{4, 6, 6, 4}, 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.of(ItemRegistry.spectral_silk.get()));
    public static final ArmorMaterial SLIME_ARMOR = armorBuilder("aurorian_slime", 120, new int[]{1, 2, 3, 1}, 20, SoundEvents.SLIME_SQUISH, 0.0F, 0.0F, () -> Ingredient.of(ItemRegistry.aurorian_slime_ball.get()));
    public static final ArmorMaterial SPIKED_ARMOR = armorBuilder("spiked", 65, new int[]{3, 6, 5, 3}, 15, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F, () -> Ingredient.of(ItemRegistry.umbra_ingot.get()));
    public static final ArmorMaterial UMBRA_ARMOR = armorBuilder(UMBRA, "umbra", 20, new int[]{4, 6, 6, 4}, SoundEvents.ARMOR_EQUIP_DIAMOND, 0.0F, 0.2F);

    // order: BOOTS, LEGGINGS, CHESTPLATE, HELMET (ArmorItem.Type ordinal)
    private static final int[] ARMOR_BASE_DURABILITIES = new int[]{13, 15, 16, 11};

    private static ArmorMaterial armorBuilder(ForgeTier pTier, String pName, int pDurabilityMultiplier, int[] pSlotProtections, SoundEvent pSound, float pToughness, float pKnockbackResistance) {
        return armorBuilder(pName, pDurabilityMultiplier, pSlotProtections, pTier.getEnchantmentValue(), pSound, pToughness, pKnockbackResistance, pTier::getRepairIngredient);
    }

    private static ArmorMaterial armorBuilder(String pName, int pDurabilityMultiplier, int[] pSlotProtections, int pEnchantmentValue, SoundEvent pSound, float pToughness, float pKnockbackResistance, Supplier<Ingredient> pRepairIngredient) {
        // pSlotProtections is boots,legs,chest,helmet matching EquipmentSlot indices 0-3 historically
        // ArmorItem.Type: HELMET=0, CHESTPLATE=1, LEGGINGS=2, BOOTS=3 for getDurability / defense arrays in vanilla
        // Our array is [boots, legs, chest, helmet] = EquipmentSlot index order
        return new ArmorMaterial() {
//? if 1.19.2 {
            @Override
            public int getDurabilityForSlot(EquipmentSlot pSlot) {
                return ARMOR_BASE_DURABILITIES[pSlot.getIndex()] * pDurabilityMultiplier;
            }

            @Override
            public int getDefenseForSlot(EquipmentSlot pSlot) {
                return pSlotProtections[pSlot.getIndex()];
            }
//?} else if 1.20.1 {
            private int index(ArmorItem.Type type) {
                return switch (type) {
                    case BOOTS -> 0;
                    case LEGGINGS -> 1;
                    case CHESTPLATE -> 2;
                    case HELMET -> 3;
                };
            }

            @Override
            public int getDurabilityForType(ArmorItem.Type type) {
                return ARMOR_BASE_DURABILITIES[index(type)] * pDurabilityMultiplier;
            }

            @Override
            public int getDefenseForType(ArmorItem.Type type) {
                return pSlotProtections[index(type)];
            }
//?}

            @Override
            public int getEnchantmentValue() {
                return pEnchantmentValue;
            }

            @Override
            public SoundEvent getEquipSound() {
                return pSound;
            }

            @Override
            public Ingredient getRepairIngredient() {
                return pRepairIngredient.get();
            }

            @Override
            public String getName() {
                return TheAurorian.MODID + ":" + pName;
            }

            @Override
            public float getToughness() {
                return pToughness;
            }

            @Override
            public float getKnockbackResistance() {
                return pKnockbackResistance;
            }
        };
    }
//?} else {
    public static final SimpleTier AURORIANITE = buildTier(AURORIANITE_TIER);
    public static final SimpleTier AURORIAN_STEEL = buildTier(AURORIAN_STEEL_TIER);
    public static final SimpleTier AURORIAN_STONE = buildTier(AURORIAN_STONE_TIER);
    public static final SimpleTier CERULEAN = buildTier(CERULEAN_TIER);
    public static final SimpleTier CRYSTALLINE = buildTier(CRYSTALLINE_TIER);
    public static final SimpleTier MOONSTONE = buildTier(MOONSTONE_TIER);
    public static final SimpleTier MOON_SHIELD = buildTier(MOON_SHIELD_TIER);
    public static final SimpleTier SILENTWOOD = buildTier(SILENTWOOD_TIER);
    public static final SimpleTier UMBRA = buildTier(UMBRA_TIER);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AURORIAN_STEEL_ARMOR = ARMOR_MATERIALS.register("aurorian_steel", () -> makeArmorMaterial("aurorian_steel", new int[]{4, 7, 8, 4}, 10, SoundEvents.ARMOR_EQUIP_NETHERITE, 1.0F, 0.1F, () -> Ingredient.of(ItemRegistry.aurorian_steel_ingot.get())));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CERULEAN_ARMOR = ARMOR_MATERIALS.register("cerulean", () -> makeArmorMaterial("cerulean", new int[]{3, 6, 5, 3}, 20, SoundEvents.ARMOR_EQUIP_DIAMOND, 1.0F, 0.0F, () -> Ingredient.of(ItemRegistry.cerulean_ingot.get())));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> KNIGHT_ARMOR = ARMOR_MATERIALS.register("knight", () -> makeArmorMaterial("knight", new int[]{3, 6, 5, 3}, 5, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, () -> Ingredient.EMPTY));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPECTRAL_ARMOR = ARMOR_MATERIALS.register("spectral", () -> makeArmorMaterial("spectral", new int[]{4, 6, 6, 4}, 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.of(ItemRegistry.spectral_silk.get())));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SLIME_ARMOR = ARMOR_MATERIALS.register("aurorian_slime", () -> makeArmorMaterial("aurorian_slime", new int[]{1, 2, 3, 1}, 20, Holder.direct(SoundEvents.SLIME_SQUISH), 0.0F, 0.0F, () -> Ingredient.of(ItemRegistry.aurorian_slime_ball.get())));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPIKED_ARMOR = ARMOR_MATERIALS.register("spiked", () -> makeArmorMaterial("spiked", new int[]{3, 6, 5, 3}, 15, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F, () -> Ingredient.of(ItemRegistry.umbra_ingot.get())));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> UMBRA_ARMOR = ARMOR_MATERIALS.register("umbra", () -> makeArmorMaterial("umbra", new int[]{4, 6, 6, 4}, 20, SoundEvents.ARMOR_EQUIP_DIAMOND, 0.0F, 0.2F, () -> Ingredient.of(ItemRegistry.umbra_ingot.get())));

    // Durability multipliers (for reference when setting item durability)
    public static final int AURORIAN_STEEL_ARMOR_DURABILITY = 33;
    public static final int CERULEAN_ARMOR_DURABILITY = 20;
    public static final int KNIGHT_ARMOR_DURABILITY = 20;
    public static final int SPECTRAL_ARMOR_DURABILITY = 20;
    public static final int SLIME_ARMOR_DURABILITY = 120;
    public static final int SPIKED_ARMOR_DURABILITY = 65;
    public static final int UMBRA_ARMOR_DURABILITY = 20;

    private static ArmorMaterial makeArmorMaterial(String pName, int[] pSlotProtections, int pEnchantmentValue, Holder<SoundEvent> pSound, float pToughness, float pKnockbackResistance, Supplier<Ingredient> pRepairIngredient) {
        // pSlotProtections order: boots, legs, chest, helmet (matching historical)
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, pSlotProtections[0]);
        defense.put(ArmorItem.Type.LEGGINGS, pSlotProtections[1]);
        defense.put(ArmorItem.Type.CHESTPLATE, pSlotProtections[2]);
        defense.put(ArmorItem.Type.HELMET, pSlotProtections[3]);

        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(ResourceUtil.id(TheAurorian.MODID, pName)));

        return new ArmorMaterial(defense, pEnchantmentValue, pSound, pRepairIngredient, layers, pToughness, pKnockbackResistance);
    }
//?}
}
