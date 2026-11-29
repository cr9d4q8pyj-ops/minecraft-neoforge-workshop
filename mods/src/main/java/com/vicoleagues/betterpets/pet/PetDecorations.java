package com.vicoleagues.betterpets.pet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public final class PetDecorations {
    private PetDecorations() {}
    public static int colorId(TamableAnimal pet) { return pet.hasData(PetAttachments.CARPET_COLOR) ? pet.getData(PetAttachments.CARPET_COLOR) : -1; }
    public static ItemStack carpetItem(int id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(
                DyeColor.byId(id).getName() + "_carpet")));
    }
    public static void equip(Player owner, TamableAnimal pet, ItemStack held, DyeColor color) {
        int old = colorId(pet);
        if (old == color.getId()) return;
        pet.setData(PetAttachments.CARPET_COLOR, color.getId());
        if (!owner.getAbilities().instabuild) held.shrink(1);
        if (old >= 0) giveBack(owner, pet, old);
        pet.playSound(SoundEvents.LLAMA_SWAG.value(), 0.7F, 1.2F);
    }
    public static void remove(Player owner, TamableAnimal pet) {
        int old = colorId(pet);
        if (old < 0) return;
        pet.setData(PetAttachments.CARPET_COLOR, -1);
        giveBack(owner, pet, old);
        pet.playSound(SoundEvents.WOOL_BREAK, 0.7F, 1.0F);
    }
    private static void giveBack(Player owner, TamableAnimal pet, int color) {
        ItemStack item = carpetItem(color);
        if (!owner.getInventory().add(item)) pet.spawnAtLocation(item);
    }
}
