package shiroroku.theaurorian.Items;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if <1.21 {
import com.google.common.collect.HashMultimap;
//?} else {
import com.google.common.collect.LinkedHashMultimap;
//?}
import com.google.common.collect.Multimap;
//? if <1.21 {
//?} else {
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
//? if <1.21 {
//?} else {
import shiroroku.theaurorian.TheAurorian;
//?}
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.ArrayList;
import java.util.List;
//? if <1.21 {
import java.util.UUID;
//?} else {
//?}

public class BaseAurorianCurio extends BaseAurorianItem implements ICurioItem {

//? if <1.21 {
    private List<SimpleAttibuteModifier> modifiers = new ArrayList<>();
//?} else {
    private final List<SimpleAttibuteModifier> modifiers = new ArrayList<>();
//?}

//? if <1.21 {
    public BaseAurorianCurio(Properties pProperties, Attribute attribute, AttributeModifier.Operation operation, double amt) {
        super(pProperties.stacksTo(1));
//?} else {
    public BaseAurorianCurio(Properties properties, Holder<Attribute> attribute, AttributeModifier.Operation operation, double amt) {
        super(properties.stacksTo(1));
//?}
        modifiers.add(new SimpleAttibuteModifier(attribute, operation, amt));
    }

//? if <1.21 {
    public BaseAurorianCurio(Properties pProperties, List<SimpleAttibuteModifier> modifiers) {
        super(pProperties.stacksTo(1));
        this.modifiers = modifiers;
//?} else {
    public BaseAurorianCurio(Properties properties, List<SimpleAttibuteModifier> modifiers) {
        super(properties.stacksTo(1));
        this.modifiers.addAll(modifiers);
//?}
    }

    @Override
//? if <1.21 {
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
        modifiers.forEach(mod -> map.put(mod.attribute, mod.modifier));
//?} else {
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> map = LinkedHashMultimap.create();
        for (SimpleAttibuteModifier mod : modifiers) {
            map.put(mod.attribute, mod.modifier(id));
        }
//?}
        return map;
    }

    public static class SimpleAttibuteModifier {
//? if <1.21 {
        private final Attribute attribute;
        private final AttributeModifier modifier;
//?} else {
        private final Holder<Attribute> attribute;
        private final AttributeModifier.Operation operation;
        private final double amount;
//?}

//? if <1.21 {
        public SimpleAttibuteModifier(Attribute attribute, AttributeModifier.Operation operation, double amt) {
//?} else {
        public SimpleAttibuteModifier(Holder<Attribute> attribute, AttributeModifier.Operation operation, double amount) {
//?}
            this.attribute = attribute;
//? if <1.21 {
            modifier = new AttributeModifier(UUID.nameUUIDFromBytes(this.toString().getBytes()), "Aurorian Curio", amt, operation);
//?} else {
            this.operation = operation;
            this.amount = amount;
        }

        private AttributeModifier modifier(ResourceLocation baseId) {
            ResourceLocation id = ResourceUtil.id(TheAurorian.MODID, "curio/" + baseId.getPath());
            return new AttributeModifier(id, amount, operation);
//?}
        }
    }
}
