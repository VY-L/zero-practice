package vy.zero_helper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vy.zero_helper.ZeroHelper;

@Mixin(MinecraftServer.class)
public class ServerStartMixin {
    @WrapOperation(
            method = "runServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;initServer()Z"
            )
    )
    private boolean registerCommands(MinecraftServer instance, Operation<Boolean> original) {
        boolean ret = original.call(instance);
        MinecraftServer server = (MinecraftServer) (Object) this;
        CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
        dispatcher.register(ZeroHelper.COMMAND_MANAGER.tree());
        return ret;
    }
}
