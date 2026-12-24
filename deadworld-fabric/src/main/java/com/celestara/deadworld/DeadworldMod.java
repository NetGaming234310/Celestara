package com.celestara.deadworld;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class DeadworldMod implements ModInitializer {
    public static final String MOD_ID = "celestara_deadworld";
    public static final RegistryKey<World> DEADWORLD_KEY =
            RegistryKey.of(RegistryKeys.WORLD, Identifier.of("celestara", "deadworld"));

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("celestara")
                        .executes(context -> enter(context.getSource().getPlayerOrThrow()))
                        .then(CommandManager.literal("return")
                                .executes(context -> returnToOverworld(context.getSource().getPlayerOrThrow())))));

        ServerTickEvents.END_WORLD_TICK.register(DeadworldMod::tickStorm);
    }

    private static int enter(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        ServerWorld destination = server == null ? null : server.getWorld(DEADWORLD_KEY);
        if (destination == null) {
            player.sendMessage(Text.literal("Deadworld is unavailable. Make sure the dimension datapack loaded when this world was created."), false);
            return 0;
        }

        int x = 0;
        int z = 0;
        destination.getChunk(x >> 4, z >> 4);
        int y = destination.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) + 2;
        player.teleport(destination, x + 0.5, y, z + 0.5, Set.of(), player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("Entering Deadworld..."), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int returnToOverworld(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) return 0;
        ServerWorld overworld = server.getOverworld();
        BlockPos spawn = overworld.getSpawnPos();
        int y = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ()) + 1;
        player.teleport(overworld, spawn.getX() + 0.5, y, spawn.getZ() + 0.5, Set.of(), player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("Returning to the Overworld."), false);
        return Command.SINGLE_SUCCESS;
    }

    private static void tickStorm(ServerWorld world) {
        if (!world.getRegistryKey().equals(DEADWORLD_KEY) || world.getTime() % 8 != 0) return;

        long time = world.getTimeOfDay();
        double cycle = 0.5 + 0.5 * Math.sin(time / 3600.0);
        int surfaceCount = 3 + (int) (cycle * 7);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (ServerPlayerEntity player : world.getPlayers()) {
            double px = player.getX();
            double py = player.getY();
            double pz = player.getZ();

            // Windblown surface dust: sparse during lulls, dense during storm peaks.
            world.spawnParticles(ParticleTypes.ASH, px, py + 1.0, pz,
                    surfaceCount, 8.0, 2.5, 8.0, 0.015);
            world.spawnParticles(ParticleTypes.WHITE_ASH, px, py + 1.5, pz,
                    Math.max(1, surfaceCount / 2), 12.0, 3.0, 12.0, 0.025);

            // High-altitude cloud bands make the storm visible as a moving ceiling.
            if (world.getTime() % 16 == 0) {
                double cloudY = Math.max(py + 38.0, 150.0);
                for (int i = 0; i < 4; i++) {
                    double ox = random.nextDouble(-28.0, 28.0);
                    double oz = random.nextDouble(-28.0, 28.0);
                    world.spawnParticles(ParticleTypes.CLOUD,
                            px + ox, cloudY + random.nextDouble(-5.0, 5.0), pz + oz,
                            2, 2.0, 0.5, 2.0, 0.005);
                }
            }
        }
    }
}
