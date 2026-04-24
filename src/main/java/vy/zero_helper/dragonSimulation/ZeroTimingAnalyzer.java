package vy.zero_helper.dragonSimulation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import vy.zero_helper.ZeroHelper;

import java.util.ArrayList;

public class ZeroTimingAnalyzer {
    EnderDragon dragon; // This is "the truth"
    long initialServerTickCount;
    public Vec3 explosionPosition;
    ArrayList<BlockPos> explosionBlocks = new ArrayList<>();
    public RenderElements renderElements;
    boolean flew = false;
    DragonPastInfoPhase realDragonPastInfo = new DragonPastInfoPhase();
    // this runs about 40 ticks ahead
    DragonState aheadState;
    DragonPastInfoPhase DragonStatePastInfo = new DragonPastInfoPhase();
    long aheadStateCurrentTick;
    boolean newRotation = true;
    public ZeroTimingAnalyzer() {

    }
    public void tick(long currentTick) {
        if (dragon == null) return;
        if (explosionPosition==null) return;
        if(this.realDragonPastInfo.update(dragon)) {
            // new rotation stuff
        }
        if (aheadStateCurrentTick < currentTick) {
            aheadState = new DragonState(dragon);
            aheadStateCurrentTick = currentTick;
        }
        while (aheadStateCurrentTick < currentTick + ZeroHelper.zeroHelperConfig.forwardsTicks) {
            float damage = aheadState.explosionDamage(dragon.level, explosionPosition.x, explosionPosition.y, explosionPosition.z, 5.0F);
            if (damage > 15) {
                RenderElements.Curve curve = renderElements.newDamageCurve(newRotation, aheadStateCurrentTick, 120);
                newRotation = true;
                int i = 0;
                while (damage > 15) {
                    curve.values[i] = damage;
                    i++;
                    aheadStateCurrentTick++;
                    aheadState.tick(dragon.level);
                    damage = aheadState.explosionDamage(dragon.level, explosionPosition.x, explosionPosition.y, explosionPosition.z, 5.0F);
                }
                curve.finalTick = curve.initialTick + i -1;
            }
            aheadState.tick(dragon.level);
            aheadStateCurrentTick++;
        }
//        if (flew) return;
    }
//    public void calculateDamageCurve(long currentTick) {
//
//    }
    public void onPushed(boolean newRotation, long currentTick) {
        if(this.explosionPosition == null) return;
        this.newRotation = newRotation;
        aheadState = new DragonState(dragon);
        aheadStateCurrentTick = currentTick;
        if (newRotation) {
            while (aheadState.explosionDamage(dragon.level, explosionPosition.x, explosionPosition.y, explosionPosition.z, 5.0F) > 0) {
                aheadState.tick(dragon.level);
                aheadStateCurrentTick++;
            }
        }
    }

    public boolean newDragon(EnderDragon dragon) {
        if(dragon.level.isClientSide) return false;
        this.dragon = dragon;
        this.initialServerTickCount = dragon.level.getGameTime();
//        this.aheadState = new DragonState(dragon);
        this.realDragonPastInfo.ticked = false;
        this.realDragonPastInfo.ticked2 = false;
        this.aheadStateCurrentTick = dragon.level.getGameTime()-1;
        this.renderElements = new RenderElements(dragon.level.getGameTime());
        return true;
    }
    public class DragonPastInfoPhase {
        public boolean ticked;
        public boolean ticked2;
        public boolean approaching;
        public char pushCooldown;
        public double lastSqrDist;
        public float estimatedHeight;
        public boolean update(EnderDragon dragon) {
            if(!(ticked && ticked2)) {
                if (ticked) ticked2 = true;
                ticked = true;
                return false;
            }
            if(pushCooldown > 0){
                pushCooldown--;
                return false;
            }
            assert explosionPosition != null;
            double newSqrDist = explosionPosition.distanceToSqr(dragon.position());

            boolean newApproaching = newSqrDist < lastSqrDist;
            if (newApproaching ^ approaching) {
                approaching = newApproaching;
                return true;
            }
            lastSqrDist = newSqrDist;
            return false;
        }
        public boolean update(DragonState dragon) {
            if(!(ticked && ticked2)) {
                if (ticked) ticked2 = true;
                ticked = true;
                return false;
            }
            if(pushCooldown > 0){
                pushCooldown--;
                return false;
            }
            assert explosionPosition != null;
            double newSqrDist = explosionPosition.distanceToSqr(dragon.position);

            boolean newApproaching = newSqrDist < lastSqrDist;
            if (newApproaching ^ approaching) {
                approaching = newApproaching;
                return true;
            }
            lastSqrDist = newSqrDist;
            return false;
        }
    }

}
