package com.vicoleagues.mechanomania;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidAndItemTransformEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;

public final class MaidStorageEvents {
    private MaidStorageEvents() {}

    private static boolean isSoulSpell(MaidAndItemTransformEvent event) {
        return BuiltInRegistries.ITEM.getKey(event.getItem().getItem()).toString()
            .equals("touhou_little_maid:smart_slab_has_maid");
    }

    public static void store(MaidAndItemTransformEvent.ToItem event) {
        Entity maid = event.getMaid();
        if (!maid.level().isClientSide && isSoulSpell(event)) {
            MaidCarePause.store(event.getData(), maid.level().getDayTime(), maid.level().getGameTime());
        }
    }

    public static void release(MaidAndItemTransformEvent.ToMaid event) {
        Entity maid = event.getMaid();
        if (!maid.level().isClientSide && isSoulSpell(event)) {
            MaidCarePause.release(event.getData(), maid.level().getDayTime(), maid.level().getGameTime());
        }
    }
}
