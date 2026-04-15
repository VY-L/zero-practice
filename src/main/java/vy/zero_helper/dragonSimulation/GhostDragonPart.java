package vy.zero_helper.dragonSimulation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

public class GhostDragonPart extends GhostEntity{
    public final GhostDragon parentMob;
    public final String name;
    final EntityDimensions size;

    public GhostDragonPart(GhostDragon enderDragon, String string, float f, float g) {
        super(enderDragon.getType(), enderDragon.level);
        this.size = EntityDimensions.scalable(f, g);
//        this.refreshDimensions();
        this.parentMob = enderDragon;
        this.name = string;
    }
    public GhostDragonPart(EnderDragonPart part, GhostDragon enderDragon) {
        super(part);
        this.dimensions = new EntityDimensions(part.getBbWidth(), part.getBbHeight(), false);//FIXME: why is this wrong and i need to manually fix it
        this.size = part.getDimensions(Pose.STANDING);
        this.parentMob = enderDragon;
        this.name = part.getName().getString();
        this.noPhysics = true;
    }

//    protected void defineSynchedData() {
//    }
//
//    protected void readAdditionalSaveData(CompoundTag compoundTag) {
//    }
//
//    protected void addAdditionalSaveData(CompoundTag compoundTag) {
//    }
//
//    public boolean isPickable() {
//        return true;
//    }
//
//    public boolean hurt(DamageSource damageSource, float f) {
//        return this.isInvulnerableTo(damageSource) ? false : this.parentMob.hurt(this, damageSource, f);
//    }
//
//    public boolean is(Entity entity) {
//        return this == entity || this.parentMob == entity;
//    }
//
//    public Packet<?> getAddEntityPacket() {
//        throw new UnsupportedOperationException();
//    }
//
//    public EntityDimensions getDimensions(Pose pose) {
//        return this.size;
//    }
}
