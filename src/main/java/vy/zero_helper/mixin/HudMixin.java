package vy.zero_helper.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vy.zero_helper.ZeroHelper;
import vy.zero_helper.ZeroHelperConfig;
import vy.zero_helper.dragonSimulation.LowHeightPredictor;
import vy.zero_helper.dragonSimulation.RenderElements;
import vy.zero_helper.dragonSimulation.ZeroTimingAnalyzer;

import java.util.HashMap;

@Mixin(Gui.class)
public class HudMixin {
    @Inject(method="render", at=@At("TAIL"))
    private void render(PoseStack poseStack, float f, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();

//        client.font.draw(poseStack, "Hello HUD", 10, 10, 0xFFFFFF);
//        drawLine(poseStack, 10, 30, 110, 32, 0xFFFFFF);
        poseStack.pushPose();
        poseStack.translate(0, 0, 1000);

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        ZeroHelperConfig config = ZeroHelper.zeroHelperConfig;
        // horzontal axis
        horizontalLine(poseStack, config.originX, config.originX + config.graphWidth(), config.originY + config.HAxisOffset, config.horizontalAxisColor);
        // v axis
        verticalLine(poseStack, config.originX + config.backwardsTicks*config.tickSize, config.originY, config.originY + config.graphHeight, config.verticalAxisColor);

        drawBox(poseStack, config.originX, config.originX + config.graphWidth(), config.originY, config.originY + config.graphHeight, config.frameColor);


        if (Minecraft.getInstance().level != null && ZeroHelper.zeroTimingAnalyzer.renderElements != null) {
            long ticks = Minecraft.getInstance().level.getGameTime();
            int tickRel = Math.toIntExact(ticks - ZeroHelper.zeroTimingAnalyzer.renderElements.initialTick);
            for(RenderElements.ArrowHitEvent event : ZeroHelper.zeroTimingAnalyzer.renderElements.arrowHitEvents) {
                if(event.tick > tickRel - config.backwardsTicks) {
//                    int x = Math.toIntExact(config.getVerticalAxisX() - (ticks + event.tick) * config.tickSize);
//                    GuiComponent.fill(poseStack, x, config., x+2, 110, 0x80FF8888);
                    int x = tickToPixel(event.tick - tickRel);
                    verticalLine(poseStack, x, config.originY, config.originY + config.graphHeight, config.nonBedDamageLineColor);
                    GuiComponent.fill(poseStack, x+config.thickness, config.originY, x+config.thickness + 10*config.tickSize, config.originY + config.graphHeight, config.nonBedDamageCooldownColor);
                }
            }
            RenderElements elements = ZeroHelper.zeroTimingAnalyzer.renderElements;
            for(RenderElements.Curve curve : elements.damageCurves) {
                int faintLevel = curve.getFaintLevel();
                int color = config.damageColorFaint;
                if(faintLevel == 0) color = config.damageColor;
                else if(faintLevel == 1) color = config.damageColor1Faint;
                if (curve.finalTick > tickRel - config.backwardsTicks) {
                    for(int i = 0; i<curve.finalTick - curve.initialTick; i++) {
                        int z = i + curve.initialTick - tickRel;
                        drawLine(poseStack, tickToPixel(z), damageToY(curve.values[i]), tickToPixel(z+1), damageToY(curve.values[i+1]), color);
                    }
                }
            }
            for(RenderElements.DamageEvent event : ZeroHelper.zeroTimingAnalyzer.renderElements.damageEvents) {
                if(event.tick > tickRel - config.backwardsTicks) {
                    int x = tickToPixel(event.tick - tickRel);
                    GuiComponent.fill(poseStack, x, config.originY, x+ config.thickness, config.originY + config.graphHeight, config.nonKBBedColor);
                }
            }
            for(RenderElements.KBExplosionEvent event : ZeroHelper.zeroTimingAnalyzer.renderElements.kbExplosionEvents) {
                if(event.tick > tickRel - config.backwardsTicks) {
                    int x = tickToPixel(event.tick - tickRel);
                    GuiComponent.fill(poseStack, x, config.originY, x+ config.thickness, config.originY + config.graphHeight, config.KBBedColor);
                }
            }
        }

        RenderSystem.enableTexture();
        poseStack.popPose();
    }
//    @Unique
//    private void drawLine(PoseStack matrices,
//                          float x1, float y1,
//                          float x2, float y2,
//                          int color) {
//
//        float dx = x2 - x1;
//        float dy = y2 - y1;
//
//        float length = (float)Math.sqrt(dx * dx + dy * dy);
//        float angle = (float)Math.toDegrees(Math.atan2(dy, dx));
//
//        matrices.pushPose();
//        matrices.translate(x1, y1, 0);
//
//        matrices.mulPose(Vector3f.ZP.rotationDegrees(angle));
//
//        GuiComponent.fill(matrices, 0, 0, (int)length, 2, color); // thickness = 2
//
//        matrices.popPose();
//    }
    @Unique
    private void verticalLine(PoseStack poseStack, int x, int y1, int y2, int color) {
        GuiComponent.fill(poseStack, x, y1, x+ZeroHelper.zeroHelperConfig.thickness, y2+ZeroHelper.zeroHelperConfig.thickness, color);
    }
    @Unique
    private void horizontalLine(PoseStack poseStack, int x1, int x2, int y, int color) {
        GuiComponent.fill(poseStack, x1, y, x2+ZeroHelper.zeroHelperConfig.thickness, y+ZeroHelper.zeroHelperConfig.thickness, color);
    }

    @Unique
    private void drawBox(PoseStack poseStack, int x1, int x2, int y1, int y2, int color) {

        horizontalLine(poseStack, x1, x2, y1, color);
        horizontalLine(poseStack, x1, x2, y2, color);

        verticalLine(poseStack, x1, y1, y2, color);
        verticalLine(poseStack, x2, y1, y2, color);
    }
    @Unique
    private void drawLine(PoseStack poseStack,
                          float x1, float y1,
                          float x2, float y2,
                          int color) {

        int thickness = 1;

        int steps = (int)Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps <= 0) return;

        for (int i = 0; i <= steps; i++) {
            float t = i / (float)steps;

            int x = (int)(x1 + t * (x2 - x1));
            int y = (int)(y1 + t * (y2 - y1));

            GuiComponent.fill(poseStack, x, y, x + thickness, y + thickness, color);
        }
    }
    private static int tickToPixel(int tick) {
        return ZeroHelper.zeroHelperConfig.getVerticalAxisX() + tick*ZeroHelper.zeroHelperConfig.tickSize;
    }
    private static int damageToY(float damage) {
        ZeroHelperConfig config = ZeroHelper.zeroHelperConfig;
        return Mth.floor(config.originY + config.HAxisOffset - (damage - 30)*2);
    }
}
