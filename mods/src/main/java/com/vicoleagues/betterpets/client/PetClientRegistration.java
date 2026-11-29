package com.vicoleagues.betterpets.client;

import com.vicoleagues.betterpets.BetterPets;
import com.vicoleagues.betterpets.client.render.PetCarpetLayer;
import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = BetterPets.MOD_ID, value = Dist.CLIENT)
public final class PetClientRegistration {
    private PetClientRegistration() {}
    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) { event.register(PetClient.MENU_KEY); }
    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        WolfRenderer wolf = event.getRenderer(EntityType.WOLF);
        if (wolf != null) {
            var root = event.getContext().bakeLayer(ModelLayers.WOLF);
            wolf.addLayer(new PetCarpetLayer<>(wolf, new WolfModel<>(root), root.getChild("body"), false));
        }
        CatRenderer cat = event.getRenderer(EntityType.CAT);
        if (cat != null) {
            var root = event.getContext().bakeLayer(ModelLayers.CAT);
            cat.addLayer(new PetCarpetLayer<>(cat, new CatModel<>(root), root.getChild("body"), true));
        }
    }
}
