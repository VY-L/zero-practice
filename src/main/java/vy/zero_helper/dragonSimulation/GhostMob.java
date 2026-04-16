package vy.zero_helper.dragonSimulation;

import com.google.common.collect.Maps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Map;

public class GhostMob extends GhostLivingEntity{
//    private static final EntityDataAccessor<Byte> DATA_MOB_FLAGS_ID;
//    public int ambientSoundTime;
//    protected int xpReward;
//    protected LookControl lookControl;
//    protected MoveControl moveControl;
//    protected JumpControl jumpControl;
//    private final BodyRotationControl bodyRotationControl;
//    protected PathNavigation navigation;
//    protected final GoalSelector goalSelector;
//    protected final GoalSelector targetSelector;
//    private LivingEntity target;
//    private final Sensing sensing;
//    private final NonNullList<ItemStack> handItems;
//    protected final float[] handDropChances;
//    private final NonNullList<ItemStack> armorItems;
//    protected final float[] armorDropChances;
//    private boolean canPickUpLoot;
//    private boolean persistenceRequired;
//    private final Map<BlockPathTypes, Float> pathfindingMalus;
//    private ResourceLocation lootTable;
//    private long lootTableSeed;
//    @Nullable
//    private Entity leashHolder;
//    private int delayedLeashHolderId;
//    @Nullable
//    private CompoundTag leashInfoTag;
//    private BlockPos restrictCenter;
//    private float restrictRadius;

    protected GhostMob(EntityType<? extends Mob> entityType, LevelReader level) {
        super(entityType, level);
//        this.handItems = NonNullList.withSize(2, ItemStack.EMPTY);
//        this.handDropChances = new float[2];
//        this.armorItems = NonNullList.withSize(4, ItemStack.EMPTY);
//        this.armorDropChances = new float[4];
//        this.pathfindingMalus = Maps.newEnumMap(BlockPathTypes.class);
//        this.restrictCenter = BlockPos.ZERO;
//        this.restrictRadius = -1.0F;
//        this.goalSelector = new GoalSelector(level.getProfilerSupplier());
//        this.targetSelector = new GoalSelector(level.getProfilerSupplier());
//        this.lookControl = new LookControl(this);
//        this.moveControl = new MoveControl(this);
//        this.jumpControl = new JumpControl(this);
//        this.bodyRotationControl = this.createBodyControl();
//        this.navigation = this.createNavigation(level);
//        this.sensing = new Sensing(this);
//        Arrays.fill(this.armorDropChances, 0.085F);
//        Arrays.fill(this.handDropChances, 0.085F);
//        if (level != null && !level.isClientSide) {
//            this.registerGoals();
//        }

    }
    protected GhostMob(Mob mob) {
        super(mob);
    }
    public boolean isNoAi(){return false;}

    @Override
    public ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {
//        switch (equipmentSlot.getType()) {
//            case HAND:
//                return this.handItems.get(equipmentSlot.getIndex());
//            case ARMOR:
//                return this.armorItems.get(equipmentSlot.getIndex());
//            default:
                return ItemStack.EMPTY;
//        }
    }
}
