package com.cruzer.simpleboats.network;

import com.cruzer.simpleboats.SimpleBoats;
import com.cruzer.simpleboats.config.SimpleBoatsConfigManagerServer;
import com.cruzer.simpleboats.config.SimpleBoatsConfigSynced;
import com.cruzer.simpleboats.entity.vehicle.AbstractPoweredBoatEntity;
import com.cruzer.simpleboats.entity.vehicle.MotorboatEntity;
import com.cruzer.simpleboats.entity.vehicle.SailboatEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class SimpleBoatsNetworking
{
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(SimpleBoats.MOD_ID).optional();

        registrar.playToServer(
                SimpleBoatsControlPacket.ID,
                SimpleBoatsControlPacket.CODEC,
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        if (context.player() instanceof ServerPlayer player) {
                            if (player.getVehicle() instanceof AbstractPoweredBoatEntity pb) {
                                pb.applyThrottleIntent(
                                        player,
                                        payload.throttleUp(),
                                        payload.throttleDown()
                                );
                            }
                        }
                    });
                }
        );

        registrar.playToServer(
                SimpleBoatsConfigEditPacket.ID,
                SimpleBoatsConfigEditPacket.CODEC,
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        if (context.player() instanceof ServerPlayer player) {
                            if (!player.permissions().hasPermission(Permissions.COMMANDS_ADMIN)) {
                                SimpleBoats.LOGGER.warn(
                                        "Aha! I see you, {}. It seems you got around the UI lock. But good luck trying to get around this one!",
                                        player.getPlainTextName());
                                return;
                            }

                            float mb = payload.motorboatThrustFactor();
                            float sb = payload.sailboatThrustFactor();
                            float mbtr = payload.motorboatTurnRate();
                            float sbmxtr = payload.sailboatMaxTurnRate();
                            float sbmntr = payload.sailboatMinTurnRate();

                            SimpleBoatsConfigManagerServer.CONFIG.motorboatThrustFactor = mb;
                            SimpleBoatsConfigManagerServer.CONFIG.sailboatThrustFactor = sb;
                            SimpleBoatsConfigManagerServer.CONFIG.motorboatTurnRate = mbtr;
                            SimpleBoatsConfigManagerServer.CONFIG.sailboatMaxTurnRate = sbmxtr;
                            SimpleBoatsConfigManagerServer.CONFIG.sailboatMinTurnRate = sbmntr;

                            MotorboatEntity.updateThrustValues(mb);
                            MotorboatEntity.updateTurnRate(mbtr);
                            SailboatEntity.updateThrustValues(sb);
                            SailboatEntity.updateTurnRate(sbmxtr, sbmntr);

                            SimpleBoatsConfigManagerServer.save();

                            broadcastConfigSync(player.level().getServer());
                        }
                    });
                }
        );

        registrar.playToClient(
                SimpleBoatsConfigSyncPacket.ID,
                SimpleBoatsConfigSyncPacket.CODEC,
                (payload, context) -> {
                    context.enqueueWork(() -> {
                        SimpleBoatsConfigSynced.motorboatThrustFactor = payload.motorboatThrustFactor();
                        SimpleBoatsConfigSynced.sailboatThrustFactor = payload.sailboatThrustFactor();
                        SimpleBoatsConfigSynced.motorboatTurnRate = payload.motorboatTurnRate();
                        SimpleBoatsConfigSynced.sailboatMaxTurnRate = payload.sailboatMaxTurnRate();
                        SimpleBoatsConfigSynced.sailboatMinTurnRate = payload.sailboatMinTurnRate();
                        SimpleBoatsConfigSynced.canEditConfig = payload.canEditConfig();

                        MotorboatEntity.updateThrustValues(SimpleBoatsConfigSynced.motorboatThrustFactor);
                        MotorboatEntity.updateTurnRate(SimpleBoatsConfigSynced.motorboatTurnRate);
                        SailboatEntity.updateThrustValues(SimpleBoatsConfigSynced.sailboatThrustFactor);
                        SailboatEntity.updateTurnRate(SimpleBoatsConfigSynced.sailboatMaxTurnRate, SimpleBoatsConfigSynced.sailboatMinTurnRate);
                    });
                }
        );
    }

    private static void broadcastConfigSync(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            sendConfig(player);
        }
    }

    public static void sendConfig(ServerPlayer player)
    {
        PacketDistributor.sendToPlayer(
                player,
                new SimpleBoatsConfigSyncPacket(
                        SimpleBoatsConfigManagerServer.CONFIG.motorboatThrustFactor,
                        SimpleBoatsConfigManagerServer.CONFIG.sailboatThrustFactor,
                        SimpleBoatsConfigManagerServer.CONFIG.motorboatTurnRate,
                        SimpleBoatsConfigManagerServer.CONFIG.sailboatMaxTurnRate,
                        SimpleBoatsConfigManagerServer.CONFIG.sailboatMinTurnRate,
                        player.permissions().hasPermission(Permissions.COMMANDS_ADMIN)
                )
        );
    }

    @EventBusSubscriber(modid = SimpleBoats.MOD_ID)
    public static class Events {
        @SubscribeEvent
        public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                sendConfig(player);
            }
        }
    }
}
