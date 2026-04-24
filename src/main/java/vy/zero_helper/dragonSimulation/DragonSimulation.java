package vy.zero_helper.dragonSimulation;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import vy.zero_helper.dragonSimulation.ghostDragon.GhostDragon;
import vy.zero_helper.dragonSimulation.ghostDragon.GhostExplosion;

import java.util.ArrayList;

public class DragonSimulation {
    public GhostDragon ghostDragon;
    public ArrayList<Vec3> positions = new ArrayList<>();
    public ArrayList<Vec3> velocities = new ArrayList<>();
    public ArrayList<boolean[]> walls = new ArrayList<boolean[]>();
    public final int initialTick;
    DragonState state;
    public int explosionTime = -1;
    public GhostExplosion explosion;

    public DragonSimulation(EnderDragon dragon) {
        this.ghostDragon = new GhostDragon(dragon);
        state = new DragonState(dragon);
        MinecraftServer server = dragon.level.getServer();
        this.initialTick = server.getTickCount();
//        System.out.println(ghostDragon.head.getBoundingBox().toString());
//        System.out.println(dragon.head.getBoundingBox().toString());
//        System.out.println(ghostDragon.head.getBbHeight());
//        System.out.println(dragon.head.getBbHeight());
//        System.out.println(ghostDragon.head.getBbWidth());
//        System.out.println(dragon.head.getBbWidth());
    }
    public static boolean differentPos(Vec3 vec1, Vec3 vec2) {
        if (vec1.x - vec2.x > 1e-10) return true;
        if (vec1.x - vec2.x < -1e-10) return true;
        if (vec1.y - vec2.y > 1e-10) return true;
        if (vec1.y - vec2.y < -1e-10) return true;
        if (vec1.z - vec2.z > 1e-10) return true;
        if (vec1.z - vec2.z < -1e-10) return true;
        return false;
    }
    public void runSimulations(int ticks) {
        long stateTime = 0;
        long ghostTime = 0;
        System.out.println("Running simulation for " + ticks + " ticks...");
        for (int i = 0; i <= ticks; i++) {
            System.out.println("Tick " + i);
            if (differentPos(state.headPos , ghostDragon.head.position())) {
                System.out.println("Head position mismatch at tick " + i);
                System.out.println("Ghost head: " + ghostDragon.head.position().toString());
                System.out.println("State head: " + state.headPos.toString());
            }
            if (differentPos(state.headPos , ghostDragon.neck.position())) {
                System.out.println("Neck position mismatch at tick " + i);
                System.out.println("Ghost neck: " + ghostDragon.neck.position().toString());
                System.out.println("State neck: " + state.neckPos.toString());
            }
            if (differentPos(state.position , ghostDragon.position())) {
                System.out.println("position mismatch at tick " + i);
                System.out.println("Ghost: " + ghostDragon.position().toString());
                System.out.println("State: " + state.position.toString());
            }
            long initialTime = System.nanoTime();
            this.ghostDragon.tick();
            ghostTime += System.nanoTime() - initialTime;
            initialTime = System.nanoTime();
            state.tick(ghostDragon.level);
            stateTime += System.nanoTime() - initialTime;
//            System.out.println("Tick " + i);
            this.positions.add(this.ghostDragon.position());
            this.velocities.add(this.ghostDragon.getDeltaMovement());
//            System.out.println(ghostDragon.head.getBoundingBox().toString());

            boolean[] wall_checks = {ghostDragon.checkWalls(ghostDragon.head.getBoundingBox()), ghostDragon.checkWalls(ghostDragon.neck.getBoundingBox()), ghostDragon.checkWalls(ghostDragon.body.getBoundingBox())};
            this.walls.add(wall_checks);
            if (this.ghostDragon.phaseManager.getCurrentPhase().terminated) {
                System.out.println("Simulation terminated");
                break;
            }
            if (i == explosionTime) {
                explosion.explode(ghostDragon);
                state.explode(ghostDragon.level, explosion.x, explosion.y, explosion.z, explosion.radius);
            }
        }
        System.out.println("StateTime: " + stateTime);
        System.out.println("GhostTime: " + ghostTime);
    }
    public void registerExplosion(int tick, GhostExplosion explosion) {
        // TODO: schedule such event
        explosionTime = tick;
        this.explosion = explosion;
    }
}
