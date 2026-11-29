package com.vicoleagues.betterpets.pet;

import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class PetDrops {
    private PetDrops() {}
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof TamableAnimal pet) || pet.level().isClientSide()) return;
        int color = PetDecorations.colorId(pet);
        if (color < 0) return;
        pet.setData(PetAttachments.CARPET_COLOR, -1);
        event.getDrops().add(new ItemEntity(pet.level(), pet.getX(), pet.getY(), pet.getZ(),
                PetDecorations.carpetItem(color)));
    }
}
