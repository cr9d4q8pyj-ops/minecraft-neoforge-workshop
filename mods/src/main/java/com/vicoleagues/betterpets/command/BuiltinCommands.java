package com.vicoleagues.betterpets.command;

import com.vicoleagues.betterpets.BetterPets;
import com.vicoleagues.betterpets.api.PetCommand;
import com.vicoleagues.betterpets.api.PetCommandContext;
import com.vicoleagues.betterpets.api.PetCommands;
import com.vicoleagues.betterpets.pet.PetActions;
import com.vicoleagues.betterpets.pet.PetDecorations;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;

public final class BuiltinCommands {
    private BuiltinCommands() {}
    public static void register() {
        add("pet", 0, c -> true, c -> PetActions.pet(c.pet()));
        add("follow", 10, c -> true, c -> {
            c.pet().setOrderedToSit(false);
            c.pet().setInSittingPose(false);
            c.pet().getNavigation().moveTo(c.owner(), 1.0);
        });
        add("stay", 20, c -> true, c -> {
            c.pet().setOrderedToSit(true);
            c.pet().setTarget(null);
            c.pet().getNavigation().stop();
        });
        add("stop_attack", 30, c -> c.pet() instanceof Wolf, c -> {
            Wolf dog = (Wolf) c.pet();
            dog.setTarget(null);
            dog.setLastHurtByMob(null);
            dog.stopBeingAngry();
            dog.getNavigation().stop();
            // Clear attack memories and wait until a new follow order is issued.
            dog.setOrderedToSit(true);
        });
        add("remove_carpet", 40, c -> PetDecorations.colorId(c.pet()) >= 0,
                c -> PetDecorations.remove(c.owner(), c.pet()));
    }
    private static void add(String name, int order, Predicate<PetCommandContext> visible,
            Consumer<PetCommandContext> action) {
        PetCommands.register(ResourceLocation.fromNamespaceAndPath(BetterPets.MOD_ID, name), new PetCommand() {
            public String translationKey() { return "command.betterpets." + name; }
            public int order() { return order; }
            public boolean isAvailable(PetCommandContext context) { return visible.test(context); }
            public void execute(PetCommandContext context) { action.accept(context); }
        });
    }
}
