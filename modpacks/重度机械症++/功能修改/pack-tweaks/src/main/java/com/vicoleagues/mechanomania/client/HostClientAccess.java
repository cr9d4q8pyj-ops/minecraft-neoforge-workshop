package com.vicoleagues.mechanomania.client;

import net.minecraft.client.Minecraft;

public final class HostClientAccess {
    private HostClientAccess() {}

    public static boolean canEdit() {
        Minecraft client = Minecraft.getInstance();
        return client != null && client.player != null
            && client.hasSingleplayerServer() && client.getSingleplayerServer() != null
            && client.getSingleplayerServer().isSingleplayerOwner(client.player.getGameProfile());
    }
}
