package shiroroku.theaurorian.Mixin.Client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
//? if 1.19.2 {
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
//?} else {
import com.mojang.math.Axis;
import org.joml.Matrix4f;
//?}
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import shiroroku.theaurorian.Config.ClientConfig;
import shiroroku.theaurorian.Renderers.AuroraRenderer;
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.Util.ModUtil;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Shadow
    private ClientLevel level;

    @Shadow
    private int ticks;

    @Final
    @Shadow
    private Minecraft minecraft;

    @Shadow
    private VertexBuffer skyBuffer;

    @Shadow
    private VertexBuffer starBuffer;

    @Shadow
    private VertexBuffer darkBuffer;

    @Final
    @Shadow
    private static ResourceLocation MOON_LOCATION;

    @Shadow
    private boolean doesMobEffectBlockSky(Camera camera) {
        return false;
    }

    /**
     * Replaces vanilla sky rendering in the Aurorian dimension.
     * 1.21 uses (frustumMatrix, projectionMatrix) instead of a PoseStack argument;
     * a PoseStack is built from the frustum matrix to keep the shared render code.
     */
    @Inject(at = @At("HEAD"), method = "renderSky", cancellable = true)
//? if <1.21 {
    public void renderSky(PoseStack pPoseStack, Matrix4f pProjectionMatrix, float pPartialTick, Camera pCamera, boolean pFog, Runnable pSkyFogSetup, CallbackInfo ci) {
        PoseStack poseStack = pPoseStack;
        Matrix4f projectionMatrix = pProjectionMatrix;
        float partialTick = pPartialTick;
        Camera camera = pCamera;
        boolean isFoggy = pFog;
        Runnable skyFogSetup = pSkyFogSetup;
//?} else {
    public void renderSky(Matrix4f pFrustumMatrix, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean isFoggy, Runnable skyFogSetup, CallbackInfo ci) {
//?}
        if (level.dimension() != TheAurorian.the_aurorian) {
            return; // Only override aurorian sky renderer
        }
        skyFogSetup.run();
        if (!isFoggy) {
            FogType fogtype = camera.getFluidInCamera();
            if (fogtype != FogType.POWDER_SNOW && fogtype != FogType.LAVA && !this.doesMobEffectBlockSky(camera)) {
//? if <1.21 {
                BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
//?} else {
                // 1.21 signature: frustumMatrix, projectionMatrix (no PoseStack arg).
                // Build a PoseStack from the frustum matrix like vanilla.
                PoseStack poseStack = new PoseStack();
                poseStack.mulPose(pFrustumMatrix);
                Tesselator tesselator = Tesselator.getInstance();
//?}
                disableTexture();
                FogRenderer.levelFogColor();
                RenderSystem.depthMask(false);
                Vec3 skyColor = this.level.getSkyColor(this.minecraft.gameRenderer.getMainCamera().getPosition(), partialTick);
                RenderSystem.setShaderColor((float) skyColor.x, (float) skyColor.y, (float) skyColor.z, 1.0F);
                ShaderInstance shaderinstance = RenderSystem.getShader();

                this.skyBuffer.bind();
                this.skyBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shaderinstance);
                VertexBuffer.unbind();
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                float[] sunriseColor = this.level.effects().getSunriseColor(this.level.getTimeOfDay(partialTick), partialTick);
                if (sunriseColor != null) {
                    RenderSystem.setShader(GameRenderer::getPositionColorShader);
                    disableTexture();
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    poseStack.pushPose();
                    rotateX(poseStack, 90.0F);
                    rotateZ(poseStack, Mth.sin(this.level.getSunAngle(partialTick)) < 0.0F ? 180.0F : 0.0F);
                    rotateZ(poseStack, 90.0F);
                    Matrix4f matrix4f = poseStack.last().pose();
//? if <1.21 {
                    bufferbuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
//?} else {
                    BufferBuilder bufferbuilder = tesselator.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
//?}
                    emitColoredVertex(bufferbuilder, matrix4f, 0.0F, 100.0F, 0.0F, sunriseColor[0], sunriseColor[1], sunriseColor[2], sunriseColor[3]);
                    for (int j = 0; j <= 16; ++j) {
                        float f7 = (float) j * ((float) Math.PI * 2F) / 16.0F;
                        float f8 = Mth.sin(f7);
                        float f9 = Mth.cos(f7);
                        emitColoredVertex(bufferbuilder, matrix4f, f8 * 120.0F, f9 * 120.0F, -f9 * 40.0F * sunriseColor[3], sunriseColor[0], sunriseColor[1], sunriseColor[2], 0.0F);
                    }
                    drawBuffer(bufferbuilder);
                    poseStack.popPose();
                }

                enableTexture();
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                poseStack.pushPose();
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                float skyRotationSpeed = (this.level.getGameTime() + partialTick) * 0.02f;
                rotateY(poseStack, skyRotationSpeed);
                rotateX(poseStack, 140 + ModUtil.wave(skyRotationSpeed, 0.05f, 60));
                Matrix4f matrix4f1 = poseStack.last().pose();
                float moonSize = 40.0F;
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderTexture(0, MOON_LOCATION);
                int moonPhase = this.level.getMoonPhase();
                int l = moonPhase % 4;
                int i1 = moonPhase / 4 % 2;
                float u1 = (float) (l) / 4.0F;
                float v1 = (float) (i1) / 2.0F;
                float u2 = (float) (l + 1) / 4.0F;
                float v2 = (float) (i1 + 1) / 2.0F;
//? if <1.21 {
                bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
//?} else {
                BufferBuilder bufferbuilder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
//?}
                emitTexturedVertex(bufferbuilder, matrix4f1, -moonSize, -100.0F, moonSize, u2, v2);
                emitTexturedVertex(bufferbuilder, matrix4f1, moonSize, -100.0F, moonSize, u1, v2);
                emitTexturedVertex(bufferbuilder, matrix4f1, moonSize, -100.0F, -moonSize, u1, v1);
                emitTexturedVertex(bufferbuilder, matrix4f1, -moonSize, -100.0F, -moonSize, u2, v1);
                drawBuffer(bufferbuilder);
                disableTexture();

                float starBrightness = this.level.getStarBrightness(partialTick);
                RenderSystem.setShaderColor(starBrightness, starBrightness, starBrightness, starBrightness);
                FogRenderer.setupNoFog();
                this.starBuffer.bind();
                this.starBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, GameRenderer.getPositionShader());
                VertexBuffer.unbind();
                skyFogSetup.run();

                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.disableBlend();
                poseStack.popPose();

                if (ClientConfig.enable_auroras.get()) {
                    AuroraRenderer.renderSky(level, poseStack, projectionMatrix, partialTick);
                }

//? if 1.19.2 {
                disableTexture();
//?}
                renderVoidDisc(poseStack, projectionMatrix, shaderinstance, partialTick);
//? if 1.19.2 {
                RenderSystem.setShaderColor((float) skyColor.x * 0.2F + 0.04F, (float) skyColor.y * 0.2F + 0.04F, (float) skyColor.z * 0.6F + 0.1F, 1.0F);
                enableTexture();
                RenderSystem.depthMask(true);
//?}
            }
        }

//? if >=1.20.1 {
        resetSkyGlState();
//?}
        ci.cancel(); // Dont render vanilla sky after
    }

    /**
     * 1.19.2 的纹理开关调用在 1.20+ 已移除，封装为按版本的适配器。
     */
    private static void disableTexture() {
//? if 1.19.2 {
        RenderSystem.disableTexture();
//?}
    }

    private static void enableTexture() {
//? if 1.19.2 {
        RenderSystem.enableTexture();
//?}
    }

    private static void rotateX(PoseStack poseStack, float degrees) {
//? if 1.19.2 {
        poseStack.mulPose(Vector3f.XP.rotationDegrees(degrees));
//?} else {
        poseStack.mulPose(Axis.XP.rotationDegrees(degrees));
//?}
    }

    private static void rotateY(PoseStack poseStack, float degrees) {
//? if 1.19.2 {
        poseStack.mulPose(Vector3f.YP.rotationDegrees(degrees));
//?} else {
        poseStack.mulPose(Axis.YP.rotationDegrees(degrees));
//?}
    }

    private static void rotateZ(PoseStack poseStack, float degrees) {
//? if 1.19.2 {
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(degrees));
//?} else {
        poseStack.mulPose(Axis.ZP.rotationDegrees(degrees));
//?}
    }

    private static void emitColoredVertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
//? if <1.21 {
        buffer.vertex(matrix, x, y, z).color(r, g, b, a).endVertex();
//?} else {
        buffer.addVertex(matrix, x, y, z).setColor(r, g, b, a);
//?}
    }

    private static void emitTexturedVertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z, float u, float v) {
//? if <1.21 {
        buffer.vertex(matrix, x, y, z).uv(u, v).endVertex();
//?} else {
        buffer.addVertex(matrix, x, y, z).setUv(u, v);
//?}
    }

    private static void drawBuffer(BufferBuilder buffer) {
//? if <1.21 {
        BufferUploader.drawWithShader(buffer.end());
//?} else {
        BufferUploader.drawWithShader(buffer.buildOrThrow());
//?}
    }

    /**
     * 绘制地平线以下的虚空圆盘；1.21 起玩家为空时跳过该绘制与着色。
     */
    private void renderVoidDisc(PoseStack poseStack, Matrix4f projectionMatrix, ShaderInstance shaderinstance, float partialTick) {
//? if >=1.21 {
        if (this.minecraft.player == null) {
            return;
        }
//?}
        RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
        double d0 = this.minecraft.player.getEyePosition(partialTick).y - this.level.getLevelData().getHorizonHeight(this.level);
        if (d0 < 0.0D) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 12.0D, 0.0D);
            this.darkBuffer.bind();
            this.darkBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shaderinstance);
            VertexBuffer.unbind();
            poseStack.popPose();
        }
    }

    /**
     * 1.19.2 在绘制分支内部恢复状态；1.20+ 在取消原版天空渲染后统一恢复。
     */
    private static void resetSkyGlState() {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
//? if 1.20.1 {
        RenderSystem.disableBlend();
//?}
        RenderSystem.depthMask(true);
    }
}
