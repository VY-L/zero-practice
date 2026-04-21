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
import vy.zero_helper.dragonSimulation.LowHeightPredictor;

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

        drawLine(poseStack, 10, 10, 210, 10, 0xFFFFFFFF);
        drawLine(poseStack, 10, 10, 10, 110, 0xFFFFFFFF);
        drawLine(poseStack, 210, 110, 210, 10, 0xFFFFFFFF);
        drawLine(poseStack, 210, 110, 10, 110, 0xFFFFFFFF);

        drawLine(poseStack, 130, 110, 130, 10, 0xFFFFFFFF);
        drawLine(poseStack, 210, 60, 10, 60, 0xFFFFFFFF);
        if (Minecraft.getInstance().level != null) {
            long ticks = Minecraft.getInstance().level.getGameTime();
//            if (ZeroHelper.lowHeightPredictor != null){
//                long tick  = Minecraft.getInstance().level.getGameTime();
////                if (!ZeroHelper.lowHeightPredictor.bedGone)
////                    ZeroHelper.lowHeightPredictor.predictUpTo(tick + 40);
////                HashMap<Long, Float> heights = ZeroHelper.lowHeightPredictor.heights;
//                HashMap<Long, Float> heights = new HashMap<>(ZeroHelper.lowHeightPredictor.heights);
//                int lastUsefulTick = -60;
//                float lastHeight = 10000;
//                for(int i = -60; i <= 40; i++) {
//                    long ctick = tick + i;
//                    if (heights.containsKey(ctick)) {
//                        float h = heights.getOrDefault(ctick, 10000F);
//                        // draw line
//                        if (lastHeight != 10000) {
//                            if (Mth.floor(h * 10) + 60 < 110) // only draw if next point is in the box
//                                drawLine(poseStack, tickToPixel(lastUsefulTick), Mth.floor(-lastHeight * 10.0F) + 60, tickToPixel(i), Mth.floor(-h * 10) + 60, 0xFF00FF00);
//                        }
//                        lastHeight = h;
//                        lastUsefulTick = i;
//                    }
//                }
//            }
//            if (ZeroHelper.lowHeightPredictor != null){
            for(long bedTime:ZeroHelper.nonBedDamageTicks) {
                if (bedTime < ticks && bedTime > ticks-60) {
                    int x = Math.toIntExact(130 - (ticks - bedTime) * 2);
                    GuiComponent.fill(poseStack, x, 10, x+2, 110, 0x80FF8888);
                    GuiComponent.fill(poseStack, x+2, 10, x+22, 110, 0x40FF8888);
                }
            }
            int tick  = (int)(Minecraft.getInstance().level.getGameTime() % 200) + 200;
            int lastUsefulTick = -60;
            float lastDamage=0;
            for(int i = -60; i <= 40; i++) {
                int ctick = (tick + i)%200;
                if(ZeroHelper.damagesMarked[ctick])
                {
                    float h = ZeroHelper.damages[ctick];
                    if (lastDamage > 1) {
//                        if (Mth.floor(h * 10) + 60 < 110) // only draw if next point is in the box
                        drawLine(poseStack, tickToPixel(lastUsefulTick), Mth.floor(-(lastDamage-30.0)*2) + 60, tickToPixel(i), Mth.floor(-(h-30.0)*2) + 60, 0xFFFFFF00);
                    }
                    lastDamage = h;
                    lastUsefulTick = i;
                }
            }
            lastUsefulTick = -60;
            float lastHeight = 10000;
            for(int i = -60; i <= 40; i++) {
                int ctick = (tick + i)%200;
                if(ZeroHelper.heightsMarked[ctick])
                {
                    float h = ZeroHelper.heights[ctick];
                    if (lastHeight < 10) {
                        if (Mth.floor(h * 10) + 60 < 110) // only draw if next point is in the box
                            drawLine(poseStack, tickToPixel(lastUsefulTick), Mth.floor(-lastHeight * 10.0F) + 60, tickToPixel(i), Mth.floor(-h * 10) + 60, 0xFF00FF00);
                    }
                    lastHeight = h;
                    lastUsefulTick = i;
                }
            }
            for(long bedTime:ZeroHelper.noKBBedTicks) {
                if (bedTime < ticks && bedTime > ticks-60) {
                    int x = Math.toIntExact(130 - (ticks - bedTime) * 2);
                    GuiComponent.fill(poseStack, x, 10, x+2, 110, 0xF0CE8D68);
                }
            }
            for(long bedTime:ZeroHelper.bedTicks) {
                if (bedTime < ticks && bedTime > ticks-60) {
                    int x = Math.toIntExact(130 - (ticks - bedTime) * 2);
                    GuiComponent.fill(poseStack, x+2, 10, x, 110, 0xF0FF0000);
                }
            }
        }

        // center at 130, 60

        RenderSystem.enableTexture();
        poseStack.popPose();
    }
    @Unique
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
    private void drawLine(PoseStack poseStack,
                          float x1, float y1,
                          float x2, float y2,
                          int color) {

        int thickness = 2;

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
        return 130 + tick*2;
    }
}
