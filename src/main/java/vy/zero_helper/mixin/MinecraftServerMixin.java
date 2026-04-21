package vy.zero_helper.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vy.zero_helper.ZeroHelper;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Shadow
    public abstract int getTickCount();

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void onServerTick(CallbackInfo ci) {
        // runs once per server tick
        if (this.getTickCount() > 70) {
            int tick = (this.getTickCount() - 70) % 200;
            ZeroHelper.damagesMarked[tick] = false;
            ZeroHelper.heightsMarked[tick] = false;
        }
    }
}
