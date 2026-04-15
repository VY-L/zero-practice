package vy.zero_helper.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.Util;
import vy.zero_helper.ZeroHelper;

@Mixin(EnderDragon.class)
public class EnderDragonMixin {
//
    @Inject(method = "aiStep", at = @At("RETURN"))
    private void onAiStep(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (ZeroHelper.dragonSimulation == null) return;
        if (!(dragon.level instanceof ServerLevel)) return;
        int initialTick = ZeroHelper.dragonSimulation.initialTick;
        int length = ZeroHelper.dragonSimulation.positions.size();
        int currentTick = dragon.level.getServer().getTickCount();
        if (currentTick <= initialTick || currentTick > initialTick + length) return;
        Vec3 currentPos = dragon.position();
        Vec3 predictedPos = ZeroHelper.dragonSimulation.positions.get(currentTick - initialTick - 1);
        String message1 = "PPos: " + predictedPos.toString();
        String message2 = "CPos: " + currentPos.toString();
        ServerLevel serverLevel = (ServerLevel) dragon.level;
        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message1), ChatType.SYSTEM, Util.NIL_UUID);
        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message2), ChatType.SYSTEM, Util.NIL_UUID);

        currentPos = dragon.getDeltaMovement();
        predictedPos = ZeroHelper.dragonSimulation.velocities.get(currentTick - initialTick - 1);
        message1 = "PVe: " + predictedPos.toString();
        message2 = "CVe: " + currentPos.toString();
        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message1), ChatType.SYSTEM, Util.NIL_UUID);
        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message2), ChatType.SYSTEM, Util.NIL_UUID);
    }
    @WrapMethod(method = "checkWalls")
    private boolean wrapCheckWalls(AABB aABB, Operation<Boolean> original) {
        boolean b = original.call(aABB);
//        System.out.println("checkWalls called with AABB: " + aABB.toString() + ", returning: " + b);
        return b;
    }
}
