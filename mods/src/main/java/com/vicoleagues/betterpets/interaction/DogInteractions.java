package com.vicoleagues.betterpets.interaction;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Wolf;

public final class DogInteractions {
    private DogInteractions() {
    }

    public static InteractionResult interact(PetInteractionContext<Wolf> context) {
        // 在这里扩展已驯服且属于当前玩家的狗的交互。
        return InteractionResult.PASS;
    }
}
