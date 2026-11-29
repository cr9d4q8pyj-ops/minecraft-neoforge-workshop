package com.vicoleagues.betterpets.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vicoleagues.betterpets.BetterPets;
import com.vicoleagues.betterpets.network.PetMenuReceivedEvent;
import com.vicoleagues.betterpets.network.PetNetworking;
import com.vicoleagues.betterpets.pet.PetAccess;
import java.util.Comparator;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = BetterPets.MOD_ID, value = Dist.CLIENT)
public final class PetClient {
    public static final KeyMapping MENU_KEY = new KeyMapping("key.betterpets.menu", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_TAB, "key.categories.betterpets");
    private PetClient() {}

    public static TamableAnimal findPet() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player.isSpectator()) return null;
        if (mc.hitResult instanceof EntityHitResult hit && PetAccess.canInteract(mc.player, hit.getEntity())) {
            return (TamableAnimal) hit.getEntity();
        }
        return mc.level.getEntitiesOfClass(TamableAnimal.class, mc.player.getBoundingBox().inflate(8),
                        pet -> PetAccess.canInteract(mc.player, pet)).stream()
                .min(Comparator.comparingDouble(mc.player::distanceToSqr)).orElse(null);
    }
    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        while (MENU_KEY.consumeClick()) {
            if (mc.screen != null || mc.player == null) continue;
            var pet = findPet();
            if (pet != null) PacketDistributor.sendToServer(new PetNetworking.OpenMenu(pet.getId()));
        }
    }
    @SubscribeEvent
    public static void onMenu(PetMenuReceivedEvent event) {
        var mc = Minecraft.getInstance();
        if (mc.screen instanceof PetCommandScreen screen) {
            screen.update(event.snapshot());
        } else if (mc.screen == null) {
            mc.setScreen(new PetCommandScreen(event.snapshot()));
        }
    }
    @SubscribeEvent
    public static void onGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.TAB_LIST)) return;
        var mc = Minecraft.getInstance();
        if (mc.screen instanceof PetCommandScreen || (MENU_KEY.isDown() && findPet() != null)) {
            event.setCanceled(true);
        }
    }
}
