package com.vicoleagues.betterpets.interaction;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;

/** 经过驯服与主人校验后，传给狗、猫交互模块的服务端上下文。 */
public record PetInteractionContext<T extends TamableAnimal>(
        ServerPlayer owner,
        T pet,
        InteractionHand hand
) {
    public ItemStack heldItem() {
        return owner.getItemInHand(hand);
    }
}
