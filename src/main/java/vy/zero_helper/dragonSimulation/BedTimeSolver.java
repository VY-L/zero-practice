package vy.zero_helper.dragonSimulation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static vy.zero_helper.dragonSimulation.DragonSimulation.differentPos;

public class BedTimeSolver {
    ServerLevel level;
    EnderDragon dragon;
    public BlockPos basePos;
    BlockPos pillowPos;
    Player player;
    public final int initialTick;
    public int optimalTiming = -1;

    public BedTimeSolver (ServerLevel level, EnderDragon dragon, BlockPos basePos, BlockPos pillowPos, Player player) {
        this.level = level;
        this.dragon = dragon;
        this.basePos = basePos;
        this.pillowPos = pillowPos;
        MinecraftServer server = dragon.level.getServer();
        this.initialTick = server.getTickCount();
        this.player = player;
    }

//    public int solve(int maxTicks) {
//        optimalTiming=-1;
//        double oNeckDistSquared = Integer.MAX_VALUE; // this records the closest the deagon neck hitbox is going to get to the explosion center BEFORE explosion
//        GhostExplosion explosion = new GhostExplosion(level, null, null, null, pillowPos.getX()+0.5, pillowPos.getY()+0.5, pillowPos.getZ()+0.5, 5.0F, dragon);
//        int buffer = 0;
//        int buffer2 = 0;
//        for(int i = 1; i<maxTicks; i++) { // i is the tick that the explosion should happen
//            System.out.println("Testing explosion at tick " + i);
//            GhostDragon ghostDragon = new GhostDragon(dragon);
//            DragonState dragonState = new DragonState(dragon);
//            boolean flag = false;
//            double NeckDistSquared_ = -1;
//            for(int j=0; j<=i; j++) {
//                NeckDistSquared_ = squaredDst(explosion, ghostDragon);
//                ghostDragon.tick();
//                dragonState.tick(ghostDragon.level);
//                if (ghostDragon.phaseManager.getCurrentPhase().terminated) {flag=true; break;};
//            }
//            if (NeckDistSquared_ < squaredDst(explosion, ghostDragon)) {
//                System.out.println("Dragon is moving away before explosion, skip");
//                continue;
//            }
//            if (flag) break;
//            double NeckDistSquared = squaredDst(explosion, ghostDragon);
//            System.out.println("NeckDistSquared: " + NeckDistSquared);
//            if (NeckDistSquared > oNeckDistSquared) buffer++;
//            if (buffer > 10) break;
//            oNeckDistSquared = NeckDistSquared;
//
//            long initialTime = System.nanoTime();
//            explosion.explode(ghostDragon);
//            long ghostTime = System.nanoTime() - initialTime;
//            initialTime = System.nanoTime();
//            dragonState.explode(ghostDragon.level, explosion.x, explosion.y, explosion.z, explosion.radius);
//            System.out.println("Explosion Time: " + (System.nanoTime() - initialTime) + "ns, Ghost Time: " + ghostTime + "ns");
//            // Now test if it breaks bed on next cycle
//            int t = 0;
//            double oNeckDistSquaredExp = Integer.MAX_VALUE;
//            flag = true;
//            while (flag) {
//                t++;
//                ghostDragon.tick();
//                dragonState.tick(ghostDragon.level);
//                double NeckDistSquaredExp = squaredDst(explosion, ghostDragon);
//                flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
//                oNeckDistSquaredExp = NeckDistSquaredExp;
////                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
//            }
//            System.out.println("Min Distence after " + t + "ticks");
//            // wait for dragon to go far
//            t = 0;
//            oNeckDistSquaredExp = -1;
//            flag = true;
//            while (flag) {
//                t++;
//                ghostDragon.tick();
//                dragonState.tick(ghostDragon.level);
//                double NeckDistSquaredExp = squaredDst(explosion, ghostDragon);
//                flag = (NeckDistSquaredExp > oNeckDistSquaredExp);
//                oNeckDistSquaredExp = NeckDistSquaredExp;
////                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
//            }
//            System.out.println("Max Distence after " + t + "ticks");
//
//            // Now on approach, test for if it breaks bed
//            oNeckDistSquaredExp = Integer.MAX_VALUE;
//            flag = true;
//            boolean breaksBedFlag = false;
//            t = 0;
//            while (flag) {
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
//                t++;
//                ghostDragon.tick();
//                dragonState.tick(level);
//                double NeckDistSquaredExp = squaredDst(explosion, ghostDragon);
//                flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
//                oNeckDistSquaredExp = NeckDistSquaredExp;
//                if (breaksBed(ghostDragon, basePos) || breaksBed(ghostDragon, pillowPos)) {
//                    breaksBedFlag = true;
//                    break;
//                }
////                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
//            }
//            System.out.println("Approach after " + t + "ticks");
//            System.out.println("Break: " + breaksBedFlag);
//            if (!breaksBedFlag) {
//                optimalTiming = i;
//                break;
//            }
//        }
//        System.out.println("Optimal Timing: " + optimalTiming);
//        return optimalTiming;
//    }
    public int solve(int maxTicks) {
        optimalTiming=-1;
        double oNeckDistSquared = Integer.MAX_VALUE; // this records the closest the deagon neck hitbox is going to get to the explosion center BEFORE explosion
//        GhostExplosion explosion = new GhostExplosion(level, null, null, null, pillowPos.getX()+0.5, pillowPos.getY()+0.5, pillowPos.getZ()+0.5, 5.0F, dragon);
        Vec3 expVec = new Vec3(pillowPos.getX()+0.5, pillowPos.getY()+0.5, pillowPos.getZ()+0.5);
        int buffer = 0;
        int buffer2 = 0;
        for(int i = 1; i<maxTicks; i++) { // i is the tick that the explosion should happen
            System.out.println("Testing explosion at tick " + i);
//            GhostDragon ghostDragon = new GhostDragon(dragon);
            DragonState dragonState = new DragonState(dragon);
            boolean flag = false;
            double NeckDistSquared_ = -1;
            for(int j=0; j<=i; j++) {
                NeckDistSquared_ = squaredDst(expVec, dragonState.position);
//                ghostDragon.tick();
                dragonState.tick(level);
//                if (ghostDragon.phaseManager.getCurrentPhase().terminated) {flag=true; break;};
            }
            if (NeckDistSquared_ < squaredDst(expVec, dragonState.position)) {
                System.out.println("Dragon is moving away before explosion, skip");
                continue;
            }
            if (flag) break;
            double NeckDistSquared = squaredDst(expVec, dragonState.position);
            System.out.println("NeckDistSquared: " + NeckDistSquared);
            if (NeckDistSquared > oNeckDistSquared) buffer++;
            if (buffer > 10) break;
            oNeckDistSquared = NeckDistSquared;

            long initialTime = System.nanoTime();
//            explosion.explode(ghostDragon);
            long ghostTime = System.nanoTime() - initialTime;
            initialTime = System.nanoTime();
            dragonState.explode(level, expVec.x, expVec.y, expVec.z, 5.0F);
            System.out.println("Explosion Time: " + (System.nanoTime() - initialTime) + "ns, Ghost Time: " + ghostTime + "ns");
            // Now test if it breaks bed on next cycle
            int t = 0;
            double oNeckDistSquaredExp = Integer.MAX_VALUE;
            flag = true;
            while (flag) {
                t++;
//                ghostDragon.tick();
                dragonState.tick(level);
                double NeckDistSquaredExp = squaredDst(expVec, dragonState.position);
                flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
                oNeckDistSquaredExp = NeckDistSquaredExp;
//                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
            }
            System.out.println("Min Distence after " + t + "ticks");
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
            System.out.println("Max Distence after " + t + "ticks");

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
                if (breaksBed(dragonState, basePos) || breaksBed(dragonState, pillowPos)) {
                    breaksBedFlag = true;
                    break;
                }
//                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
            }
            System.out.println("Approach after " + t + "ticks");
            System.out.println("Break: " + breaksBedFlag);
            if (!breaksBedFlag) {
                optimalTiming = i;
                break;
            }
        }
        System.out.println("Optimal Timing: " + optimalTiming);
        return optimalTiming;
    }
//    public int solve(int maxTicks) {
//        optimalTiming=-1;
//        double oNeckDistSquared = Integer.MAX_VALUE; // this records the closest the deagon neck hitbox is going to get to the explosion center BEFORE explosion
//        Vec3 explosionVec = new Vec3(pillowPos.getX()+0.5, pillowPos.getY()+0.5, pillowPos.getZ()+0.5);
////        GhostExplosion explosion = new GhostExplosion(level, null, null, null, pillowPos.getX()+0.5, pillowPos.getY()+0.5, pillowPos.getZ()+0.5, 5.0F, dragon);
//        int buffer = 0;
//        int buffer2 = 0;
//        for(int i = 1; i<maxTicks; i++) { // i is the tick that the explosion should happen
//            System.out.println("Testing explosion at tick " + i);
////            GhostDragon ghostDragon = new GhostDragon(dragon);
//            DragonState dragonState = new DragonState(dragon);
//            boolean flag = false;
//            double NeckDistSquared_ = -1;
//            for(int j=0; j<=i; j++) {
////                NeckDistSquared_ = squaredDst(explosion, ghostDragon);
//                NeckDistSquared_ = squaredDst(explosionVec, dragonState.neckPos);
////                ghostDragon.tick();
//                dragonState.tick(level);
////                if (ghostDragon.phaseManager.getCurrentPhase().terminated) {flag=true; break;};
//            }
//            if (NeckDistSquared_ < squaredDst(explosionVec, dragonState.neckPos)) {
//                System.out.println("Dragon is moving away before explosion, skip");
//                continue;
//            }
//            if (flag) break;
//            double NeckDistSquared = squaredDst(explosionVec, dragonState.neckPos);
//            System.out.println("NeckDistSquared: " + NeckDistSquared);
//            if (NeckDistSquared > oNeckDistSquared) buffer++;
//            if (buffer > 10) break;
//            oNeckDistSquared = NeckDistSquared;
//
//            long initialTime = System.nanoTime();
////            explosion.explode(ghostDragon);
//            long ghostTime = System.nanoTime() - initialTime;
//            initialTime = System.nanoTime();
//            dragonState.explode(level, explosionVec.x, explosionVec.y, explosionVec.z, 5.0F);
//            System.out.println("Explosion Time: " + (System.nanoTime() - initialTime) + "ns, Ghost Time: " + ghostTime + "ns");
//            // Now test if it breaks bed on next cycle
//            int t = 0;
//            double oNeckDistSquaredExp = Integer.MAX_VALUE;
//            flag = true;
//            while (flag) {
//                t++;
////                ghostDragon.tick();
//                dragonState.tick(level);
//                double NeckDistSquaredExp = squaredDst(explosionVec, dragonState.neckPos);;
//                flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
//                oNeckDistSquaredExp = NeckDistSquaredExp;
////                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
//            }
//            System.out.println("Min Distence after " + t + "ticks");
//            // wait for dragon to go far
//            t = 0;
//            oNeckDistSquaredExp = -1;
//            flag = true;
//            while (flag) {
//                t++;
////                ghostDragon.tick();
//                dragonState.tick(level);
//                double NeckDistSquaredExp = squaredDst(explosionVec, dragonState.neckPos);
//                flag = (NeckDistSquaredExp > oNeckDistSquaredExp);
//                oNeckDistSquaredExp = NeckDistSquaredExp;
////                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
//            }
//            System.out.println("Max Distence after " + t + "ticks");
//
//            // Now on approach, test for if it breaks bed
//            oNeckDistSquaredExp = Integer.MAX_VALUE;
//            flag = true;
//            boolean breaksBedFlag = false;
//            t = 0;
//            while (flag) {
//                t++;
//                dragonState.tick(level);
//                double NeckDistSquaredExp = squaredDst(explosionVec, dragonState.neckPos);
//                flag = (NeckDistSquaredExp < oNeckDistSquaredExp);
//                oNeckDistSquaredExp = NeckDistSquaredExp;
//                if (breaksBed(dragonState, basePos) || breaksBed(dragonState, pillowPos)) {
//                    breaksBedFlag = true;
//                    break;
//                }
////                System.out.println("NeckDistSquaredExp: " + NeckDistSquaredExp);
//            }
//            System.out.println("Approach after " + t + "ticks");
//            System.out.println("Break: " + breaksBedFlag);
//            if (!breaksBedFlag) {
//                optimalTiming = i;
//                break;
//            }
//        }
//        System.out.println("Optimal Timing: " + optimalTiming);
//        return optimalTiming;
//    }

    private double squaredDst(GhostExplosion explosion, GhostEntity entity) {
        return (explosion.x - entity.getX()) * (explosion.x - entity.getX()) + (explosion.y - entity.getY()) * (explosion.y - entity.getY()) + (explosion.z - entity.getZ()) * (explosion.z - entity.getZ());

//        return (explosion.x - entity.getX()) * (explosion.x - entity.getX()) + (explosion.z - entity.getZ()) * (explosion.z - entity.getZ());
    }
    private double squaredDst(Vec3 v1, Vec3 v2) {
        double dx = v1.x - v2.x;
        double dy = v1.y - v2.y;
        double dz = v1.z - v2.z;
        return dx*dx + dy*dy + dz*dz;
    }

    private boolean breaksBed(GhostDragon ghostDragon, BlockPos pos) {
        return partBreaksBed(ghostDragon.head, pos) || partBreaksBed(ghostDragon.neck, pos) || partBreaksBed(ghostDragon.body, pos);
    }
    private boolean breaksBed(DragonState dragon, BlockPos pos) {
        return partBreaksBed(dragon.headPos, pos, 0.5, 1.0) || partBreaksBed(dragon.neckPos, pos, 1.5, 3.0) || partBreaksBed(dragon.bodyPos, pos, 2.5, 3.0);
    }
    private boolean partBreaksBed(GhostDragonPart ghostDragonPart, BlockPos pos) {
        AABB aABB = ghostDragonPart.getBoundingBox();
        if (pos.getX() < Mth.floor(aABB.minX)) return false;
        if (pos.getY() < Mth.floor(aABB.minY-0.01)) return false;
        if (pos.getZ() < Mth.floor(aABB.minZ)) return false;

        if (pos.getX() > Mth.ceil(aABB.maxX)) return false;
        if (pos.getY() > Mth.ceil(aABB.maxY)) return false;
        if (pos.getZ() > Mth.ceil(aABB.maxZ)) return false;
        return true;
    }
    private boolean partBreaksBed(Vec3 partPos, BlockPos pos, double halfWidth, double height) {
//        AABB aABB = ghostDragonPart.getBoundingBox();
        if (pos.getX() < Mth.floor(partPos.x - halfWidth)) return false;
        if (pos.getY() < Mth.floor(partPos.y-0.01)) return false;
        if (pos.getZ() < Mth.floor(partPos.z - halfWidth)) return false;

        if (pos.getX() > Mth.ceil(partPos.x + halfWidth)) return false;
        if (pos.getY() > Mth.ceil(partPos.y + height)) return false;
        if (pos.getZ() > Mth.ceil(partPos.z + halfWidth)) return false;
        return true;
    }

}
