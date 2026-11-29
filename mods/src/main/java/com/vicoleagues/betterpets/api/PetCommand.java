package com.vicoleagues.betterpets.api;

/** Register during common setup; callbacks execute only on the server thread. */
public interface PetCommand {
    String translationKey();
    default int order() { return 100; }
    default boolean isAvailable(PetCommandContext context) { return true; }
    void execute(PetCommandContext context);
}
