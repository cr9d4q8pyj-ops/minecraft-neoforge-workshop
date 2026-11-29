package com.vicoleagues.betterpets.api;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

/** Public API v1. Register once during FMLCommonSetupEvent.enqueueWork. */
public final class PetCommands {
    public static final int API_VERSION = 1;
    public static final int MAX_COMMANDS = 128;
    private static final Map<ResourceLocation, PetCommand> COMMANDS = new LinkedHashMap<>();
    private PetCommands() {}

    public static synchronized void register(ResourceLocation id, PetCommand command) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(command);
        if (COMMANDS.containsKey(id)) throw new IllegalArgumentException("Duplicate pet command: " + id);
        if (COMMANDS.size() >= MAX_COMMANDS) throw new IllegalStateException("Too many pet commands");
        String key = Objects.requireNonNull(command.translationKey());
        if (key.isBlank() || key.length() > 256) throw new IllegalArgumentException("Invalid command translation key");
        COMMANDS.put(id, command);
    }

    public static synchronized PetCommand get(ResourceLocation id) { return COMMANDS.get(id); }

    public static synchronized List<Map.Entry<ResourceLocation, PetCommand>> entries() {
        return COMMANDS.entrySet().stream()
                .map(e -> Map.entry(e.getKey(), e.getValue()))
                .sorted(Comparator.<Map.Entry<ResourceLocation, PetCommand>>comparingInt(e -> e.getValue().order())
                        .thenComparing(e -> e.getKey().toString()))
                .toList();
    }
}
