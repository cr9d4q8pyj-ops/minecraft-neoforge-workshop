package com.vicoleagues.betterpets;

import com.mojang.logging.LogUtils;
import com.vicoleagues.betterpets.config.BetterPetsConfig;
import com.vicoleagues.betterpets.command.BuiltinCommands;
import com.vicoleagues.betterpets.network.PetNetworking;
import com.vicoleagues.betterpets.pet.PetAttachments;
import com.vicoleagues.betterpets.pet.PetDrops;
import com.vicoleagues.betterpets.interaction.OwnedPetInteractions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(BetterPets.MOD_ID)
public final class BetterPets {
    public static final String MOD_ID = "betterpets";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BetterPets(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, BetterPetsConfig.SPEC);
        PetAttachments.register(modEventBus);
        BuiltinCommands.register();
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(PetNetworking::register);
        NeoForge.EVENT_BUS.addListener(OwnedPetInteractions::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(PetDrops::onDrops);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Better Pets initialized: owned, tamed wolves and cats only.");
    }
}
