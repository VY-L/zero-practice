package vy.zero_helper.dragonSimulation.phases;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import vy.zero_helper.dragonSimulation.GhostDragon;

public abstract class GhostDragonPhaseInstance {

    public boolean terminated;
    protected final GhostDragon dragon;
    public GhostDragonPhaseInstance(GhostDragon enderDragon) {
        this.dragon = enderDragon;
    }
    public boolean isSitting() {
        return false;
    }
    public void doServerTick() {
    }
    @Nullable
    public Vec3 getFlyTargetLocation() {
        return null;
    }
    public float getFlySpeed() {
        return 0.6F;
    }
    public float getTurnSpeed() {
        float f = Mth.sqrt(Entity.getHorizontalDistanceSqr(this.dragon.getDeltaMovement())) + 1.0F;
        float g = Math.min(f, 40.0F);
        return 0.7F / g / f;
    }
    public float onHurt(DamageSource damageSource, float f) {
        return f;
    }

}
