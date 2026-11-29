package com.vicoleagues.betterpets.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class BetterPetsConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue DOG_INTERACTIONS_ENABLED;
    public static final ModConfigSpec.BooleanValue CAT_INTERACTIONS_ENABLED;
    public static final ModConfigSpec.BooleanValue CARPET_DECORATIONS_ENABLED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Only the owner of a tamed pet can use Better Pets interactions.")
                .push("interactions");
        DOG_INTERACTIONS_ENABLED = builder
                .comment("Enable the interaction entry point for owned, tamed wolves (dogs).")
                .define("enableDogInteractions", true);
        CAT_INTERACTIONS_ENABLED = builder
                .comment("Enable the interaction entry point for owned, tamed cats.")
                .define("enableCatInteractions", true);
        CARPET_DECORATIONS_ENABLED = builder
                .comment("Allow sneak-right-click with wool carpets to decorate owned dogs and cats.")
                .define("enableCarpetDecorations", true);
        builder.pop();
        SPEC = builder.build();
    }

    private BetterPetsConfig() {
    }
}
