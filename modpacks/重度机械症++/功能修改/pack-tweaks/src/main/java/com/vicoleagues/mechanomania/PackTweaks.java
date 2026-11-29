package com.vicoleagues.mechanomania;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(PackTweaks.ID)
public final class PackTweaks {
    public static final String ID = "mechanomania_tweaks";

    public PackTweaks() {
        // Snapshot after Foxdream's NORMAL-priority cleanup. Rebase before its
        // NORMAL-priority restore and before Entity.load reads the item NBT.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MaidStorageEvents::store);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, MaidStorageEvents::release);
    }
}
