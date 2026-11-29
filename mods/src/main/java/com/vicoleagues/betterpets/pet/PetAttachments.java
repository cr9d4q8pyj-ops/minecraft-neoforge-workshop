package com.vicoleagues.betterpets.pet;

import com.mojang.serialization.Codec;
import com.vicoleagues.betterpets.BetterPets;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PetAttachments {
    private static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(
            NeoForgeRegistries.ATTACHMENT_TYPES, BetterPets.MOD_ID);
    // -1 means undecorated; other values are vanilla DyeColor ids.
    public static final Supplier<AttachmentType<Integer>> CARPET_COLOR = TYPES.register("carpet_color",
            () -> AttachmentType.builder(() -> -1).serialize(Codec.intRange(-1, 15))
                    .sync(ByteBufCodecs.VAR_INT).build());
    private PetAttachments() {}
    public static void register(IEventBus bus) { TYPES.register(bus); }
}
