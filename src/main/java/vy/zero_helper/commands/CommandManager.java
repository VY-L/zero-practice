package vy.zero_helper.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.core.jmx.Server;
import vy.zero_helper.ZeroHelper;
import vy.zero_helper.dragonSimulation.DragonSimulation;
import vy.zero_helper.dragonSimulation.GhostExplosion;

import static net.minecraft.commands.Commands.*;
import static net.minecraft.world.level.block.BedBlock.PART;
import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public class CommandManager {

    public LiteralArgumentBuilder<CommandSourceStack> tree() {
//        var test = literal("test")
//                .then(literal("clear").executes(this::cmd_clear))
//                .then(literal("chat").executes(ctx -> {
//                    var player = ctx.getSource().getPlayer();
//                    player.sendMessage(new TextComponent("Test chat message command executed!"), ChatType.CHAT, player.getUuid());
//                    return 1;
//                }))
//                .then(literal("system").executes(ctx -> {
//                    var player = ctx.getSource().getPlayer();
//                    player.sendMessage(new TextComponent("Test system message command executed!"), ChatType.SYSTEM, Util.NIL_UUID);
//                    return 1;
//                }))
//                .then(literal("info").executes(ctx -> {
//                    var player = ctx.getSource().getPlayer();
//                    player.sendMessage(new TextComponent("Test info message command executed!"), ChatType.GAME_INFO, player.getUuid());
//                    return 1;
//                }))
//                .then(literal("feedback").executes(ctx -> {
//                    ctx.getSource().sendSuccess(new TextComponent("Test info message command executed!"), false);
//                    return 1;
//                }))
//                .executes(ctx -> {
//                    var src = ctx.getSource();
//                    String uuid = src.getEntityOrThrow().getUuidAsString();
//                    src.sendSuccess(new TextComponent(uuid), true);
//                    return 1;
//                })
//                ;
        LiteralArgumentBuilder<CommandSourceStack> root = literal("zero");
        root.then(literal("verify").then(argument("ticks", IntegerArgumentType.integer(1)).executes(
                ctx -> {
                    if (ctx.getSource().getLevel() instanceof ServerLevel) {

                        ServerLevel level = ctx.getSource().getLevel();
                        EnderDragon dragon = level.getDragons().get(0);
                        ZeroHelper.dragonSimulation = new DragonSimulation(dragon);
                        ZeroHelper.dragonSimulation.runSimulations(ctx.getArgument("ticks", Integer.class));
                        ctx.getSource().sendSuccess(new TextComponent("Created"), true);
                    }
                    return 1;
                })
        ));
        root.then(literal("bed").executes(this::cmd_bed_pred_test));
        return root;
    }
    private int cmd_bed_pred_test(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        if (ctx.getSource().getLevel() instanceof ServerLevel) {
            ServerLevel serverLevel = ctx.getSource().getLevel();
            EnderDragon dragon = serverLevel.getDragons().get(0);
            ZeroHelper.dragonSimulation = new DragonSimulation(dragon);

            Player player = ctx.getSource().getPlayerOrException();
            Vec3 from = player.getEyePosition(1.0F);
            Vec3 look = player.getLookAngle();
            Vec3 to = from.add(look.scale(5.0)); // reach distance (5 = survival default)

            ClipContext cctx = new ClipContext(
                    from,
                    to,
                    ClipContext.Block.OUTLINE,
                    ClipContext.Fluid.NONE,
                    player
            );

            HitResult result = player.level.clip(cctx);

            if (!(result instanceof BlockHitResult)) return 0;
            BlockHitResult blockHit = (BlockHitResult) result;
            BlockPos pos = blockHit.getBlockPos();
            if(!serverLevel.getBlockState(pos).is(Blocks.WHITE_BED)) {
                ctx.getSource().sendSuccess(new TextComponent("No bed detected at " + pos), true);
                return 1;
            }
            BlockState blockState = serverLevel.getBlockState(pos);
            BlockPos pillowPos;
            if (blockState.getValue(PART) != BedPart.HEAD) {
                Direction d = blockState.getValue(FACING);
                pillowPos = pos.relative(d);
            }
            else
                pillowPos = pos;
            BlockPos basePos = pillowPos.relative(blockState.getValue(FACING).getOpposite());
            BlockState pillowState = serverLevel.getBlockState(pillowPos);
            BlockState baseState = serverLevel.getBlockState(basePos);
            serverLevel.setBlock(basePos, Blocks.AIR.defaultBlockState(), 3);
            serverLevel.setBlock(pillowPos, Blocks.AIR.defaultBlockState(), 3);

            GhostExplosion explosion = new GhostExplosion(serverLevel, null, null, null, pillowPos.getX() + 0.5, pillowPos.getY() + 0.5, pillowPos.getZ() + 0.5, 5.0F,dragon);
            ZeroHelper.dragonSimulation.registerExplosion(3, explosion);
            ZeroHelper.dragonSimulation.runSimulations(20);

            serverLevel.setBlock(basePos, baseState, 3);
            serverLevel.setBlock(pillowPos, pillowState, 3);
            ctx.getSource().sendSuccess(new TextComponent("Created"), true);
        }
        return 1;
    }

}
