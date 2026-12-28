package shiroroku.theaurorian.Blocks.MoonlightForge;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.19.2 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
//?} else {
import com.mojang.math.Axis;
//?}
import net.minecraft.client.Minecraft;
//? if 1.19.2 {
//?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import shiroroku.theaurorian.TheAurorian;

public class MoonlightForgeScreen extends AbstractContainerScreen<MoonlightForgeMenu> {

    private final ResourceLocation GUI = ResourceUtil.id(TheAurorian.MODID, "textures/gui/moonlight_forge.png");

    public MoonlightForgeScreen(MoonlightForgeMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
//? if 1.19.2 {
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrixStack, mouseX, mouseY);
//?} else if 1.20.1 {
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
//?} else {
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
//?}
    }

    @Override
//? if 1.19.2 {
    protected void renderBg(PoseStack pPoseStack, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShaderTexture(0, GUI);
//?} else {
    protected void renderBg(GuiGraphics graphics, float pPartialTick, int pMouseX, int pMouseY) {
//?}
        int relX = (this.width - this.imageWidth) / 2;
        int relY = (this.height - this.imageHeight) / 2;
//? if 1.19.2 {
        this.blit(pPoseStack, relX, relY, 0, 0, this.imageWidth, this.imageHeight);
//?} else {
        graphics.blit(GUI, relX, relY, 0, 0, this.imageWidth, this.imageHeight);
//?}

        float rotation = (Minecraft.getInstance().level.getGameTime() + pPartialTick) * 4 * (this.menu.isCrafting() ? 1 : 0);

        if (this.menu.isCrafting()) {
//? if 1.19.2 {
            pPoseStack.pushPose();
            pPoseStack.translate(relX + 49, relY + 31, 0);
            pPoseStack.translate(12, 12, 0);
            pPoseStack.mulPose(Vector3f.ZP.rotationDegrees(rotation));
            pPoseStack.translate(-12, -12, 0);
            this.blit(pPoseStack, 0, 0, 176, 41, 24, 24);
            pPoseStack.popPose();
//?} else {
            graphics.pose().pushPose();
            graphics.pose().translate(relX + 49, relY + 31, 0);
            graphics.pose().translate(12, 12, 0);
            graphics.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
            graphics.pose().translate(-12, -12, 0);
            graphics.blit(GUI, 0, 0, 176, 41, 24, 24);
            graphics.pose().popPose();
//?}

//? if 1.19.2 {
            pPoseStack.pushPose();
            pPoseStack.translate(relX + 107, relY + 35, 0);
            this.blit(pPoseStack, 0, 0, 176, 24, (int) (24 * this.menu.craftingProgress()), 17);
            pPoseStack.popPose();
//?} else {
            graphics.pose().pushPose();
            graphics.pose().translate(relX + 107, relY + 35, 0);
            graphics.blit(GUI, 0, 0, 176, 24, (int) (24 * this.menu.craftingProgress()), 17);
            graphics.pose().popPose();
//?}
        }

        if (!this.menu.canSeeMoon()) {
//? if 1.19.2 {
            pPoseStack.pushPose();
            pPoseStack.translate(relX + 49, relY + 31, 0);
            this.blit(pPoseStack, 0, 0, 176, 0, 24, 24);
            pPoseStack.popPose();
//?} else {
            graphics.pose().pushPose();
            graphics.pose().translate(relX + 49, relY + 31, 0);
            graphics.blit(GUI, 0, 0, 176, 0, 24, 24);
            graphics.pose().popPose();
//?}
            if (this.isHovering(49, 31, 24, 24, pMouseX, pMouseY)) {
//? if 1.19.2 {
                this.renderTooltip(pPoseStack, Component.translatable("block.theaurorian.moonlight_forge.no_moon"), pMouseX, pMouseY);
//?} else {
                graphics.renderTooltip(this.font, Component.translatable("block.theaurorian.moonlight_forge.no_moon"), pMouseX, pMouseY);
//?}
            }
        }
    }
}
