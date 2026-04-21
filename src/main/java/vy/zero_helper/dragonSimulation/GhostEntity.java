package vy.zero_helper.dragonSimulation;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GhostEntity {

    //    protected static final Logger LOGGER = LogManager.getLogger();
//    private static final AtomicInteger ENTITY_COUNTER = new AtomicInteger();
//    private static final List<ItemStack> EMPTY_LIST = Collections.emptyList();
    private static final AABB INITIAL_AABB = new AABB((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F);
//    private static double viewScale = (double)1.0F;
    private final EntityType<?> type;
    //    private int id;
//    public boolean blocksBuilding;
//    private final List<Entity> passengers;
//    protected int boardingCooldown;
//    @Nullable
//    private Entity vehicle;
//    public boolean forcedLoading;
    public LevelReader level;
//    public double xo;
//    public double yo;
//    public double zo;
    private Vec3 position;
    private BlockPos blockPosition;
    private Vec3 deltaMovement;
    public float yRot;
    //    public float xRot;
    public float yRotO;
//    public float xRotO;
    private AABB bb;
//    protected boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;

    public boolean hurtMarked;
//    protected Vec3 stuckSpeedMultiplier;
//    public boolean removed;
//    public float walkDistO;
//    public float walkDist;
//    public float moveDist;
//    public float fallDistance;
//    private float nextStep;
//    private float nextFlap;
//    public double xOld;
//    public double yOld;
//    public double zOld;
//    public float maxUpStep;
    public boolean noPhysics;
    //    public float pushthrough;
//    protected final Random random;
//    public int tickCount;
//    private int remainingFireTicks;
//    protected boolean wasTouchingWater;
//    protected Object2DoubleMap<Tag<Fluid>> fluidHeight;
//    protected boolean wasEyeInWater;
//    @Nullable
//    protected Tag<Fluid> fluidOnEyes;
//    protected boolean isTouchingLava;
//    public int invulnerableTime;
    protected boolean firstTick;
//    protected final SynchedEntityData entityData;
//    protected static final EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID;
//    private static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID;
//    private static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME;
//    private static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE;
//    private static final EntityDataAccessor<Boolean> DATA_SILENT;
//    private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY;
//    protected static final EntityDataAccessor<Pose> DATA_POSE;
//    public boolean inChunk;
//    public int xChunk;
//    public int yChunk;
//    public int zChunk;
//    private boolean movedSinceLastChunkCheck;
//    public long xp;
//    public long yp;
//    public long zp;
//    public boolean noCulling;
//    public boolean hasImpulse;
//    public int changingDimensionDelay;
//    protected boolean isInsidePortal;
//    protected int portalTime;
//    protected BlockPos portalEntranceBlock;
//    protected Vec3 portalEntranceOffset;
//    protected Direction portalEntranceForwards;
    private boolean invulnerable;
//    protected UUID uuid;
//    protected String stringUUID;
//    protected boolean glowing;
//    private final Set<String> tags;
//    private boolean forceChunkAddition;
//    private final double[] pistonDeltas;
//    private long pistonDeltasGameTime;
    public EntityDimensions dimensions;
    private float eyeHeight;

    public GhostEntity(EntityType<?> entityType, LevelReader level) {
//        this.id = ENTITY_COUNTER.incrementAndGet();
//        this.passengers = Lists.newArrayList();
        this.deltaMovement = Vec3.ZERO;
        this.bb = INITIAL_AABB;
//        this.stuckSpeedMultiplier = Vec3.ZERO;
//        this.nextStep = 1.0F;
//        this.nextFlap = 1.0F;
//        this.random = new Random();
//        this.remainingFireTicks = -this.getFireImmuneTicks();
//        this.fluidHeight = new Object2DoubleArrayMap(2);
        this.firstTick = true;
//        this.uuid = Mth.createInsecureUUID(this.random);
//        this.stringUUID = this.uuid.toString();
//        this.tags = Sets.newHashSet();
//        this.pistonDeltas = new double[]{(double) 0.0F, (double) 0.0F, (double) 0.0F};
        this.type = entityType;
        this.level = level;
        this.dimensions = entityType.getDimensions();
        this.position = Vec3.ZERO;
        this.blockPosition = BlockPos.ZERO;
//        this.setPos((double) 0.0F, (double) 0.0F, (double) 0.0F);
//        this.entityData = new SynchedEntityData(this);
//        this.entityData.define(DATA_SHARED_FLAGS_ID, (byte) 0);
//        this.entityData.define(DATA_AIR_SUPPLY_ID, this.getMaxAirSupply());
//        this.entityData.define(DATA_CUSTOM_NAME_VISIBLE, false);
//        this.entityData.define(DATA_CUSTOM_NAME, Optional.empty());
//        this.entityData.define(DATA_SILENT, false);
//        this.entityData.define(DATA_NO_GRAVITY, false);
//        this.entityData.define(DATA_POSE, Pose.STANDING);
//        this.defineSynchedData();
        this.eyeHeight = this.getEyeHeight(Pose.STANDING, this.dimensions);
    }
    protected GhostEntity(Entity entity) {
        this.deltaMovement = entity.getDeltaMovement();
        this.bb = entity.getBoundingBox().move(0,0,0);
        this.type = entity.getType();
        this.level = entity.level;
        this.dimensions = this.type.getDimensions();
        this.position = entity.position();
        this.blockPosition = entity.blockPosition();
        this.yRot = entity.yRot;
        this.horizontalCollision = entity.horizontalCollision;
        this.verticalCollision = entity.verticalCollision;
//        this.xOld = entity.xOld;
//        this.yOld = entity.yOld;
//        this.zOld = entity.zOld;
        this.noPhysics = entity.noPhysics;
        this.eyeHeight = entity.getEyeHeight();
//        this.xo = entity.xo;
//        this.yo = entity.yo;
//        this.zo = entity.yo;
    }

    public EntityType<?> getType() {
        return this.type;
    }

    public Vec3 getDeltaMovement() {
        return this.deltaMovement;
    }

    public static double getHorizontalDistanceSqr(Vec3 vec3) {
        return vec3.x * vec3.x + vec3.z * vec3.z;
    }

    public void setDeltaMovement(Vec3 vec3) {
        this.deltaMovement = vec3;
    }

    public double getX(double d) {
        return this.position.x + (double) this.getBbWidth() * d;
    }

    public double getY(double d) {
        return this.position.y + (double) this.getBbHeight() * d;
    }

    public double getZ(double d) {
        return this.position.z + (double) this.getBbWidth() * d;
    }

    public final double getX() {
        return this.position.x;
    }

    public final double getY() {
        return this.position.y;
    }

    public final double getZ() {
        return this.position.z;
    }

    public double getEyeY() {
        return this.position.y + (double) this.eyeHeight;
    }

    public final float getEyeHeight() {
        return this.eyeHeight;
    }

    protected float getEyeHeight(Pose pose, EntityDimensions entityDimensions) {
        return entityDimensions.height * 0.85F;
    }

    public final float getBbWidth() {
        return this.dimensions.width;
    }

    public final float getBbHeight() {
        return this.dimensions.height;
    }

    public void moveRelative(float f, Vec3 vec3) {
        Vec3 vec32 = getInputVector(vec3, f, this.yRot);
        this.setDeltaMovement(this.getDeltaMovement().add(vec32));
    }

    private static Vec3 getInputVector(Vec3 vec3, float f, float g) {
        double d = vec3.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        } else {
            Vec3 vec32 = (d > (double) 1.0F ? vec3.normalize() : vec3).scale((double) f);
            float h = Mth.sin(g * ((float) Math.PI / 180F));
            float i = Mth.cos(g * ((float) Math.PI / 180F));
            return new Vec3(vec32.x * (double) i - vec32.z * (double) h, vec32.y, vec32.z * (double) i + vec32.x * (double) h);
        }
    }

    public void move(MoverType moverType, Vec3 vec3) {
        if (this.noPhysics) {
//            System.out.println("no physics");
            this.setBoundingBox(this.getBoundingBox().move(vec3));
            this.setLocationFromBoundingbox();
        } else {
//            if (moverType == MoverType.PISTON) {
//                vec3 = this.limitPistonMovement(vec3);
//                if (vec3.equals(Vec3.ZERO)) {
//                    return;
//                }
//            }
//
//            this.level.getProfiler().push("move");
//            if (this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7) {
//                vec3 = vec3.multiply(this.stuckSpeedMultiplier);
//                this.stuckSpeedMultiplier = Vec3.ZERO;
//                this.setDeltaMovement(Vec3.ZERO);
//            }
//
//            vec3 = this.maybeBackOffFromEdge(vec3, moverType);
//            Vec3 vec32 = this.collide(vec3);
//            if (vec32.lengthSqr() > 1.0E-7) {
//                this.setBoundingBox(this.getBoundingBox().move(vec32));
//                this.setLocationFromBoundingbox();
//            }
//
//            this.level.getProfiler().pop();
//            this.level.getProfiler().push("rest");
//            this.horizontalCollision = !Mth.equal(vec3.x, vec32.x) || !Mth.equal(vec3.z, vec32.z);
//            this.verticalCollision = vec3.y != vec32.y;
//            this.onGround = this.verticalCollision && vec3.y < (double) 0.0F;
//            BlockPos blockPos = this.getOnPos();
//            BlockState blockState = this.level.getBlockState(blockPos);
//            this.checkFallDamage(vec32.y, this.onGround, blockState, blockPos);
//            Vec3 vec33 = this.getDeltaMovement();
//            if (vec3.x != vec32.x) {
//                this.setDeltaMovement((double) 0.0F, vec33.y, vec33.z);
//            }
//
//            if (vec3.z != vec32.z) {
//                this.setDeltaMovement(vec33.x, vec33.y, (double) 0.0F);
//            }
//
//            Block block = blockState.getBlock();
//            if (vec3.y != vec32.y) {
//                block.updateEntityAfterFallOn(this.level, this);
//            }
//
//            if (this.onGround && !this.isSteppingCarefully()) {
//                block.stepOn(this.level, blockPos, this);
//            }
//
//            if (this.isMovementNoisy() && !this.isPassenger()) {
//                double d = vec32.x;
//                double e = vec32.y;
//                double f = vec32.z;
//                if (!block.is(BlockTags.CLIMBABLE)) {
//                    e = (double) 0.0F;
//                }
//
//                this.walkDist = (float) ((double) this.walkDist + (double) Mth.sqrt(getHorizontalDistanceSqr(vec32)) * 0.6);
//                this.moveDist = (float) ((double) this.moveDist + (double) Mth.sqrt(d * d + e * e + f * f) * 0.6);
//                if (this.moveDist > this.nextStep && !blockState.isAir()) {
//                    this.nextStep = this.nextStep();
//                    if (this.isInWater()) {
//                        Entity entity = this.isVehicle() && this.getControllingPassenger() != null ? this.getControllingPassenger() : this;
//                        float g = entity == this ? 0.35F : 0.4F;
//                        Vec3 vec34 = entity.getDeltaMovement();
//                        float h = Mth.sqrt(vec34.x * vec34.x * (double) 0.2F + vec34.y * vec34.y + vec34.z * vec34.z * (double) 0.2F) * g;
//                        if (h > 1.0F) {
//                            h = 1.0F;
//                        }
//
//                        this.playSwimSound(h);
//                    } else {
//                        this.playStepSound(blockPos, blockState);
//                    }
//                } else if (this.moveDist > this.nextFlap && this.makeFlySound() && blockState.isAir()) {
//                    this.nextFlap = this.playFlySound(this.moveDist);
//                }
//            }
//
//            try {
//                this.isTouchingLava = false;
//                this.checkInsideBlocks();
//            } catch (Throwable throwable) {
//                CrashReport crashReport = CrashReport.forThrowable(throwable, "Checking entity block collision");
//                CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being checked for collision");
//                this.fillCrashReportCategory(crashReportCategory);
//                throw new ReportedException(crashReport);
//            }
//
//            float i = this.getBlockSpeedFactor();
//            this.setDeltaMovement(this.getDeltaMovement().multiply((double) i, (double) 1.0F, (double) i));
//            if (this.level.getBlockStatesIfLoaded(this.getBoundingBox().deflate(0.001)).noneMatch((blockStatex) -> blockStatex.is(BlockTags.FIRE) || blockStatex.is(Blocks.LAVA)) && this.remainingFireTicks <= 0) {
//                this.setRemainingFireTicks(-this.getFireImmuneTicks());
//            }
//
//            if (this.isInWaterRainOrBubble() && this.isOnFire()) {
//                this.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
//                this.setRemainingFireTicks(-this.getFireImmuneTicks());
//            }
//
//            this.level.getProfiler().pop();

        }
    }

    public void setBoundingBox(AABB aABB) {this.bb = aABB;}
    public AABB getBoundingBox() {return this.bb;}
    public void setLocationFromBoundingbox() {
        AABB aABB = this.getBoundingBox();
        this.setPosRaw((aABB.minX + aABB.maxX) / (double)2.0F, aABB.minY, (aABB.minZ + aABB.maxZ) / (double)2.0F);
    }
    public void setPosRaw(double d, double e, double f) {
        if (this.position.x != d || this.position.y != e || this.position.z != f) {
            this.position = new Vec3(d, e, f);
            int i = Mth.floor(d);
            int j = Mth.floor(e);
            int k = Mth.floor(f);
            if (i != this.blockPosition.getX() || j != this.blockPosition.getY() || k != this.blockPosition.getZ()) {
                this.blockPosition = new BlockPos(i, j, k);
            }

//            this.movedSinceLastChunkCheck = true;
        }

    }
    protected Vec3 maybeBackOffFromEdge(Vec3 vec3, MoverType moverType) {
        return vec3;
    }
    public void setPos(double d, double e, double f) {
        this.setPosRaw(d, e, f);
        float g = this.dimensions.width / 2.0F;
        float h = this.dimensions.height;
        this.setBoundingBox(new AABB(d - (double)g, e, f - (double)g, d + (double)g, e + (double)h, f + (double)g));
    }

    public void baseTick() {
        // excluded possibilities
        /*
        * passenger system
        * nether portal
        * fluids
        * on fire
        * y< -64
        * */
//        this.level.getProfiler().push("entityBaseTick");
//        if (this.isPassenger() && this.getVehicle().removed) {
//            this.stopRiding();
//        }
//
//        if (this.boardingCooldown > 0) {
//            this.boardingCooldown--;
//        }

//        this.walkDistO = this.walkDist;
//        this.xRotO = this.xRot;
        this.yRotO = this.yRot;
//        this.handleNetherPortal();
//        if (this.canSpawnSprintParticle()) {
//            this.spawnSprintParticle();
//        }

//        this.updateInWaterStateAndDoFluidPushing();
//        this.updateFluidOnEyes();
//        this.updateSwimming();
//        if (this.level.isClientSide) {
//            this.clearFire();
//        } else if (this.remainingFireTicks > 0) {
//            if (this.fireImmune()) {
//                this.setRemainingFireTicks(this.remainingFireTicks - 4);
//                if (this.remainingFireTicks < 0) {
//                    this.clearFire();
//                }
//            } else {
//                if (this.remainingFireTicks % 20 == 0) {
//                    this.hurt(DamageSource.ON_FIRE, 1.0F);
//                }
//
//                this.setRemainingFireTicks(this.remainingFireTicks - 1);
//            }
//        }

//        if (this.isInLava()) {
//            this.lavaHurt();
//            this.fallDistance *= 0.5F;
//        }

//        if (this.getY() < -64.0) {
//            this.outOfWorld();
//        }

//        if (!this.level.isClientSide) {
//            this.setSharedFlag(0, this.remainingFireTicks > 0);
//        }

        this.firstTick = false;
//        this.level.getProfiler().pop();
    }
    public void tick() {
//        if (!this.level.isClientSide) {
//            this.setSharedFlag(6, this.isGlowing());
//        }

        this.baseTick();
    }
    public Vec3 position() {return this.position;}
    public boolean ignoreExplosion() {return false;}
    public double distanceToSqr(Vec3 vec3) {
        double d = this.getX() - vec3.x;
        double e = this.getY() - vec3.y;
        double f = this.getZ() - vec3.z;
        return d * d + e * e + f * f;
    }
    public boolean hurt(DamageSource damageSource, float f) {
        if (this.isInvulnerableTo(damageSource)) {
            return false;
        } else {
            this.markHurt();
            return false;
        }
    }
    public boolean isInvulnerableTo(DamageSource damageSource) {
        return this.invulnerable && damageSource != DamageSource.OUT_OF_WORLD && !damageSource.isCreativePlayer();
    }
    protected void markHurt() {
        this.hurtMarked = true;
    }

    public boolean isDescending() {
        return this.isShiftKeyDown();
    }
    public boolean isShiftKeyDown() {
//        return this.getSharedFlag(1);
        return false;
    }
}
