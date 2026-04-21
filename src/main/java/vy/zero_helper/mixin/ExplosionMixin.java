package vy.zero_helper.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Explosion.class)
public class ExplosionMixin {
    @Shadow
    Level level;
    @Shadow
    Entity source;
    @Shadow
    float radius;
    @Shadow
    double x,y,z;

    @Inject(method = "explode", at=@At("HEAD"))
    private void onExplode(CallbackInfo ci)
    {

        float q = this.radius * 2.0F;
        int k = Mth.floor(this.x - q - 1.0);
        int lx = Mth.floor(this.x + q + 1.0);
        int r = Mth.floor(this.y - q - 1.0);
        int s = Mth.floor(this.y + q + 1.0);
        int t = Mth.floor(this.z - q - 1.0);
        int u = Mth.floor(this.z + q + 1.0);
        List<Entity> list = this.level.getEntities(this.source, new AABB(k, r, t, lx, s, u));
        for (Entity entity : list) {
            Vec3 vec3 = new Vec3(this.x, this.y, this.z);
            if (!entity.ignoreExplosion()) {
                double w = Mth.sqrt(entity.distanceToSqr(vec3)) / q;
                if (w <= 1.0) {
                    double x = entity.getX() - this.x;
                    double y = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - this.y;
                    double z = entity.getZ() - this.z;
                    double aa = Mth.sqrt(x * x + y * y + z * z);
                    if (aa != 0.0) {
                        double ab = Explosion.getSeenPercent(vec3, entity);
                        double ac = (1.0 - w) * ab;
                        String name = "unknown entity";
                        if(entity instanceof EnderDragonPart) {
                            name = ((EnderDragonPart) entity).name;
                        }
                        if(entity instanceof  EnderDragon) {
                            name = "dragon";
                        }
                        String message = "Explosion at (" + this.x + ", " + this.y + ", " + this.z + "), damage=" + (int)((ac * ac + ac) / 2.0 * 7.0 * q + 1.0) + " on " + name;
                        System.out.println(message);
                    }
                }
            }
        }
    }

    @WrapMethod(method = "getSeenPercent")
    private static float getSeenPercent(Vec3 vec3, Entity entity, Operation<Float> original) {
        float result = original.call(vec3,entity);
        if (entity instanceof EnderDragon) {
            System.out.println("calculating seen percent for EnderDragon: " + result);

        }
        if(entity instanceof EnderDragon) {
            AABB aABB = entity.getBoundingBox();
            double d = 1.0 / ((aABB.maxX - aABB.minX) * 2.0 + 1.0)*3;
            double e = 1.0 / ((aABB.maxY - aABB.minY) * 2.0 + 1.0)*3;
            double f = 1.0 / ((aABB.maxZ - aABB.minZ) * 2.0 + 1.0)*3;
            double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
            double h = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
            if (!(d < 0.0) && !(e < 0.0) && !(f < 0.0)) {
                int i = 0;
                int j = 0;

                for (float k = 0.0F; k <= 1.0F; k = (float) (k + d)) {
                    for (float l = 0.0F; l <= 1.0F; l = (float) (l + e)) {
                        for (float m = 0.0F; m <= 1.0F; m = (float) (m + f)) {
                            double n = Mth.lerp((double) k, aABB.minX, aABB.maxX);
                            double o = Mth.lerp((double) l, aABB.minY, aABB.maxY);
                            double p = Mth.lerp((double) m, aABB.minZ, aABB.maxZ);
                            Vec3 vec32 = new Vec3(n + g, o, p + h);
                            if (entity.level.clip(new ClipContext(vec32, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS) {
                                i++;
                            }

                            j++;
                        }
                    }
                }

                System.out.println("simplified seen percent for EnderDragon: " + (float) i / (float) j);
            }
        }

        return result;
    }
}
