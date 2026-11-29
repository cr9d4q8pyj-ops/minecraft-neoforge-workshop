package com.vicoleagues.betterpets.interaction;

import com.vicoleagues.betterpets.config.BetterPetsConfig;
import com.vicoleagues.betterpets.pet.PetAccess;
import com.vicoleagues.betterpets.pet.PetActions;
import com.vicoleagues.betterpets.pet.PetDecorations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Check on both sides to prevent vanilla sit prediction; mutate inventory only on the server. */
public final class OwnedPetInteractions {
    private OwnedPetInteractions() {}

    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        var player = event.getEntity();
        if (!PetAccess.canInteract(player, event.getTarget())) return;
        var pet = (TamableAnimal) event.getTarget();
        var held = player.getItemInHand(event.getHand());
        if (player.isShiftKeyDown() && BetterPetsConfig.CARPET_DECORATIONS_ENABLED.get()
                && held.getItem() instanceof BlockItem item && item.getBlock() instanceof WoolCarpetBlock carpet) {
            if (!player.level().isClientSide()) PetDecorations.equip(player, pet, held, carpet.getColor());
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide()));
            event.setCanceled(true);
            return;
        }
        if (player.isShiftKeyDown() && event.getHand() == InteractionHand.MAIN_HAND
                && held.isEmpty() && player.getOffhandItem().isEmpty()) {
            if (!player.level().isClientSide()) PetActions.pet(pet);
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide()));
            event.setCanceled(true);
            return;
        }
        if (!(player instanceof ServerPlayer owner)) return;
        InteractionResult result = InteractionResult.PASS;
        if (pet instanceof Wolf dog) {
            result = DogInteractions.interact(new PetInteractionContext<>(owner, dog, event.getHand()));
        } else if (pet instanceof Cat cat) {
            result = CatInteractions.interact(new PetInteractionContext<>(owner, cat, event.getHand()));
        }
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }
}
