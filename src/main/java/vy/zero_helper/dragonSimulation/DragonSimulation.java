package vy.zero_helper.dragonSimulation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;

public class DragonSimulation {
    public GhostDragon ghostDragon;
    public ArrayList<Vec3> positions = new ArrayList<>();
    public ArrayList<Vec3> velocities = new ArrayList<>();
    public ArrayList<boolean[]> walls = new ArrayList<boolean[]>();
    public final int initialTick;

    public int explosionTime = -1;
    public GhostExplosion explosion;

    public DragonSimulation(EnderDragon dragon) {
        this.ghostDragon = new GhostDragon(dragon);
        MinecraftServer server = dragon.level.getServer();
        this.initialTick = server.getTickCount();
//        System.out.println(ghostDragon.head.getBoundingBox().toString());
//        System.out.println(dragon.head.getBoundingBox().toString());
//        System.out.println(ghostDragon.head.getBbHeight());
//        System.out.println(dragon.head.getBbHeight());
//        System.out.println(ghostDragon.head.getBbWidth());
//        System.out.println(dragon.head.getBbWidth());
    }
    public void runSimulations(int ticks) {
        System.out.println("Running simulation for " + ticks + " ticks...");
        for (int i = 0; i <= ticks; i++) {
//            System.out.println("Tick " + i);
            this.ghostDragon.tick();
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
            }
        }
    }
    public void registerExplosion(int tick, GhostExplosion explosion) {
        // TODO: schedule such event
        explosionTime = tick;
        this.explosion = explosion;
    }
}
