package vy.zero_helper.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import vy.zero_helper.ZeroHelper;
import vy.zero_helper.dragonSimulation.DragonSimulation;

import static net.minecraft.commands.Commands.*;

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
        return root;
    }
}
