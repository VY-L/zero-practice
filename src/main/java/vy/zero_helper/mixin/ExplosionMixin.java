package vy.zero_helper.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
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
            String message = "Explosion at (" + this.x + ", " + this.y + ", " + this.z + ") with radius " + this.radius + " affected entity: " + entity.getName().getString();
            System.out.println(message);
        }
    }
    @WrapMethod(method = "getSeenPercent")
    private static float getSeenPercent(Vec3 vec3, Entity entity, Operation<Float> original) {
        float result = original.call(vec3,entity);
        if (entity instanceof EnderDragon) {
            System.out.println("calculating seen percent for EnderDragon: " + result);

        }
        return result;
    }
}
