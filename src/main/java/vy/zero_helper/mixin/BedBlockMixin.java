package vy.zero_helper.mixin;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vy.zero_helper.ZeroHelper;
import vy.zero_helper.dragonSimulation.BedTimeSolver;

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

        BlockState pillowState = serverLevel.getBlockState(pillowPos);
        BlockState baseState = serverLevel.getBlockState(basePos);
        serverLevel.setBlock(basePos, Blocks.AIR.defaultBlockState(), 3);
        serverLevel.setBlock(pillowPos, Blocks.AIR.defaultBlockState(), 3);



        BedTimeSolver solver = new BedTimeSolver(serverLevel, dragon, blockPos, pillowPos, player);

        solver.solve(40);
        ZeroHelper.bedTimeSolver = solver;


        serverLevel.setBlock(basePos, baseState, 3);
        serverLevel.setBlock(pillowPos, pillowState, 3);
//        ctx.getSource().sendSuccess(new TextComponent("Created"), true);

    }
}
