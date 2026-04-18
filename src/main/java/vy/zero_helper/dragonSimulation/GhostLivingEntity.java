package vy.zero_helper.dragonSimulation;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.Dynamic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.security.ProtectionDomain;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public abstract class GhostLivingEntity extends GhostEntity{
//
//    private static final UUID SPEED_MODIFIER_SPRINTING_UUID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
//    private static final UUID SPEED_MODIFIER_SOUL_SPEED_UUID = UUID.fromString("87f46a96-686f-4796-b035-22e16ee9e038");
//    private static final AttributeModifier SPEED_MODIFIER_SPRINTING;
//    protected static final EntityDataAccessor<Byte> DATA_LIVING_ENTITY_FLAGS;
//    private static final EntityDataAccessor<Float> DATA_HEALTH_ID;
//    private static final EntityDataAccessor<Integer> DATA_EFFECT_COLOR_ID;
//    private static final EntityDataAccessor<Boolean> DATA_EFFECT_AMBIENCE_ID;
//    private static final EntityDataAccessor<Integer> DATA_ARROW_COUNT_ID;
//    private static final EntityDataAccessor<Integer> DATA_STINGER_COUNT_ID;
//    private static final EntityDataAccessor<Optional<BlockPos>> SLEEPING_POS_ID;
//    protected static final EntityDimensions SLEEPING_DIMENSIONS;
//    private final AttributeMap attributes;
//    private final CombatTracker combatTracker = new CombatTracker(this);
//    private final Map<MobEffect, MobEffectInstance> activeEffects = Maps.newHashMap();
//    private final NonNullList<ItemStack> lastHandItemStacks;
//    private final NonNullList<ItemStack> lastArmorItemStacks;
//    public boolean swinging;
//    public InteractionHand swingingArm;
//    public int swingTime;
//    public int removeArrowTime;
//    public int removeStingerTime;
    public int hurtTime;
//    public int hurtDuration;
//    public float hurtDir;
//    public int deathTime;
//    public float oAttackAnim;
//    public float attackAnim;
//    protected int attackStrengthTicker;
//    public float animationSpeedOld;
//    public float animationSpeed;
//    public float animationPosition;
//    public final int invulnerableDuration;
//    public final float timeOffs;
//    public final float rotA;
    public float yBodyRot;
//    public float yBodyRotO;
//    public float yHeadRot;
//    public float yHeadRotO;
//    public float flyingSpeed;
//    @Nullable
//    protected Player lastHurtByPlayer;
//    protected int lastHurtByPlayerTime;
//    protected boolean dead;
//    protected int noActionTime;
//    protected float oRun;
//    protected float run;
//    protected float animStep;
//    protected float animStepO;
//    protected float rotOffs;
//    protected int deathScore;
//    protected float lastHurt;
//    protected boolean jumping;
//    public float xxa;
//    public float yya;
//    public float zza;
//    protected int lerpSteps;
//    protected double lerpX;
//    protected double lerpY;
//    protected double lerpZ;
//    protected double lerpYRot;
//    protected double lerpXRot;
//    protected double lyHeadRot;
//    protected int lerpHeadSteps;
//    private boolean effectsDirty;
//    @Nullable
//    private LivingEntity lastHurtByMob;
//    private int lastHurtByMobTimestamp;
//    private LivingEntity lastHurtMob;
//    private int lastHurtMobTimestamp;
//    private float speed;
//    private int noJumpDelay;
//    private float absorptionAmount;
//    protected ItemStack useItem;
//    protected int useItemRemaining;
//    protected int fallFlyTicks;
//    private BlockPos lastPos;
//    private Optional<BlockPos> lastClimbablePos;
//    private DamageSource lastDamageSource;
//    private long lastDamageStamp;
//    protected int autoSpinAttackTicks;
//    private float swimAmount;
//    private float swimAmountO;
//    protected Brain<?> brain;
    protected float health;
    protected GhostLivingEntity(EntityType<? extends LivingEntity> entityType, LevelReader level) {
        super(entityType, level);
//        this.lastHandItemStacks = NonNullList.withSize(2, ItemStack.EMPTY);
//        this.lastArmorItemStacks = NonNullList.withSize(4, ItemStack.EMPTY);
//        this.invulnerableDuration = 20;
//        this.flyingSpeed = 0.02F;
//        this.effectsDirty = true;
//        this.useItem = ItemStack.EMPTY;
//        this.lastClimbablePos = Optional.empty();
//        this.attributes = new AttributeMap(DefaultAttributes.getSupplier(entityType));
//        this.setHealth(this.getMaxHealth());
//        this.blocksBuilding = true;
//        this.rotA = (float)((Math.random() + (double)1.0F) * (double)0.01F);
//        this.reapplyPosition();
//        this.timeOffs = (float)Math.random() * 12398.0F;
//        this.yRot = (float)(Math.random() * (double)((float)Math.PI * 2F));
//        this.yHeadRot = this.yRot;
//        this.maxUpStep = 0.6F;
//        NbtOps nbtOps = NbtOps.INSTANCE;
//        this.brain = this.makeBrain(new Dynamic(nbtOps, nbtOps.createMap(ImmutableMap.of(nbtOps.createString("memories"), nbtOps.emptyMap()))));
    }
    protected GhostLivingEntity(LivingEntity entity) {
        super(entity);
        this.hurtTime = entity.hurtTime;
        this.yBodyRot = entity.yBodyRot;
        this.health = entity.getHealth();
    }
    public boolean isDeadOrDying() {
//        return this.getHealth() <= 0.0F;
        return false;
    }
    public float getHealth() {
//        return (Float)this.entityData.get(DATA_HEALTH_ID);
        return this.health;
    }

    @Override
    public void tick() {
        super.tick();
//        this.updatingUsingItem();
//        this.updateSwimAmount();
//        if (!this.level.isClientSide) {
//            int i = this.getArrowCount();
//            if (i > 0) {
//                if (this.removeArrowTime <= 0) {
//                    this.removeArrowTime = 20 * (30 - i);
//                }
//
//                this.removeArrowTime--;
//                if (this.removeArrowTime <= 0) {
//                    this.setArrowCount(i - 1);
//                }
//            }
//
//            int j = this.getStingerCount();
//            if (j > 0) {
//                if (this.removeStingerTime <= 0) {
//                    this.removeStingerTime = 20 * (30 - j);
//                }
//
//                this.removeStingerTime--;
//                if (this.removeStingerTime <= 0) {
//                    this.setStingerCount(j - 1);
//                }
//            }
//
//            this.detectEquipmentUpdates();
//            if (this.tickCount % 20 == 0) {
//                this.getCombatTracker().recheckStatus();
//            }
//
//            if (!this.glowing) {
//                boolean bl = this.hasEffect(MobEffects.GLOWING);
//                if (this.getSharedFlag(6) != bl) {
//                    this.setSharedFlag(6, bl);
//                }
//            }
//
//            if (this.isSleeping() && !this.checkBedExists()) {
//                this.stopSleeping();
//            }
//        }
//        System.out.println("tick");
        this.aiStep();
//        double d = this.getX() - this.xo;
//        double e = this.getZ() - this.zo;
//        float f = (float)(d * d + e * e);
//        float g = this.yBodyRot;
//        float h = 0.0F;
////        this.oRun = this.run;
//        float k = 0.0F;
//        if (f > 0.0025000002F) {
//            k = 1.0F;
//            h = (float)Math.sqrt(f) * 3.0F;
//            float l = (float) Mth.atan2(e, d) * (180.0F / (float)Math.PI) - 90.0F;
//            float m = Mth.abs(Mth.wrapDegrees(this.yRot) - l);
//            if (95.0F < m && m < 265.0F) {
//                g = l - 180.0F;
//            } else {
//                g = l;
//            }
//        }

//        if (this.attackAnim > 0.0F) {
//            g = this.yRot;
//        }
//
//        if (!this.onGround) {
//            k = 0.0F;
//        }
//
//        this.run = this.run + (k - this.run) * 0.3F;
//        this.level.getProfiler().push("headTurn");
//        h = this.tickHeadTurn(g, h);
//        this.level.getProfiler().pop();
//        this.level.getProfiler().push("rangeChecks");
//
//        while (this.yRot - this.yRotO < -180.0F) {
//            this.yRotO -= 360.0F;
//        }
//
//        while (this.yRot - this.yRotO >= 180.0F) {
//            this.yRotO += 360.0F;
//        }
//
//        while (this.yBodyRot - this.yBodyRotO < -180.0F) {
//            this.yBodyRotO -= 360.0F;
//        }
//
//        while (this.yBodyRot - this.yBodyRotO >= 180.0F) {
//            this.yBodyRotO += 360.0F;
//        }
//
//        while (this.xRot - this.xRotO < -180.0F) {
//            this.xRotO -= 360.0F;
//        }
//
//        while (this.xRot - this.xRotO >= 180.0F) {
//            this.xRotO += 360.0F;
//        }
//
//        while (this.yHeadRot - this.yHeadRotO < -180.0F) {
//            this.yHeadRotO -= 360.0F;
//        }
//
//        while (this.yHeadRot - this.yHeadRotO >= 180.0F) {
//            this.yHeadRotO += 360.0F;
//        }
//
//        this.level.getProfiler().pop();
//        this.animStep += h;
//        if (this.isFallFlying()) {
//            this.fallFlyTicks++;
//        } else {
//            this.fallFlyTicks = 0;
//        }

//        if (this.isSleeping()) {
//            this.xRot = 0.0F;
//        }
    }
    public void aiStep() {
//        if (this.noJumpDelay > 0) {
//            this.noJumpDelay--;
//        }
//
//        if (this.isControlledByLocalInstance()) {
//            this.lerpSteps = 0;
//            this.setPacketCoordinates(this.getX(), this.getY(), this.getZ());
//        }
//
//        if (this.lerpSteps > 0) {
//            double d = this.getX() + (this.lerpX - this.getX()) / this.lerpSteps;
//            double e = this.getY() + (this.lerpY - this.getY()) / this.lerpSteps;
//            double f = this.getZ() + (this.lerpZ - this.getZ()) / this.lerpSteps;
//            double g = Mth.wrapDegrees(this.lerpYRot - this.yRot);
//            this.yRot = (float)(this.yRot + g / this.lerpSteps);
//            this.xRot = (float)(this.xRot + (this.lerpXRot - this.xRot) / this.lerpSteps);
//            this.lerpSteps--;
//            this.setPos(d, e, f);
//            this.setRot(this.yRot, this.xRot);
//        } else if (!this.isEffectiveAi()) {
//            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
//        }
//
//        if (this.lerpHeadSteps > 0) {
//            this.yHeadRot = (float)(this.yHeadRot + Mth.wrapDegrees(this.lyHeadRot - this.yHeadRot) / this.lerpHeadSteps);
//            this.lerpHeadSteps--;
//        }
//
//        Vec3 vec3 = this.getDeltaMovement();
//        double h = vec3.x;
//        double i = vec3.y;
//        double j = vec3.z;
//        if (Math.abs(vec3.x) < 0.003) {
//            h = 0.0;
//        }
//
//        if (Math.abs(vec3.y) < 0.003) {
//            i = 0.0;
//        }
//
//        if (Math.abs(vec3.z) < 0.003) {
//            j = 0.0;
//        }
//
//        this.setDeltaMovement(h, i, j);
//        this.level.getProfiler().push("ai");
//        if (this.isImmobile()) {
//            this.jumping = false;
//            this.xxa = 0.0F;
//            this.zza = 0.0F;
//        } else if (this.isEffectiveAi()) {
//            this.level.getProfiler().push("newAi");
//            this.serverAiStep();
//            this.level.getProfiler().pop();
//        }
//
//        this.level.getProfiler().pop();
//        this.level.getProfiler().push("jump");
//        if (this.jumping && this.isAffectedByFluids()) {
//            double k;
//            if (this.isInLava()) {
//                k = this.getFluidHeight(FluidTags.LAVA);
//            } else {
//                k = this.getFluidHeight(FluidTags.WATER);
//            }
//
//            boolean bl = this.isInWater() && k > 0.0;
//            double l = this.getFluidJumpThreshold();
//            if (!bl || this.onGround && !(k > l)) {
//                if (!this.isInLava() || this.onGround && !(k > l)) {
//                    if ((this.onGround || bl && k <= l) && this.noJumpDelay == 0) {
//                        this.jumpFromGround();
//                        this.noJumpDelay = 10;
//                    }
//                } else {
//                    this.jumpInLiquid(FluidTags.LAVA);
//                }
//            } else {
//                this.jumpInLiquid(FluidTags.WATER);
//            }
//        } else {
//            this.noJumpDelay = 0;
//        }
//
//        this.level.getProfiler().pop();
//        this.level.getProfiler().push("travel");
//        this.xxa *= 0.98F;
//        this.zza *= 0.98F;
//        this.updateFallFlying();
//        AABB aABB = this.getBoundingBox();
//        this.travel(new Vec3(this.xxa, this.yya, this.zza));
//        this.level.getProfiler().pop();
//        this.level.getProfiler().push("push");
//        if (this.autoSpinAttackTicks > 0) {
//            this.autoSpinAttackTicks--;
//            this.checkAutoSpinAttack(aABB, this.getBoundingBox());
//        }
//
//        this.pushEntities();
//        this.level.getProfiler().pop();
//        if (!this.level.isClientSide && this.isSensitiveToWater() && this.isInWaterRainOrBubble()) {
//            this.hurt(DamageSource.DROWN, 1.0F);
//        }
    }
    public ItemStack getMainHandItem() {
        return this.getItemBySlot(EquipmentSlot.MAINHAND);
    }
    public abstract ItemStack getItemBySlot(EquipmentSlot equipmentSlot);
    public boolean canStandOnFluid(Fluid fluid) {
        return false;
    }


}
