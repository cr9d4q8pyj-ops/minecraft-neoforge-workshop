package com.vicoleagues.betterpets.interaction;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Cat;

public final class CatInteractions {
    private CatInteractions() {
    }

    public static InteractionResult interact(PetInteractionContext<Cat> context) {
        // 在这里扩展已驯服且属于当前玩家的猫的交互。
        return InteractionResult.PASS;
    }
}
