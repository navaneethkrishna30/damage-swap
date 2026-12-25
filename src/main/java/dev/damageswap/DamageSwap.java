package dev.damageswap;

import dev.challengecore.Challenge;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** A player who takes damage swaps places with a random other player. */
public class DamageSwap implements ModInitializer {
    private final Challenge challenge = Challenge.register("damage-swap", "Damage Swap", "Take damage and you swap places with someone.")
            .setting(3, 0, 600, n -> n == 0 ? "every hit counts" : n + " s of rest after a swap")
            .onStart(this::started);
    /** Players hurt in this tick. The swap waits for the end of the tick, when the hit is over. */
    private final Set<UUID> hurt = new LinkedHashSet<>();
    /** Until which tick a hit does nothing, so fire and lava don't swap people nonstop. */
    private final Map<UUID, Integer> restUntil = new HashMap<>();

    private record Place(ServerLevel level, Vec3 position, float yaw, float pitch) {
        static Place of(ServerPlayer player) {
            return new Place(player.level(), player.position(), player.getYRot(), player.getXRot());
        }

        void move(ServerPlayer player) {
            player.teleportTo(level, position.x, position.y, position.z, Set.of(), yaw, pitch, true);
            // a swap in mid-air must not kill with the other one's fall
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
            level.playSound(null, position.x, position.y, position.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
        }
    }

    @Override
    public void onInitialize() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, before, taken, blocked) -> {
            if (taken > 0 && entity instanceof ServerPlayer player && challenge.affects(player)) hurt.add(player.getUUID());
        });
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            hurt.clear();
            restUntil.clear();
        });
    }

    private void started(MinecraftServer server) {
        restUntil.clear();
        if (server.getPlayerList().getPlayerCount() < 2) server.getPlayerList().broadcastSystemMessage(
                Component.literal("Damage Swap needs at least two players.").withStyle(ChatFormatting.RED), false);
    }

    private void tick(MinecraftServer server) {
        if (hurt.isEmpty()) return;
        List<UUID> now = List.copyOf(hurt);
        hurt.clear();
        for (UUID id : now) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null || !canMove(player) || restUntil.getOrDefault(id, 0) > server.getTickCount()) continue;
            List<ServerPlayer> others = new ArrayList<>(server.getPlayerList().getPlayers());
            others.removeIf(p -> p == player || !canMove(p));
            if (!others.isEmpty()) swap(server, player, others.get(player.getRandom().nextInt(others.size())));
        }
    }

    private static boolean canMove(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator();
    }

    private void swap(MinecraftServer server, ServerPlayer hurt, ServerPlayer other) {
        for (ServerPlayer p : List.of(hurt, other)) {
            if (p.isSleeping()) p.stopSleepInBed(true, true);
            p.stopRiding();
            restUntil.put(p.getUUID(), server.getTickCount() + challenge.value(server) * 20);
        }
        Place from = Place.of(hurt), to = Place.of(other);
        to.move(hurt);
        from.move(other);
        MutableComponent text = Component.empty().append(hurt.getDisplayName().copy().withStyle(ChatFormatting.YELLOW))
                .append(" got hurt and swapped places with ").append(other.getDisplayName().copy().withStyle(ChatFormatting.YELLOW));
        server.getPlayerList().broadcastSystemMessage(text, false);
    }
}
