package com.vicoleagues.betterpets.api;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;

/** Context supplied after the server validates pet type, ownership, life and distance. */
public record PetCommandContext(ServerPlayer owner, TamableAnimal pet) {}
