package vy.zero_helper.dragonSimulation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class DummyEntity extends Entity {

    public DummyEntity(Level level) {
        super(EntityType.ARMOR_STAND, level); // cheap, safe default
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<?> getAddEntityPacket() {
        return null;
    }

    @Override
    public boolean isSpectator() {
        return true; // 👈 key: makes it “ghost-like”
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}