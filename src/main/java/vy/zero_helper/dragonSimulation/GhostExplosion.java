package vy.zero_helper.dragonSimulation;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class GhostExplosion {
//    private final boolean fire;
//    private final Explosion.BlockInteraction blockInteraction;
//    private final Random random = new Random();
    private final LevelReader level;
    public final double x;
    public final double y;
    public final double z;
    @Nullable
    private final Entity source;
    public final float radius;
//    private final DamageSource damageSource;
    private final ExplosionDamageCalculator damageCalculator;
    private final List<BlockPos> toBlow = Lists.<BlockPos>newArrayList();
    private static EnderDragon dragon;
//    private final Map<Player, Vec3> hitPlayers = Maps.<Player, Vec3>newHashMap();
    public GhostExplosion(
            LevelReader level,
            @Nullable Entity entity,
            @Nullable DamageSource damageSource,
            @Nullable ExplosionDamageCalculator explosionDamageCalculator,
            double d,
            double e,
            double f,
            float rad,
//            boolean bl,
//            Explosion.BlockInteraction blockInteraction
            EnderDragon dragon
    ) {
        this.level = level;
        this.source = entity;
        this.radius = rad;
        this.x = d;
        this.y = e;
        this.z = f;
//        this.fire = bl;
//        this.blockInteraction = blockInteraction;
//        this.damageSource = damageSource == null ? DamageSource.explosion(this) : damageSource;
        this.damageCalculator = explosionDamageCalculator == null ? this.makeDamageCalculator(entity) : explosionDamageCalculator;
        this.dragon = dragon;
    }

    private ExplosionDamageCalculator makeDamageCalculator(@Nullable Entity entity) {
//        return (ExplosionDamageCalculator)(entity == null ? DefaultExplosionDamageCalculator.INSTANCE : new EntityBasedExplosionDamageCalculator(entity));
        return DefaultExplosionDamageCalculator.INSTANCE;
    }

    public static float getSeenPercent(Vec3 vec3, GhostEntity entity) {
        AABB aABB = entity.getBoundingBox();
        double d = 1.0 / ((aABB.maxX - aABB.minX) * 2.0 + 1.0);
        double e = 1.0 / ((aABB.maxY - aABB.minY) * 2.0 + 1.0);
        double f = 1.0 / ((aABB.maxZ - aABB.minZ) * 2.0 + 1.0);
        double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        double h = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
        System.out.println("g: " + g + "    h: " + h);
        if (!(d < 0.0) && !(e < 0.0) && !(f < 0.0)) {
            int i = 0;
            int j = 0;

            for (float k = 0.0F; k <= 1.0F; k = (float)(k + d)) {
                for (float l = 0.0F; l <= 1.0F; l = (float)(l + e)) {
                    for (float m = 0.0F; m <= 1.0F; m = (float)(m + f)) {
                        double n = Mth.lerp((double)k, aABB.minX, aABB.maxX);
                        if(l == 0.0F && m == 0.0F) {
//                            System.out.println("n:" + n+g);
                        }
                        double o = Mth.lerp((double)l, aABB.minY, aABB.maxY);
                        double p = Mth.lerp((double)m, aABB.minZ, aABB.maxZ);
                        Vec3 vec32 = new Vec3(n + g, o, p + h);
                        if (dragon.level.clip(new ClipContext(vec32, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, dragon)).getType() == HitResult.Type.MISS) {
                            i++;
                        }

                        j++;
                    }
                }
            }

            return (float)i / j;
        } else {
            return 0.0F;
        }
    }

    public void explode(GhostDragon dragon) {
////        Set<BlockPos> set = Sets.<BlockPos>newHashSet();
////        int i = 16;
//
////        for (int j = 0; j < 16; j++) {
////            for (int k = 0; k < 16; k++) {
////                for (int l = 0; l < 16; l++) {
////                    if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
////                        double d = j / 15.0F * 2.0F - 1.0F;
////                        double e = k / 15.0F * 2.0F - 1.0F;
////                        double f = l / 15.0F * 2.0F - 1.0F;
////                        double g = Math.sqrt(d * d + e * e + f * f);
////                        d /= g;
////                        e /= g;
////                        f /= g;
////                        float h = this.radius * (0.7F + this.level.random.nextFloat() * 0.6F);
////                        double m = this.x;
////                        double n = this.y;
////                        double o = this.z;
////
////                        for (float p = 0.3F; h > 0.0F; h -= 0.22500001F) {
////                            BlockPos blockPos = new BlockPos(m, n, o);
////                            BlockState blockState = this.level.getBlockState(blockPos);
////                            FluidState fluidState = this.level.getFluidState(blockPos);
////                            Optional<Float> optional = this.damageCalculator.getBlockExplosionResistance(this, this.level, blockPos, blockState, fluidState);
////                            if (optional.isPresent()) {
////                                h -= (optional.get() + 0.3F) * 0.3F;
////                            }
////
////                            if (h > 0.0F && this.damageCalculator.shouldBlockExplode(this, this.level, blockPos, blockState, h)) {
////                                set.add(blockPos);
////                            }
////
////                            m += d * 0.3F;
////                            n += e * 0.3F;
////                            o += f * 0.3F;
////                        }
////                    }
////                }
////            }
////        }
//
////        this.toBlow.addAll(set);
        float q = this.radius * 2.0F;
//        int k = Mth.floor(this.x - q - 1.0);
//        int lx = Mth.floor(this.x + q + 1.0);
//        int r = Mth.floor(this.y - q - 1.0);
//        int s = Mth.floor(this.y + q + 1.0);
//        int t = Mth.floor(this.z - q - 1.0);
//        int u = Mth.floor(this.z + q + 1.0);
//        List<Entity> list = this.level.getEntities(this.source, new AABB(k, r, t, lx, s, u));
        ArrayList<GhostEntity> list = new ArrayList<GhostEntity>();
        list.add(dragon);
//        list.add(dragon.head);
//        list.add(dragon.neck);
//        list.add(dragon.body);
//        list.add(dragon.tail1);
//        list.add(dragon.tail2);
//        list.add(dragon.tail3);
//        list.add(dragon.wing1);
//        list.add(dragon.wing2);

        Vec3 vec3 = new Vec3(this.x, this.y, this.z);
//
        for (int v = 0; v < list.size(); v++) {
            System.out.println("l" + v);
            GhostEntity entity = (GhostEntity)list.get(v);
            if (!entity.ignoreExplosion()) {
                double w = Mth.sqrt(entity.distanceToSqr(vec3)) / q;
                if (w <= 1.0) {
                    double x = entity.getX() - this.x;
//                    double y = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - this.y;
                    double y = (false ? entity.getY() : entity.getEyeY()) - this.y;
                    double z = entity.getZ() - this.z;
                    double aa = Mth.sqrt(x * x + y * y + z * z);
                    if (aa != 0.0) {
                        x /= aa;
                        y /= aa;
                        z /= aa;
                        double ab = getSeenPercent(vec3, entity);
                        double ac = (1.0 - w) * ab;
                        entity.hurt(this.getDamageSource(), (int)((ac * ac + ac) / 2.0 * 7.0 * q + 1.0));
                        double ad = ac;
                        if (entity instanceof GhostLivingEntity) {
//                            ad = ProtectionEnchantment.getExplosionKnockbackAfterDampener((GhostLivingEntity)entity, ac);
                            ad=ac;
                        }
                        System.out.println("Ghost calculated ad:" + ad + " x" + x + " y" + y + " z" + z);
                        System.out.println(entity.getDeltaMovement());
                        entity.setDeltaMovement(entity.getDeltaMovement().add(x * ad, y * ad, z * ad));
                        System.out.println(entity.getDeltaMovement());
//                        if (entity instanceof Player) {
//                            Player player = (Player)entity;
//                            if (!player.isSpectator() && (!player.isCreative() || !player.abilities.flying)) {
//                                this.hitPlayers.put(player, new Vec3(x * ac, y * ac, z * ac));
//                            }
//                        }
                    }
                }
            }
        }
    }
    public DamageSource getDamageSource() {
//        return this.damageSource;
        return null;
    }
}
