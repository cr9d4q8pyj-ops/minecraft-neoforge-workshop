package com.vicoleagues.betterpets.network;

import com.vicoleagues.betterpets.BetterPets;
import com.vicoleagues.betterpets.api.PetCommandContext;
import com.vicoleagues.betterpets.api.PetCommands;
import com.vicoleagues.betterpets.pet.PetAccess;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;

public final class PetNetworking {
    private PetNetworking() {}
    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BetterPets.MOD_ID, name));
    }
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1").executesOn(HandlerThread.MAIN);
        registrar.playToServer(OpenMenu.TYPE, OpenMenu.CODEC, (data, context) -> {
            if (context.player() instanceof ServerPlayer player) sendMenu(player, data.entityId());
        });
        registrar.playToServer(ExecuteCommand.TYPE, ExecuteCommand.CODEC, (data, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            var entity = player.level().getEntity(data.entityId());
            if (!PetAccess.canInteract(player, entity) || !entity.getUUID().equals(data.petId())) return;
            var command = PetCommands.get(data.commandId());
            if (command == null) return;
            var commandContext = new PetCommandContext(player, (TamableAnimal) entity);
            try {
                if (command.isAvailable(commandContext)) command.execute(commandContext);
            } catch (RuntimeException exception) {
                BetterPets.LOGGER.error("Pet command failed: {}", data.commandId(), exception);
                player.displayClientMessage(Component.translatable("message.betterpets.command_failed"), true);
            }
            sendMenu(player, entity.getId());
        });
        registrar.playToClient(MenuSnapshot.TYPE, MenuSnapshot.CODEC,
                (data, context) -> NeoForge.EVENT_BUS.post(new PetMenuReceivedEvent(data)));
    }
    private static void sendMenu(ServerPlayer player, int entityId) {
        var entity = player.level().getEntity(entityId);
        if (!PetAccess.canInteract(player, entity)) return;
        var context = new PetCommandContext(player, (TamableAnimal) entity);
        var entries = new ArrayList<CommandEntry>();
        for (var entry : PetCommands.entries()) {
            try {
                if (entry.getValue().isAvailable(context)) {
                    entries.add(new CommandEntry(entry.getKey(), entry.getValue().translationKey()));
                }
            } catch (RuntimeException exception) {
                BetterPets.LOGGER.error("Pet command availability failed: {}", entry.getKey(), exception);
            }
        }
        PacketDistributor.sendToPlayer(player, new MenuSnapshot(entityId, entity.getUUID(), entries));
    }
    public record CommandEntry(ResourceLocation id, String translationKey) {}
    public record OpenMenu(int entityId) implements CustomPacketPayload {
        public static final Type<OpenMenu> TYPE = PetNetworking.type("open_menu");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenMenu> CODEC = StreamCodec.of(
                (buf, value) -> buf.writeVarInt(value.entityId()), buf -> new OpenMenu(buf.readVarInt()));
        public Type<OpenMenu> type() { return TYPE; }
    }
    public record ExecuteCommand(int entityId, UUID petId, ResourceLocation commandId) implements CustomPacketPayload {
        public static final Type<ExecuteCommand> TYPE = PetNetworking.type("execute_command");
        public static final StreamCodec<RegistryFriendlyByteBuf, ExecuteCommand> CODEC = StreamCodec.of(
                (buf, value) -> { buf.writeVarInt(value.entityId()); buf.writeUUID(value.petId()); buf.writeResourceLocation(value.commandId()); },
                buf -> new ExecuteCommand(buf.readVarInt(), buf.readUUID(), buf.readResourceLocation()));
        public Type<ExecuteCommand> type() { return TYPE; }
    }
    public record MenuSnapshot(int entityId, UUID petId, List<CommandEntry> commands) implements CustomPacketPayload {
        public MenuSnapshot { commands = List.copyOf(commands); }
        public static final Type<MenuSnapshot> TYPE = PetNetworking.type("menu_snapshot");
        public static final StreamCodec<RegistryFriendlyByteBuf, MenuSnapshot> CODEC = StreamCodec.of(
                (buf, value) -> {
                    buf.writeVarInt(value.entityId()); buf.writeUUID(value.petId()); buf.writeVarInt(value.commands().size());
                    for (var command : value.commands()) { buf.writeResourceLocation(command.id()); buf.writeUtf(command.translationKey(), 256); }
                }, buf -> {
                    int id = buf.readVarInt(); UUID uuid = buf.readUUID(); int count = buf.readVarInt();
                    if (count < 0 || count > PetCommands.MAX_COMMANDS) throw new DecoderException("Invalid pet command count");
                    var commands = new ArrayList<CommandEntry>(count);
                    for (int i = 0; i < count; i++) commands.add(new CommandEntry(buf.readResourceLocation(), buf.readUtf(256)));
                    return new MenuSnapshot(id, uuid, commands);
                });
        public Type<MenuSnapshot> type() { return TYPE; }
    }
}
