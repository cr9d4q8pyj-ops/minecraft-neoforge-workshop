package com.vicoleagues.betterpets.network;

import net.neoforged.bus.api.Event;

/** Internal client notification; contains no client-only class references. */
public final class PetMenuReceivedEvent extends Event {
    private final PetNetworking.MenuSnapshot snapshot;
    public PetMenuReceivedEvent(PetNetworking.MenuSnapshot snapshot) { this.snapshot = snapshot; }
    public PetNetworking.MenuSnapshot snapshot() { return snapshot; }
}
