package vy.zero_helper.dragonSimulation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;

public class DragonSimulation {
    public GhostDragon ghostDragon;
    public ArrayList<Vec3> positions = new ArrayList<>();
    public ArrayList<Vec3> velocities = new ArrayList<>();
    public ArrayList<Boolean> walls = new ArrayList<>();
    public final int initialTick;
    public DragonSimulation(EnderDragon dragon) {
        this.ghostDragon = new GhostDragon(dragon);
        this.initialTick = dragon.level.getServer().getTickCount();
        System.out.println(ghostDragon.head.getBoundingBox().toString());
        System.out.println(dragon.head.getBoundingBox().toString());
        System.out.println(ghostDragon.head.getBbHeight());
        System.out.println(dragon.head.getBbHeight());
        System.out.println(ghostDragon.head.getBbWidth());
        System.out.println(dragon.head.getBbWidth());
    }
    public void runSimulations(int ticks) {
        System.out.println("Running simulation for " + ticks + " ticks...");
        for (int i = 0; i <= ticks; i++) {
            System.out.println("Tick " + i);
            this.ghostDragon.tick();
            System.out.println("Tick " + i);
            this.positions.add(this.ghostDragon.position());
            this.velocities.add(this.ghostDragon.getDeltaMovement());
            System.out.println(ghostDragon.head.getBoundingBox().toString());

        }
    }
    public void addExplosionEvent(BlockPos pos) {
        // TODO: schedule such event
    }
}
