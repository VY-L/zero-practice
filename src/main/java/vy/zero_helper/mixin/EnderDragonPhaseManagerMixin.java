package vy.zero_helper.mixin;

import net.minecraft.Util;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragonPhaseManager.class)
public class EnderDragonPhaseManagerMixin {
    @Final
    @Shadow private EnderDragon dragon;
    @Inject(method="setPhase", at=@At("HEAD"))
    private void onSetPhase(EnderDragonPhase<?> enderDragonPhase, CallbackInfo ci) {
        String message = "Dragon phase changed to: " + enderDragonPhase.toString();
        if (dragon.level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) dragon.level;
            serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message), ChatType.SYSTEM, Util.NIL_UUID);
        }
    }
}
