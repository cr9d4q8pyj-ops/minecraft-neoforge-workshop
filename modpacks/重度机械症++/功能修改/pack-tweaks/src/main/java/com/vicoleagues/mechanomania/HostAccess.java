package com.vicoleagues.mechanomania;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public final class HostAccess {
    private HostAccess() {}

    public static boolean canEditServer(CommandSourceStack source) {
        // OP status is deliberately irrelevant. Match the integrated server's
        // actual world owner, not a display name or permission level.
        return source.getEntity() instanceof ServerPlayer player
            && source.getServer().isSingleplayerOwner(player.getGameProfile());
    }
}
