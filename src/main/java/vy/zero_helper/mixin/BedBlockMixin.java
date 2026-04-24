package vy.zero_helper.mixin;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vy.zero_helper.ZeroHelper;
import vy.zero_helper.dragonSimulation.BedTimeSolver;
import vy.zero_helper.dragonSimulation.LowHeightPredictor;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

@Mixin(BedBlock.class)
public class BedBlockMixin {
    @Inject(method = "setPlacedBy", at=@At("RETURN"))
    private void onPlace(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack, CallbackInfo ci) {
        if (!(livingEntity instanceof Player)) return;
        Player player = (Player) livingEntity;
        if (!(level instanceof ServerLevel)) return;
        ServerLevel serverLevel = (ServerLevel) level;
        EnderDragon dragon = serverLevel.getDragons().get(0);
        if (dragon == null) {
            player.sendMessage(new TextComponent("Error: No ender dragon found"), Util.NIL_UUID);
            return;
        }
        Direction d = blockState.getValue(FACING);
        BlockPos pillowPos = blockPos.relative(d);
        BlockPos basePos = blockPos;
//
//        BedTimeSolver solver = new BedTimeSolver(serverLevel, dragon, blockPos, pillowPos, player);
//        solver.solve(60);
//        ZeroHelper.bedTimeSolver = solver;

        ZeroHelper.lowHeightPredictor = new LowHeightPredictor(serverLevel.getGameTime(), dragon, level, basePos, pillowPos);
        ZeroHelper.zeroTimingAnalyzer.explosionPosition = new Vec3(pillowPos.getX() + 0.5, pillowPos.getY()+0.5, pillowPos.getZ() + 0.5);
    }
    @Inject(method = "use", at=@At("HEAD"))
    private void onUse(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult, CallbackInfoReturnable<InteractionResult> cir)
    {

        if(Minecraft.getInstance().level == null) return;
//        ZeroHelper.bedTicks.add(Minecraft.getInstance().level.getGameTime());
        ZeroHelper.lowHeightPredictor.bedGone = true;
    }
}
