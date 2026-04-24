package vy.zero_helper.dragonSimulation.ghostDragon.phases;

import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import vy.zero_helper.dragonSimulation.ghostDragon.GhostDragon;

@Deprecated
public class GhostDragonHoldingPatternPhase extends GhostDragonPhaseInstance{
    private static final TargetingConditions NEW_TARGET_TARGETING = (new TargetingConditions()).range((double)64.0F);
    private Path currentPath;
    private Vec3 targetLocation;
    private boolean clockwise;
    public boolean terminated;
    public GhostDragonHoldingPatternPhase(GhostDragon enderDragon, DragonHoldingPatternPhase phase) {
        super(enderDragon);
//        DragonHoldingPatternPhase phase = enderDragon.getPhaseManager().getPhase(EnderDragonPhase.HOLDING_PATTERN);
        this.currentPath = phase.currentPath;
        this.targetLocation = phase.getFlyTargetLocation();
        this.clockwise = phase.clockwise;
    }
    public void doServerTick() {
        double d = this.targetLocation == null ? (double)0.0F : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
        if (d < (double)100.0F || d > (double)22500.0F || this.dragon.horizontalCollision || this.dragon.verticalCollision) {
            this.findNewTarget();
        }

    }
    private void findNewTarget() {
//        System.out.println("DRAGON FLIES, SIMULATION SHOULD END");
        this.terminated = true;
    }
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }

}
