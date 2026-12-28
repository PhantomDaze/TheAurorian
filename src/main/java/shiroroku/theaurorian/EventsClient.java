package shiroroku.theaurorian;
import shiroroku.theaurorian.Util.ResourceUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

//? if 1.19.2 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraftforge.client.event.TextureStitchEvent;
//?}

//? if <1.21 {
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import shiroroku.theaurorian.Blocks.SilentwoodChest.SilentwoodChestClientExt;
import shiroroku.theaurorian.Registry.FluidRegistry;
//?}

import shiroroku.theaurorian.Blocks.BossSpawner.BossSpawnerBlockRenderer;
import shiroroku.theaurorian.Blocks.Crystal.CrystalBlockRenderer;
import shiroroku.theaurorian.Blocks.MoonlightForge.MoonlightForgeBlockRenderer;
import shiroroku.theaurorian.Blocks.MoonlightForge.MoonlightForgeScreen;
import shiroroku.theaurorian.Blocks.Scrapper.ScrapperScreen;
import shiroroku.theaurorian.Blocks.SilentwoodChest.SilentwoodChestBlockRenderer;
import shiroroku.theaurorian.Items.BaseAurorianTea;
import shiroroku.theaurorian.Items.Loot.UmbraPickaxe;
import shiroroku.theaurorian.Items.Spectral.SpectralArmorLayer;
import shiroroku.theaurorian.Particles.AurorianSlimeParticle;
import shiroroku.theaurorian.Particles.WeepingWillowDripParticle;
import shiroroku.theaurorian.Renderers.AurorianDimensionSpecialEffects;
import shiroroku.theaurorian.Registry.BlockEntityRegistry;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.Registry.ItemRegistry;
import shiroroku.theaurorian.Registry.MenuRegistry;
import shiroroku.theaurorian.Registry.ParticleRegistry;

import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

//? if <1.21 {
@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?} else {
@EventBusSubscriber(modid = TheAurorian.MODID, value = Dist.CLIENT)
//?}
public class EventsClient {

    @SubscribeEvent
    public static void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
//? if 1.19.2 {
            // Render layers: set via model JSON "render_type" (see DataGenBlocks)
            registerRenderLayers();
//?} else {
            // RENDER LAYERS (translucent glass / cutout torches & ladder)
            registerRenderLayers();
//?}

            // ITEM PROPERTIES
            ItemRegistry.ITEMS_GEN_SHIELD.getEntries().stream().map(Supplier::get).forEach((shield) -> ItemProperties.register(shield, ResourceUtil.parse("blocking"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F));
            ItemProperties.register(ItemRegistry.crystalline_sword.get(), ResourceUtil.parse("charge"), (stack, level, entity, i) -> entity == null || entity.getUseItem() != stack ? 0.0F : (float) (useTicks(stack, entity) - entity.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(ItemRegistry.crystalline_sword.get(), ResourceUtil.parse("charging"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(ItemRegistry.silentwood_bow.get(), ResourceUtil.parse("pull"), (stack, level, entity, i) -> entity == null || entity.getUseItem() != stack ? 0.0F : (float) (useTicks(stack, entity) - entity.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(ItemRegistry.silentwood_bow.get(), ResourceUtil.parse("pulling"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(ItemRegistry.keepers_bow.get(), ResourceUtil.parse("pull"), (stack, level, entity, i) -> entity == null || entity.getUseItem() != stack ? 0.0F : (float) (useTicks(stack, entity) - entity.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(ItemRegistry.keepers_bow.get(), ResourceUtil.parse("pulling"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);

//? if <1.21 {
            // MENU SCREENS
            MenuScreens.register(MenuRegistry.moonlight_forge.get(), MoonlightForgeScreen::new);
            MenuScreens.register(MenuRegistry.scrapper.get(), ScrapperScreen::new);
//?}

            // BLOCK ENTITY RENDERERS
            BlockEntityRenderers.register(BlockEntityRegistry.boss_spawner.get(), BossSpawnerBlockRenderer::new);
            BlockEntityRenderers.register(BlockEntityRegistry.crystal.get(), CrystalBlockRenderer::new);
            BlockEntityRenderers.register(BlockEntityRegistry.moonlight_forge.get(), MoonlightForgeBlockRenderer::new);
//? if 1.20.1 {
            BlockEntityRenderers.register(BlockEntityRegistry.moonlight_forge.get(), MoonlightForgeBlockRenderer::new);
//?}
            BlockEntityRenderers.register(BlockEntityRegistry.silentwood_chest.get(), SilentwoodChestBlockRenderer::new);
        });
    }

//? if >=1.21 {
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(MenuRegistry.moonlight_forge.get(), MoonlightForgeScreen::new);
        event.register(MenuRegistry.scrapper.get(), ScrapperScreen::new);
    }
//?}

    // Entity renderers / layer definitions: EntityClientRegistry (Dist.CLIENT)

    /**
     * Adds the translucent spectral armor layer to every player renderer skin.
     */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                EntityModelSet models = event.getEntityModels();
                renderer.addLayer(new SpectralArmorLayer<>(renderer,
                        new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                        new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR))));
            }
        }
    }

    /**
     * Adds flashing to the crystalline sword when fully charged
     */
    @SubscribeEvent
    public static void onItemColorHandler(RegisterColorHandlersEvent.Item event) {
        // Crystalline sword glow when charged
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0) {
                float max = getChargeProgress(stack, Minecraft.getInstance().player);
                if (max <= 0.8) {
                    return defaultTint();
                }
                float wave = (float) (Math.sin(((double) System.currentTimeMillis()) / 200));
                float charge = Math.min(Math.max(0.15f * wave + 0.85f, 0), 1);
                return glowTint(charge);
            }
            return defaultTint();
        }, ItemRegistry.crystalline_sword.get());
        // Tea color modifier
        event.register((stack, tintIndex) -> tintIndex == 1 ? teaTint(((BaseAurorianTea) stack.getItem()).color) : defaultTint(), ItemRegistry.ITEMS_GEN_TEA.getEntries().stream().map(Supplier::get).toArray(ItemLike[]::new));
    }

    /**
     * Adds block icon to the umbra pickaxe item
     */
    @SubscribeEvent
    public static void onRegisterItemDecorations(RegisterItemDecorationsEvent event) {
//? if 1.19.2 {
        event.register(ItemRegistry.umbra_pickaxe.get(), (font, stack, xOffset, yOffset, blitOffset) -> {
//?} else {
        event.register(ItemRegistry.umbra_pickaxe.get(), (graphics, font, stack, xOffset, yOffset) -> {
//?}
            Block selectedBlock = UmbraPickaxe.getSelectedBlock(stack);
            if (selectedBlock == null) {
                return false;
            }
//? if 1.19.2 {
            PoseStack poseStack = RenderSystem.getModelViewStack();
            poseStack.pushPose();
            poseStack.scale(0.5f, 0.5f, 1);
            poseStack.translate(xOffset, yOffset + 8, 0);
            Minecraft.getInstance().getItemRenderer().renderGuiItem(new ItemStack(selectedBlock), xOffset, yOffset);
            poseStack.popPose();
            RenderSystem.applyModelViewMatrix();
//?} else {
            graphics.pose().pushPose();
            graphics.pose().scale(0.5f, 0.5f, 1);
            graphics.pose().translate(xOffset, yOffset + 8, 0);
            graphics.renderItem(new ItemStack(selectedBlock), xOffset, yOffset);
            graphics.pose().popPose();
//?}
            return true;
        });
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
//? if 1.19.2 {
        event.register(ParticleRegistry.WEEPING_WILLOW_DRIP.get(), WeepingWillowDripParticle.Provider::new);
        event.register(ParticleRegistry.AURORIAN_SLIME.get(), AurorianSlimeParticle.Provider::new);
//?} else {
        event.registerSpriteSet(ParticleRegistry.WEEPING_WILLOW_DRIP.get(), WeepingWillowDripParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.AURORIAN_SLIME.get(), AurorianSlimeParticle.Provider::new);
//?}
    }

//? if 1.19.2 {
    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
            return;
        }
        event.addSprite(MoonlightForgeBlockRenderer.RING_OVERLAY);
        event.addSprite(SilentwoodChestBlockRenderer.DOUBLE_LEFT);
        event.addSprite(SilentwoodChestBlockRenderer.DOUBLE_RIGHT);
        event.addSprite(SilentwoodChestBlockRenderer.NORMAL);
    }
//?}

    /**
     * 1.12 WorldProvider lighting/sky → Minecraft DimensionSpecialEffects.
     * Must match {@code effects} in dimension_type JSON.
     */
    @SubscribeEvent
    public static void onRegisterDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ResourceUtil.id(TheAurorian.MODID, "the_aurorian"),
                new AurorianDimensionSpecialEffects());
    }

//? if >=1.21 {
    private static IClientFluidTypeExtensions fluidExtensions(String name) {
        return new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceUtil.id(TheAurorian.MODID, "block/molten_" + name);
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceUtil.id(TheAurorian.MODID, "block/molten_" + name + "_flow");
            }
        };
    }

    /**
     * Replaces removed Item#initializeClient. Silentwood chest item uses BEWLR.
     * FluidType#initializeClient is also deprecated for removal, so the molten metal
     * still/flowing sprites are registered here as well.
     */
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(SilentwoodChestClientExt.INSTANCE, BlockRegistry.silentwood_chest.get().asItem());
        event.registerFluidType(fluidExtensions("cerulean"), FluidRegistry.molten_cerulean_type.get());
        event.registerFluidType(fluidExtensions("moonstone"), FluidRegistry.molten_moonstone_type.get());
        event.registerFluidType(fluidExtensions("aurorian_steel"), FluidRegistry.molten_aurorian_steel_type.get());
    }
//?}

    private record RenderLayerEntry(Supplier<Block> block, Supplier<RenderType> type) {
    }

    /**
     * 按版本注册方块渲染层，保持与原先相同的注册顺序与延迟求值。
     */
    private static void registerRenderLayers() {
        for (RenderLayerEntry entry : renderLayerEntries()) {
            ItemBlockRenderTypes.setRenderLayer(entry.block().get(), entry.type().get());
        }
    }

    private static List<RenderLayerEntry> renderLayerEntries() {
//? if 1.19.2 {
        return List.of(
                new RenderLayerEntry(BlockRegistry.silentwood_wall_torch, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.moon_wall_torch, RenderType::cutout));
//?} else {
        return List.of(
                new RenderLayerEntry(BlockRegistry.aurorian_glass, RenderType::translucent),
                new RenderLayerEntry(BlockRegistry.moon_glass, RenderType::translucent),
                new RenderLayerEntry(BlockRegistry.aurorian_glass_pane, RenderType::translucent),
                new RenderLayerEntry(BlockRegistry.moon_glass_pane, RenderType::translucent),
                new RenderLayerEntry(BlockRegistry.silentwood_torch, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.moon_torch, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.silentwood_wall_torch, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.moon_wall_torch, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.silentwood_ladder, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.aurorian_tallgrass_light, RenderType::cutout),
                new RenderLayerEntry(BlockRegistry.urn, RenderType::cutout));
//?}
    }

    private static int useTicks(ItemStack stack, LivingEntity entity) {
//? if >=1.21 {
        return stack.getUseDuration(entity);
//?} else {
        return stack.getUseDuration();
//?}
    }

    private static float getChargeProgress(ItemStack stack, LivingEntity user) {
//? if >=1.21 {
        if (user == null || user.getUseItem() != stack) {
//?} else {
        if (user.getUseItem() != stack) {
//?}
            return 0.0F;
        }
        return (float) (useTicks(stack, user) - user.getUseItemRemainingTicks()) / 20.0F;
    }

    private static int defaultTint() {
//? if >=1.21 {
        // 1.21 item colors are ARGB; 0x00FFFFFF (old "white") is fully transparent.
        return 0xFFFFFFFF;
//?} else {
        return 16777215;
//?}
    }

    private static int glowTint(float charge) {
//? if >=1.21 {
        int c = Math.round(charge * 255.0F);
        return 0xFF000000 | (c << 16) | (c << 8) | c;
//?} else {
        return new Color(charge, charge, charge, 1f).getRGB();
//?}
    }

    private static int teaTint(int color) {
//? if >=1.21 {
        return 0xFF000000 | (color & 0x00FFFFFF);
//?} else {
        return color;
//?}
    }
}
