package vy.zero_helper.dragonSimulation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import vy.zero_helper.dragonSimulation.phases.GhostDragonPhaseInstance;
import vy.zero_helper.dragonSimulation.phases.GhostDragonPhaseManager;

import java.util.List;

public class GhostDragon extends GhostMob {
    private static final Logger LOGGER = LogManager.getLogger();
    //    public static final EntityDataAccessor<Integer> DATA_PHASE;
//    public int data_phase;
//    private static final TargetingConditions CRYSTAL_DESTROY_TARGETING;
    public int damage_counter = 0;
    public final double[][] positions;
    public GhostDragonPart head = new GhostDragonPart(this, "head", 1.0F, 1.0F);
    private GhostDragonPart[] subEntities;
    GhostDragonPart neck = new GhostDragonPart(this, "neck", 3.0F, 3.0F);
    GhostDragonPart body = new GhostDragonPart(this, "body", 5.0F, 3.0F);
    GhostDragonPart tail1 = new GhostDragonPart(this, "tail", 2.0F, 2.0F);
    GhostDragonPart tail2 = new GhostDragonPart(this, "tail", 2.0F, 2.0F);
    GhostDragonPart tail3 = new GhostDragonPart(this, "tail", 2.0F, 2.0F);
    GhostDragonPart wing1 = new GhostDragonPart(this, "wing", 4.0F, 2.0F);
    GhostDragonPart wing2 = new GhostDragonPart(this, "wing", 4.0F, 2.0F);
    //    @Nullable
//    public EndCrystal nearestCrystal;
//    @Nullable
//    private final EndDragonFight dragonFight;
    public GhostDragonPhaseManager phaseManager;
    public int posPointer = -1;
    public float oFlapTime;
    public float flapTime;
    public boolean inWall;
    //    public int dragonDeathTime;
    public float yRotA;
//    private int growlTime = 100;
//    private int sittingDamageReceived;
//    private final Node[] nodes = new Node[24];
//    private final int[] nodeAdjacency = new int[24];
//    private final BinaryHeap openSet = new BinaryHeap();

    public GhostDragon(EntityType<? extends EnderDragon> entityType, Level level) {
        super(EntityType.ENDER_DRAGON, level);
        this.subEntities = new GhostDragonPart[]{this.head, this.neck, this.body, this.tail1, this.tail2, this.tail3, this.wing1, this.wing2};
//        this.setHealth(this.getMaxHealth());
//        this.noPhysics = true;
//        this.noCulling = true;
//        if (level instanceof ServerLevel) {
//            this.dragonFight = ((ServerLevel)level).dragonFight();
//        } else {
//            this.dragonFight = null;
//        }
//
//        this.phaseManager = new GhostDragonPhaseManager(this);
        this.positions = new double[64][3];
    }

    public GhostDragon(EnderDragon enderDragon) {
        super(enderDragon);
        this.posPointer = enderDragon.posPointer;
        this.oFlapTime = enderDragon.oFlapTime;
        this.flapTime = enderDragon.flapTime;
        this.inWall = enderDragon.inWall;
        this.yRotA = enderDragon.yRotA;
        this.positions = enderDragon.positions;

        this.head = new GhostDragonPart(enderDragon.head, this);
        this.neck = new GhostDragonPart(enderDragon.neck, this);
        this.body = new GhostDragonPart(enderDragon.body, this);
        this.tail1 = new GhostDragonPart(enderDragon.tail1, this);
        this.tail2 = new GhostDragonPart(enderDragon.tail2, this);
        this.tail3 = new GhostDragonPart(enderDragon.tail3, this);
        this.wing1 = new GhostDragonPart(enderDragon.wing1, this);
        this.wing2 = new GhostDragonPart(enderDragon.wing2, this);
        this.subEntities = new GhostDragonPart[]{this.head, this.neck, this.body, this.tail1, this.tail2, this.tail3, this.wing1, this.wing2};
        this.phaseManager = new GhostDragonPhaseManager(this, (DragonHoldingPatternPhase) enderDragon.getPhaseManager().getCurrentPhase()); // FIXME
    }

    public void aiStep() {
//        if (this.level.isClientSide) {
//            this.setHealth(this.getHealth());
//            if (!this.isSilent()) {
//                float f = Mth.cos(this.flapTime * ((float)Math.PI * 2F));
//                float g = Mth.cos(this.oFlapTime * ((float)Math.PI * 2F));
//                if (g <= -0.3F && f >= -0.3F) {
//                    this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, this.getSoundSource(), 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false);
//                }
//
//                if (!this.phaseManager.getCurrentPhase().isSitting() && --this.growlTime < 0) {
//                    this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_GROWL, this.getSoundSource(), 2.5F, 0.8F + this.random.nextFloat() * 0.3F, false);
//                    this.growlTime = 200 + this.random.nextInt(200);
//                }
//            }
//        }
//
        this.oFlapTime = this.flapTime;
        if (this.isDeadOrDying()) {
//            float f = (this.random.nextFloat() - 0.5F) * 8.0F;
//            float g = (this.random.nextFloat() - 0.5F) * 4.0F;
//            float h = (this.random.nextFloat() - 0.5F) * 8.0F;
//            this.level.addParticle(ParticleTypes.EXPLOSION, this.getX() + (double)f, this.getY() + (double)2.0F + (double)g, this.getZ() + (double)h, (double)0.0F, (double)0.0F, (double)0.0F);
        } else {
//            this.checkCrystals();
            Vec3 vec3 = this.getDeltaMovement();
            float g = 0.2F / (Mth.sqrt(getHorizontalDistanceSqr(vec3)) * 10.0F + 1.0F);
            g *= (float) Math.pow(2.0F, vec3.y);
            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.flapTime += 0.1F;
            } else if (this.inWall) {
                this.flapTime += g * 0.5F;
            } else {
                this.flapTime += g;
            }

            this.yRot = Mth.wrapDegrees(this.yRot);
            if (this.isNoAi()) {
                this.flapTime = 0.5F;
            } else
            {
                if (this.posPointer < 0) {
                    for (int i = 0; i < this.positions.length; ++i) {
                        this.positions[i][0] = this.yRot;
                        this.positions[i][1] = this.getY();
                    }
                }

                if (++this.posPointer == this.positions.length) {
                    this.posPointer = 0;
                }

                this.positions[this.posPointer][0] = this.yRot;
                this.positions[this.posPointer][1] = this.getY();
//                if (this.level.isClientSide) {
                if (false) {
//                    if (this.lerpSteps > 0) {
//                        double d = this.getX() + (this.lerpX - this.getX()) / (double)this.lerpSteps;
//                        double e = this.getY() + (this.lerpY - this.getY()) / (double)this.lerpSteps;
//                        double j = this.getZ() + (this.lerpZ - this.getZ()) / (double)this.lerpSteps;
//                        double k = Mth.wrapDegrees(this.lerpYRot - (double)this.yRot);
//                        this.yRot = (float)((double)this.yRot + k / (double)this.lerpSteps);
//                        this.xRot = (float)((double)this.xRot + (this.lerpXRot - (double)this.xRot) / (double)this.lerpSteps);
//                        --this.lerpSteps;
//                        this.setPos(d, e, j);
//                        this.setRot(this.yRot, this.xRot);
//                    }
//
//                    this.phaseManager.getCurrentPhase().doClientTick();
                } else {
                    GhostDragonPhaseInstance dragonPhaseInstance = this.phaseManager.getCurrentPhase();
                    dragonPhaseInstance.doServerTick();
                    if (this.phaseManager.getCurrentPhase() != dragonPhaseInstance) {
                        dragonPhaseInstance = this.phaseManager.getCurrentPhase();
                        dragonPhaseInstance.doServerTick();
                    }

                    Vec3 vec32 = dragonPhaseInstance.getFlyTargetLocation();
                    if (vec32 != null) {
                        double dx = vec32.x - this.getX();
                        double dy = vec32.y - this.getY();
                        double dz = vec32.z - this.getZ();
                        double l = dx * dx + dy * dy + dz * dz;
                        float m = dragonPhaseInstance.getFlySpeed();
                        double dxz = Mth.sqrt(dx * dx + dz * dz);
                        if (dxz > (double) 0.0F) {
                            dy = Mth.clamp(dy / dxz, -m, m);
                        }

                        this.setDeltaMovement(this.getDeltaMovement().add(0.0F, dy * 0.01, 0.0F));
                        this.yRot = Mth.wrapDegrees(this.yRot);
                        double o = Mth.clamp(Mth.wrapDegrees((double) 180.0F - Mth.atan2(dx, dz) * (double) (180F / (float) Math.PI) - (double) this.yRot), -50.0F, 50.0F);
                        Vec3 vec33 = vec32.subtract(this.getX(), this.getY(), this.getZ()).normalize();
                        Vec3 vec34 = (new Vec3(Mth.sin(this.yRot * ((float) Math.PI / 180F)), this.getDeltaMovement().y, -Mth.cos(this.yRot * ((float) Math.PI / 180F)))).normalize();
                        float p = Math.max(((float) vec34.dot(vec33) + 0.5F) / 1.5F, 0.0F);
                        this.yRotA *= 0.8F;
                        this.yRotA = (float) ((double) this.yRotA + o * (double) dragonPhaseInstance.getTurnSpeed());
                        this.yRot += this.yRotA * 0.1F;
                        float q = (float) ((double) 2.0F / (l + (double) 1.0F));
                        float r = 0.06F;
                        this.moveRelative(0.06F * (p * q + (1.0F - q)), new Vec3(0.0F, 0.0F, -1.0F));
                        if (this.inWall) {
                            this.move(MoverType.SELF, this.getDeltaMovement().scale(0.8F));
                        } else {
                            this.move(MoverType.SELF, this.getDeltaMovement());
                        }

                        Vec3 vec35 = this.getDeltaMovement().normalize();
                        double s = 0.8 + 0.15 * (vec35.dot(vec34) + (double) 1.0F) / (double) 2.0F;
                        this.setDeltaMovement(this.getDeltaMovement().multiply(s, 0.91F, s));
                    }
                }
            }

            this.yBodyRot = this.yRot;
            Vec3[] vec3s = new Vec3[this.subEntities.length];

            for (int t = 0; t < this.subEntities.length; ++t) {
                vec3s[t] = new Vec3(this.subEntities[t].getX(), this.subEntities[t].getY(), this.subEntities[t].getZ());
            }

            float u = (float) (this.getLatencyPos(5, 1.0F)[1] - this.getLatencyPos(10, 1.0F)[1]) * 10.0F * ((float) Math.PI / 180F);
            float v = Mth.cos(u);
            float w = Mth.sin(u);
            float x = this.yRot * ((float) Math.PI / 180F);
            float y = Mth.sin(x);
            float z = Mth.cos(x);
            this.tickPart(this.body, (double) (y * 0.5F), (double) 0.0F, (double) (-z * 0.5F));
            this.tickPart(this.wing1, (double) (z * 4.5F), (double) 2.0F, (double) (y * 4.5F));
            this.tickPart(this.wing2, (double) (z * -4.5F), (double) 2.0F, (double) (y * -4.5F));
            if (!this.level.isClientSide() && this.hurtTime == 0) {
//                this.knockBack(this.level.getEntities(this, this.wing1.getBoundingBox().inflate(4.0F, 2.0F, 4.0F).move(0.0F, -2.0F, 0.0F), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
//                this.knockBack(this.level.getEntities(this, this.wing2.getBoundingBox().inflate(4.0F, 2.0F, 4.0F).move(0.0F, -2.0F, 0.0F), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
//                this.hurt(this.level.getEntities(this, this.head.getBoundingBox().inflate(1.0F), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
//                this.hurt(this.level.getEntities(this, this.neck.getBoundingBox().inflate(1.0F), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
            }

            float aa = Mth.sin(this.yRot * ((float) Math.PI / 180F) - this.yRotA * 0.01F);
            float ab = Mth.cos(this.yRot * ((float) Math.PI / 180F) - this.yRotA * 0.01F);
            float ac = this.getHeadYOffset();
            this.tickPart(this.head, (double) (aa * 6.5F * v), (double) (ac + w * 6.5F), (double) (-ab * 6.5F * v));
            this.tickPart(this.neck, (double) (aa * 5.5F * v), (double) (ac + w * 5.5F), (double) (-ab * 5.5F * v));
            double[] ds = this.getLatencyPos(5, 1.0F);

            for (int ad = 0; ad < 3; ++ad) {
                GhostDragonPart GhostDragonPart = null;
                if (ad == 0) {
                    GhostDragonPart = this.tail1;
                }

                if (ad == 1) {
                    GhostDragonPart = this.tail2;
                }

                if (ad == 2) {
                    GhostDragonPart = this.tail3;
                }

                double[] es = this.getLatencyPos(12 + ad * 2, 1.0F);
                float ae = this.yRot * ((float) Math.PI / 180F) + this.rotWrap(es[0] - ds[0]) * ((float) Math.PI / 180F);
                float af = Mth.sin(ae);
                float ag = Mth.cos(ae);
                float p = 1.5F;
                float q = (float) (ad + 1) * 2.0F;
                this.tickPart(GhostDragonPart, (double) (-(y * 1.5F + af * q) * v), es[1] - ds[1] - (double) ((q + 1.5F) * w) + (double) 1.5F, (double) ((z * 1.5F + ag * q) * v));
            }

            if (!this.level.isClientSide()) {
                this.inWall = this.checkWalls(this.head.getBoundingBox()) | this.checkWalls(this.neck.getBoundingBox()) | this.checkWalls(this.body.getBoundingBox());
//                if (this.dragonFight != null) {
//                    this.dragonFight.updateDragon(this);
//                }
            }

//            for (int ad = 0; ad < this.subEntities.length; ++ad) {
//                this.subEntities[ad].xo = vec3s[ad].x;
//                this.subEntities[ad].yo = vec3s[ad].y;
//                this.subEntities[ad].zo = vec3s[ad].z;
//                this.subEntities[ad].xOld = vec3s[ad].x;
//                this.subEntities[ad].yOld = vec3s[ad].y;
//                this.subEntities[ad].zOld = vec3s[ad].z;
//            }

        }
    }
    public double[] getLatencyPos(int i, float f) {
        if (this.isDeadOrDying()) {
            f = 0.0F;
        }

        f = 1.0F - f;
        int j = this.posPointer - i & 63;
        int k = this.posPointer - i - 1 & 63;
        double[] ds = new double[3];
        double d = this.positions[j][0];
        double e = Mth.wrapDegrees(this.positions[k][0] - d);
        ds[0] = d + e * (double)f;
        d = this.positions[j][1];
        e = this.positions[k][1] - d;
        ds[1] = d + e * (double)f;
        ds[2] = Mth.lerp((double)f, this.positions[j][2], this.positions[k][2]);
        return ds;
    }
    private void tickPart(GhostDragonPart enderDragonPart, double d, double e, double f) {
        enderDragonPart.setPos(this.getX() + d, this.getY() + e, this.getZ() + f);
    }
    private float getHeadYOffset() {
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            return -1.0F;
        } else {
            double[] ds = this.getLatencyPos(5, 1.0F);
            double[] es = this.getLatencyPos(0, 1.0F);
            return (float)(ds[1] - es[1]);
        }
    }
    private float rotWrap(double d) {
        return (float)Mth.wrapDegrees(d);
    }

    boolean checkWalls(AABB aABB) {
        int i = Mth.floor(aABB.minX);
        int j = Mth.floor(aABB.minY);
        int k = Mth.floor(aABB.minZ);
        int l = Mth.floor(aABB.maxX);
        int m = Mth.floor(aABB.maxY);
        int n = Mth.floor(aABB.maxZ);
        boolean bl = false;
        boolean bl2 = false;

        for(int o = i; o <= l; ++o) {
            for(int p = j; p <= m; ++p) {
                for(int q = k; q <= n; ++q) {
                    BlockPos blockPos = new BlockPos(o, p, q);
                    BlockState blockState = this.level.getBlockState(blockPos);
                    Block block = blockState.getBlock();
                    if (!blockState.isAir() && blockState.getMaterial() != Material.FIRE) {
//                        if (this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && !BlockTags.DRAGON_IMMUNE.contains(block)) {
                        if (!BlockTags.DRAGON_IMMUNE.contains(block)) {
//                            bl2 = this.level.removeBlock(blockPos, false) || bl2;
                        } else {
                            bl = true;
                        }
                    }
                }
            }
        }

//        if (bl2) {
//            BlockPos blockPos2 = new BlockPos(i + this.random.nextInt(l - i + 1), j + this.random.nextInt(m - j + 1), k + this.random.nextInt(n - k + 1));
//            this.level.levelEvent(2008, blockPos2, 0);
//        }

        return bl;
    }
//    private void hurt(List<Entity> list) {
//        for(Entity entity : list) {
//            if (entity instanceof LivingEntity) {
//                entity.hurt(DamageSource.mobAttack(this), 10.0F);
//                this.doEnchantDamageEffects(this, entity);
//            }
//        }
//
//    }

    public boolean hurt(GhostDragonPart enderDragonPart, DamageSource damageSource, float f) {
        if (false) {
//        if (this.phaseManager.getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
            return false;
        } else {
            f = this.phaseManager.getCurrentPhase().onHurt(damageSource, f);
            if (enderDragonPart != this.head) {
                f = f / 4.0F + Math.min(f, 1.0F);
            }

            if (f < 0.01F) {
                return false;
            } else {
                if (damageSource.getEntity() instanceof Player || damageSource.isExplosion()) {
                    float g = this.getHealth();
                    this.reallyHurt(damageSource, f);
//                    if (this.isDeadOrDying() && !this.phaseManager.getCurrentPhase().isSitting()) {
//                        this.setHealth(1.0F);
//                        this.phaseManager.setPhase(EnderDragonPhase.DYING);
//                    }

//                    if (this.phaseManager.getCurrentPhase().isSitting()) {
//                        this.sittingDamageReceived = (int)((float)this.sittingDamageReceived + (g - this.getHealth()));
//                        if ((float)this.sittingDamageReceived > 0.25F * this.getMaxHealth()) {
//                            this.sittingDamageReceived = 0;
//                            this.phaseManager.setPhase(EnderDragonPhase.TAKEOFF);
//                        }
//                    }
                }

                return true;
            }
        }
    }

    public boolean hurt(DamageSource damageSource, float f) {
        if (damageSource instanceof EntityDamageSource && ((EntityDamageSource)damageSource).isThorns()) {
            this.hurt(this.body, damageSource, f);
        }

        return false;
    }
    protected boolean reallyHurt(DamageSource damageSource, float f) {
        damage_counter += f;
        return super.hurt(damageSource, f);
    }
}
