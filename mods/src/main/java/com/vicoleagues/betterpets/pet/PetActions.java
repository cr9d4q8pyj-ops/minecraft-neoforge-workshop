package com.vicoleagues.betterpets.pet;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;

public final class PetActions {
    private static final String LAST_PET = "betterpets:last_pet_tick";
    private PetActions() {}
    public static void pet(TamableAnimal pet) {
        if (!(pet.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (pet.getPersistentData().contains(LAST_PET)
                && now - pet.getPersistentData().getLong(LAST_PET) < 20) return;
        pet.getPersistentData().putLong(LAST_PET, now);
        level.sendParticles(ParticleTypes.HEART, pet.getX(), pet.getY() + pet.getBbHeight() + 0.2,
                pet.getZ(), 3, 0.2, 0.1, 0.2, 0.0);
        pet.playSound(pet instanceof Cat ? SoundEvents.CAT_PURR : SoundEvents.WOLF_AMBIENT, 0.6F, 1.15F);
    }
}
