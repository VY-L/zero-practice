package vy.zero_helper.dragonSimulation.phases;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import vy.zero_helper.dragonSimulation.GhostDragon;

public class GhostDragonPhaseManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final GhostDragon dragon;
//    private final DragonPhaseInstance[] phases = new DragonPhaseInstance[EnderDragonPhase.getCount()];
//    private DragonPhaseInstance currentPhase;
    private GhostDragonPhaseInstance HOLDING_PHASE;
    public GhostDragonPhaseManager(GhostDragon enderDragon, DragonHoldingPatternPhase holdingPatternPhase) {
        this.dragon = enderDragon;
        this.HOLDING_PHASE = new GhostDragonHoldingPatternPhase(this.dragon, holdingPatternPhase);

//        this.setPhase(EnderDragonPhase.HOVERING);
    }

//    public void setPhase(GhostDragonPhase<?> enderDragonPhase) {
//        if (this.currentPhase == null || enderDragonPhase != this.currentPhase.getPhase()) {
//            if (this.currentPhase != null) {
//                this.currentPhase.end();
//            }
//
//            this.currentPhase = this.getPhase(enderDragonPhase);
//            if (!this.dragon.level.isClientSide()) {
//                this.dragon.data_phase = enderDragonPhase.getId();
//            }
//
////            LOGGER.debug("Dragon is now in phase {} on the {}", enderDragonPhase, this.dragon.level.isClientSide ? "client" : "server");
//            this.currentPhase.begin();
//        }
//    }
//
//    public DragonPhaseInstance getCurrentPhase() {
//        return this.currentPhase;
//    }
//
//    public <T extends DragonPhaseInstance> T getPhase(GhostDragonPhase<T> enderDragonPhase) {
//        int i = enderDragonPhase.getId();
//        if (this.phases[i] == null) {
////            this.phases[i] = enderDragonPhase.createInstance(this.dragon);
//        }
//
//        return (T)this.phases[i];
//    }
    public GhostDragonPhaseInstance getCurrentPhase(){
        return this.HOLDING_PHASE;
    }
}
