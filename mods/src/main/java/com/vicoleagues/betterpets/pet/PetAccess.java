package com.vicoleagues.betterpets.pet;

import com.vicoleagues.betterpets.config.BetterPetsConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;

public final class PetAccess {
    public static final double MAX_DISTANCE_SQUARED = 64.0;
    private PetAccess() {}

    public static boolean isOwnedPet(Player player, Entity target) {
        return target instanceof TamableAnimal pet && (pet instanceof Wolf || pet instanceof Cat)
                && pet.isAlive() && !pet.isRemoved() && pet.isTame() && pet.isOwnedBy(player)
                && pet.level() == player.level();
    }

    public static boolean canInteract(Player player, Entity target) {
        if (!isOwnedPet(player, target) || player.isSpectator()
                || player.distanceToSqr(target) > MAX_DISTANCE_SQUARED) return false;
        return target instanceof Wolf ? BetterPetsConfig.DOG_INTERACTIONS_ENABLED.get()
                : BetterPetsConfig.CAT_INTERACTIONS_ENABLED.get();
    }
}
