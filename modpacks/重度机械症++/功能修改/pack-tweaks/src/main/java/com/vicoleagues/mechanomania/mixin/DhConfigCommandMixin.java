package com.vicoleagues.mechanomania.mixin;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.vicoleagues.mechanomania.HostAccess;
import net.minecraft.commands.CommandSourceStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "com.seibel.distanthorizons.common.commands.CommandInitializer_neoforge", remap = false)
public abstract class DhConfigCommandMixin {
    @ModifyArg(method = "initCommands", index = 0, at = @At(value = "INVOKE", target =
        "Lcom/mojang/brigadier/CommandDispatcher;register(Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/tree/LiteralCommandNode;"))
    private LiteralArgumentBuilder<CommandSourceStack> mechanomania$hostOnlyCommand(
            LiteralArgumentBuilder<CommandSourceStack> command) {
        var upstreamRequirement = command.getRequirement();
        return command.requires(source -> upstreamRequirement.test(source) && HostAccess.canEditServer(source));
    }
}
