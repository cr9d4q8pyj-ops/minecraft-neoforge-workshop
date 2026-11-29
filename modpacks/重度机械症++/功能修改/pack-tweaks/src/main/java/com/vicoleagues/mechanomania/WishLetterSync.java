package com.vicoleagues.mechanomania;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class WishLetterSync {
    private WishLetterSync() {}

    /** Old paper copies must display the resumed quest's extended deadline. */
    public static CompoundTag current(CompoundTag letter) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread() || !letter.hasUUID("Maid") || !letter.hasUUID("Id")) {
            return letter;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Entity maid = level.getEntity(letter.getUUID("Maid"));
            if (maid == null) continue;
            CompoundTag current = maid.getPersistentData().getCompound(MaidCarePause.CARE).getCompound("Wish");
            return refresh(letter, current);
        }
        return letter;
    }

    public static CompoundTag refresh(CompoundTag letter, CompoundTag current) {
        if (!letter.hasUUID("Maid") || !letter.hasUUID("Id")
                || !current.hasUUID("Maid") || !current.hasUUID("Id")
                || !letter.getUUID("Maid").equals(current.getUUID("Maid"))
                || !letter.getUUID("Id").equals(current.getUUID("Id"))) return letter;
        CompoundTag result = letter.copy();
        result.putLong("CreatedDay", current.getLong("CreatedDay"));
        result.putLong("DueDay", current.getLong("DueDay"));
        return result;
    }
}
