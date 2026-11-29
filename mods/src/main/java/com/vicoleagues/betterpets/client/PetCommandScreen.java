package com.vicoleagues.betterpets.client;

import com.vicoleagues.betterpets.network.PetNetworking;
import com.vicoleagues.betterpets.pet.PetAccess;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.TamableAnimal;
import net.neoforged.neoforge.network.PacketDistributor;

public final class PetCommandScreen extends Screen {
    private static final int PAGE_SIZE = 6;
    private PetNetworking.MenuSnapshot snapshot;
    private int page;
    private int left;
    private int top;
    private int panelWidth;
    private boolean waiting;
    public PetCommandScreen(PetNetworking.MenuSnapshot snapshot) {
        super(Component.translatable("gui.betterpets.title"));
        this.snapshot = snapshot;
    }
    public void update(PetNetworking.MenuSnapshot updated) {
        if (!snapshot.petId().equals(updated.petId())) return;
        snapshot = updated;
        waiting = false;
        page = Math.min(page, Math.max(0, (snapshot.commands().size() - 1) / PAGE_SIZE));
        rebuildWidgets();
    }
    private TamableAnimal pet() {
        if (minecraft == null || minecraft.level == null || minecraft.player == null) return null;
        var entity = minecraft.level.getEntity(snapshot.entityId());
        return entity instanceof TamableAnimal pet && entity.getUUID().equals(snapshot.petId())
                && PetAccess.canInteract(minecraft.player, pet)
                && minecraft.player.distanceToSqr(pet) <= PetAccess.MAX_DISTANCE_SQUARED ? pet : null;
    }
    @Override
    protected void init() {
        panelWidth = Math.min(300, width - 20);
        left = (width - panelWidth) / 2;
        top = Math.max(0, (height - 240) / 2);
        int start = page * PAGE_SIZE;
        for (int i = start; i < Math.min(start + PAGE_SIZE, snapshot.commands().size()); i++) {
            var command = snapshot.commands().get(i);
            var button = Button.builder(Component.translatable(command.translationKey()), clicked -> {
                if (waiting || pet() == null) return;
                waiting = true;
                children().stream().filter(child -> child instanceof Button).forEach(child -> ((Button) child).active = false);
                PacketDistributor.sendToServer(new PetNetworking.ExecuteCommand(snapshot.entityId(), snapshot.petId(), command.id()));
            }).bounds(left + 12, top + 66 + (i - start) * 21, panelWidth - 24, 20).build();
            button.active = !waiting;
            addRenderableWidget(button);
        }
        int pages = Math.max(1, (snapshot.commands().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (pages > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); })
                    .bounds(left + 12, top + 195, 34, 20).build()).active = page > 0;
            addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); })
                    .bounds(left + panelWidth - 46, top + 195, 34, 20).build()).active = page + 1 < pages;
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(left + panelWidth / 2 - 50, top + 215, 100, 20).build());
    }
    @Override
    public void tick() {
        if (pet() == null) onClose();
    }
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x88000000);
        graphics.fill(left, top, left + panelWidth, top + 240, 0xF0202930);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF85C49B);
        graphics.drawCenteredString(font, title, width / 2, top + 10, 0xFFFFFF);
        var pet = pet();
        if (pet != null) {
            graphics.drawCenteredString(font, pet.getDisplayName(), width / 2, top + 26, 0xD6E7DB);
            graphics.drawCenteredString(font, Component.translatable("gui.betterpets.health",
                    String.format(Locale.ROOT, "%.1f", pet.getHealth()),
                    String.format(Locale.ROOT, "%.1f", pet.getMaxHealth())), width / 2, top + 40, 0xD6E7DB);
            graphics.drawCenteredString(font, Component.translatable(pet.isOrderedToSit()
                    ? "gui.betterpets.waiting" : "gui.betterpets.following"), width / 2, top + 52, 0xAABEB0);
        }
        if (snapshot.commands().isEmpty()) graphics.drawCenteredString(font,
                Component.translatable("gui.betterpets.no_commands"), width / 2, top + 90, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    @Override
    public boolean isPauseScreen() { return false; }
}
