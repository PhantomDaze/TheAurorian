package shiroroku.theaurorian.Blocks.Scrapper;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.blaze3d.systems.RenderSystem;
//? if 1.19.2 {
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

public class ScrapperScreen extends AbstractContainerScreen<ScrapperMenu> {

    private final ResourceLocation GUI = ResourceUtil.id(TheAurorian.MODID, "textures/gui/scrapper.png");

    public ScrapperScreen(ScrapperMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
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

//? if 1.19.2 {
        pPoseStack.pushPose();
        pPoseStack.translate(relX + 69, relY + 37, 0);
        pPoseStack.translate(8, 8, 0);
        pPoseStack.mulPose(Vector3f.ZP.rotationDegrees(rotation));
        pPoseStack.translate(-8, -8, 0);
        this.blit(pPoseStack, 0, 0, 176, 55, 16, 16);
        pPoseStack.popPose();
//?} else {
        graphics.pose().pushPose();
        graphics.pose().translate(relX + 69, relY + 37, 0);
        graphics.pose().translate(8, 8, 0);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        graphics.pose().translate(-8, -8, 0);
        graphics.blit(GUI, 0, 0, 176, 55, 16, 16);
        graphics.pose().popPose();
//?}

//? if 1.19.2 {
        pPoseStack.pushPose();
        pPoseStack.translate(relX + 91, relY + 37, 0);
        pPoseStack.translate(8, 8, 0);
        pPoseStack.mulPose(Vector3f.ZP.rotationDegrees(-rotation));
        pPoseStack.translate(-8, -8, 0);
        this.blit(pPoseStack, 0, 0, 176, 55, 16, 16);
        pPoseStack.popPose();

//?} else {
        graphics.pose().pushPose();
        graphics.pose().translate(relX + 91, relY + 37, 0);
        graphics.pose().translate(8, 8, 0);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(-rotation));
        graphics.pose().translate(-8, -8, 0);
        graphics.blit(GUI, 0, 0, 176, 55, 16, 16);
        graphics.pose().popPose();
//?}

        if (this.menu.isCrafting()) {
//? if 1.19.2 {
            pPoseStack.pushPose();
            pPoseStack.translate(relX + 86, relY + 35, 0);
            this.blit(pPoseStack, 0, 0, 176, 0, 5, (int) (21 * this.menu.craftingProgress()));

            pPoseStack.popPose();
//?} else {
            graphics.pose().pushPose();
            graphics.pose().translate(relX + 86, relY + 35, 0);
            graphics.blit(GUI, 0, 0, 176, 0, 5, (int) (21 * this.menu.craftingProgress()));
            graphics.pose().popPose();
//?}
        }
//? if 1.19.2 {

//?} else {
//?}
    }
}
