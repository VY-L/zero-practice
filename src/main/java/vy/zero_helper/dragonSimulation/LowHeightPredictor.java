package vy.zero_helper.dragonSimulation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import vy.zero_helper.ZeroHelper;

import java.util.HashMap;

public class LowHeightPredictor {
//    public long BedPlaceTick;
    public long untilTick;
    public HashMap<Long, Float> heights = new HashMap<>();
    public long initialTick;
    public DragonState dragonState;
    public LevelReader level;
    public BlockPos basePos;
    public BlockPos pillowPos;
    public boolean bedGone;

    public LowHeightPredictor(long initialTick, EnderDragon dragon, LevelReader level, BlockPos basePos, BlockPos pillowPos) {
        this.initialTick = initialTick;
        this.level = level;
        this.dragonState = new DragonState(dragon);
        this.untilTick = initialTick;
        this.basePos = basePos;
        this.pillowPos = pillowPos;
        predictUpTo(initialTick + 80);
    }

    public void predictUpTo(long targetTick) {
        for(long tick = untilTick; tick < targetTick; tick++){
            int tickMod = (int) (tick%200);
            float[] info = predict(basePos, pillowPos, level, dragonState, (int)(tick - initialTick));
            ZeroHelper.heights[tickMod] = info[0];
            ZeroHelper.heightsMarked[tickMod] = true;
            ZeroHelper.damages[tickMod] = info[1];
            ZeroHelper.damagesMarked[tickMod] = true;
            //            heights.put(tick, predict(basePos, pillowPos, level, dragonState, (int)(tick - initialTick)));
        }
        untilTick = targetTick;
    }

    public static float[] predict(BlockPos basePos, BlockPos pillowPos, LevelReader level, DragonState dragon, int delay) {
        float lowHeight = 256;
        DragonState dragonState = new DragonState(dragon);
        Vec3 expVec = new Vec3(pillowPos.getX()+0.5, pillowPos.getY()+0.5, pillowPos.getZ()+0.5);
        for(int i = 0; i < delay; i++) {
            dragonState.tick(level);
        }

//        double NeckDistSquared = squaredDst(expVec, dragonState.position);
//        System.out.println("NeckDistSquared: " + NeckDistSquared);
//        if (NeckDistSquared > oNeckDistSquared) buffer++;
//        if (buffer > 10) break;
//        oNeckDistSquared = NeckDistSquared;

//        long initialTime = System.nanoTime();
////            explosion.explode(ghostDragon);
//        long ghostTime = System.nanoTime() - initialTime;
//        initialTime = System.nanoTime();
        float d = dragonState.explosionDamage(level, expVec.x, expVec.y, expVec.z, 5.0F);
        if (!dragonState.explode(level, expVec.x, expVec.y, expVec.z, 5.0F)) return new float[]{lowHeight, d};
//        System.out.println("Explosion Time: " + (System.nanoTime() - initialTime) + "ns, Ghost Time: " + ghostTime + "ns");
        // Now test if it breaks bed on next cycle
        int t = 0;
        double oNeckDistSquaredExp = Integer.MAX_VALUE;
        boolean flag = true;
        while (flag) {
            t++;
//                ghostDragon.tick();
            dragonState.tick(level);
            double NeckDistSquaredExp = squaredDst(expVec, dragonState.position);
            flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
            oNeckDistSquaredExp = NeckDistSquaredExp;
//                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
        }
//        System.out.println("Min Distence after " + t + "ticks");
        // wait for dragon to go far
        t = 0;
        oNeckDistSquaredExp = -1;
        flag = true;
        while (flag) {
            t++;
//                ghostDragon.tick();
            dragonState.tick(level);
            double NeckDistSquaredExp = squaredDst(expVec, dragonState.position);
            flag = (NeckDistSquaredExp > oNeckDistSquaredExp);
            oNeckDistSquaredExp = NeckDistSquaredExp;
//                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
        }
//        System.out.println("Max Distence after " + t + "ticks");

        // Now on approach, test for if it breaks bed
        oNeckDistSquaredExp = Integer.MAX_VALUE;
        flag = true;
        boolean breaksBedFlag = false;
        t = 0;
        while (flag) {
//                if (differentPos(dragonState.headPos , ghostDragon.head.position())) {
//                    System.out.println("Head position mismatch at tick " + i);
//                    System.out.println("Ghost head: " + ghostDragon.head.position().toString());
//                    System.out.println("State head: " + dragonState.headPos.toString());
//                }
//                if (differentPos(dragonState.headPos , ghostDragon.neck.position())) {
//                    System.out.println("Neck position mismatch at tick " + i);
//                    System.out.println("Ghost neck: " + ghostDragon.neck.position().toString());
//                    System.out.println("State neck: " + dragonState.neckPos.toString());
//                }
//                if (differentPos(dragonState.position , ghostDragon.position())) {
//                    System.out.println("position mismatch at tick " + i);
//                    System.out.println("Ghost: " + ghostDragon.position().toString());
//                    System.out.println("State: " + dragonState.position.toString());
//                }
            t++;
//                ghostDragon.tick();
            dragonState.tick(level);
            double NeckDistSquaredExp = squaredDst(expVec, dragonState.position);
            flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
            oNeckDistSquaredExp = NeckDistSquaredExp;
            if(projectPos(dragonState.headPos, pillowPos, 0.5))
                lowHeight = (float) Math.min(lowHeight, dragonState.headPos.y - ((float) pillowPos.getY()) - 1.0F);
            if(projectPos(dragonState.headPos, basePos, 0.5))
                lowHeight = (float) Math.min(lowHeight, dragonState.headPos.y - ((float) pillowPos.getY()) - 1.0F);
            if(projectPos(dragonState.neckPos, pillowPos, 1.5))
                lowHeight = (float) Math.min(lowHeight, dragonState.neckPos.y - ((float) pillowPos.getY()) - 1.0F);
            if(projectPos(dragonState.neckPos, basePos, 1.5))
                lowHeight = (float) Math.min(lowHeight, dragonState.neckPos.y - ((float) pillowPos.getY()) - 1.0F);

//                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
        }
        return new float[]{lowHeight, d};
    }
    private static double squaredDst(Vec3 v1, Vec3 v2) {
        double dx = v1.x - v2.x;
        double dy = v1.y - v2.y;
        double dz = v1.z - v2.z;
        return dx*dx + dy*dy + dz*dz;
    }



    private static boolean projectPos(Vec3 partPos, BlockPos pos, double halfWidth){
        if (pos.getX() < Mth.floor(partPos.x - halfWidth)) return false;
//        if (pos.getY() < Mth.floor(partPos.y-0.01)) return false;
        if (pos.getZ() < Mth.floor(partPos.z - halfWidth)) return false;

        if (pos.getX() > Mth.ceil(partPos.x + halfWidth)) return false;
//        if (pos.getY() > Mth.ceil(partPos.y + height)) return false;
        if (pos.getZ() > Mth.ceil(partPos.z + halfWidth)) return false;
        return true;

    }
}
