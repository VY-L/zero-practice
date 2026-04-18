package vy.zero_helper.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.Util;
import vy.zero_helper.ZeroHelper;
import vy.zero_helper.dragonSimulation.DragonSimulation;

import java.util.Arrays;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin extends Entity {
    public EnderDragonMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "aiStep", at = @At("RETURN"))
    private void onAiStep(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (!(dragon.level instanceof ServerLevel)) return;
        int currentTick = dragon.level.getServer().getTickCount();
        if (ZeroHelper.dragonSimulation != null) {
            int initialTick = ZeroHelper.dragonSimulation.initialTick;
            int length = ZeroHelper.dragonSimulation.positions.size();
            System.out.println("Current tick: " + currentTick + ", Initial tick: " + initialTick + "length" + length);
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
//        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message1), ChatType.SYSTEM, Util.NIL_UUID);
//        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message2), ChatType.SYSTEM, Util.NIL_UUID);

            boolean[] walls = {dragon.checkWalls(dragon.head.getBoundingBox()), dragon.checkWalls(dragon.neck.getBoundingBox()), dragon.checkWalls(dragon.body.getBoundingBox())};

            message1 = "PWalls: " + Arrays.toString(ZeroHelper.dragonSimulation.walls.get(currentTick - initialTick - 1));
            message2 = "CWalls: " + Arrays.toString(walls);
//        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message1), ChatType.SYSTEM, Util.NIL_UUID);
//        serverLevel.getServer().getPlayerList().broadcastMessage(new TextComponent(message2), ChatType.SYSTEM, Util.NIL_UUID);

            if (currentTick - initialTick - 1 == 3) {
                BlockPos pos = new BlockPos((int) ZeroHelper.dragonSimulation.explosion.x, (int) ZeroHelper.dragonSimulation.explosion.y, (int) ZeroHelper.dragonSimulation.explosion.z);
                BlockState state = dragon.level.getBlockState(pos);
                System.out.println(getDeltaMovement());
                Blocks.WHITE_BED.use(state, dragon.level, pos, null, null, null);
                System.out.println(getDeltaMovement());
            }
        }

        if(ZeroHelper.bedTimeSolver != null) {
            int initialTick = ZeroHelper.bedTimeSolver.initialTick;
            System.out.println("Found solver, optimal timing in " + (ZeroHelper.bedTimeSolver.optimalTiming - (currentTick - initialTick - 1)));
            if (currentTick - initialTick - 1 == ZeroHelper.bedTimeSolver.optimalTiming) {
                if (level.getBlockState(ZeroHelper.bedTimeSolver.basePos).is(Blocks.WHITE_BED))
                    Blocks.WHITE_BED.use(level.getBlockState(ZeroHelper.bedTimeSolver.basePos), dragon.level, ZeroHelper.bedTimeSolver.basePos, null, null, null);
                else {
                    System.out.println("Bed is not in the expected position!");
                    ZeroHelper.bedTimeSolver.optimalTiming++;
                }
            }
        }
    }
    @WrapMethod(method = "checkWalls")
    private boolean wrapCheckWalls(AABB aABB, Operation<Boolean> original) {
        boolean b = original.call(aABB);
//        System.out.println("checkWalls called with AABB: " + aABB.toString() + ", returning: " + b);
        return b;
    }
}
