package com.cruzer.simpleboats;

import com.cruzer.simpleboats.client.config.SimpleBoatsConfigManagerClient;
import com.cruzer.simpleboats.client.model.*;
import com.cruzer.simpleboats.client.renderer.MotorboatRenderer;
import com.cruzer.simpleboats.client.renderer.SailboatRenderer;
import com.cruzer.simpleboats.config.SimpleBoatsConfigSynced;
import com.cruzer.simpleboats.entity.vehicle.AbstractPoweredBoatEntity;
import com.cruzer.simpleboats.network.SimpleBoatsConfigSyncPacket;
import com.cruzer.simpleboats.registry.SimpleBoatsEntities;
import com.cruzer.simpleboats.entity.vehicle.MotorboatEntity;
import com.cruzer.simpleboats.entity.vehicle.SailboatEntity;
import com.cruzer.simpleboats.registry.SimpleBoatsTypes;
import com.cruzer.simpleboats.network.SimpleBoatsControlPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class SimpleBoatsClient
{
    private static final String TEXTURE_DIR = "textures/entity/generic_boat/";

    private static boolean throttleLastUp;
    private static boolean throttleLastDown;

    @EventBusSubscriber(modid = SimpleBoats.MOD_ID, value = Dist.CLIENT)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            SimpleBoatsModelLayers.ALL.forEach(entry ->
                    event.registerLayerDefinition(
                            entry.layer(),
                            entry.provider()
                    )
            );
        }

        @SubscribeEvent
        public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            for (SimpleBoatsTypes type : SimpleBoatsTypes.values())
            {
                EntityType<MotorboatEntity> mbEntityType =
                        SimpleBoatsEntities.MOTORBOAT_TYPES.get(type).get();
                EntityType<SailboatEntity> sbEntityType =
                        SimpleBoatsEntities.SAILBOAT_TYPES.get(type).get();

                Identifier baseTexture = Identifier.fromNamespaceAndPath(SimpleBoats.MOD_ID,
                        TEXTURE_DIR + type.getName() + "_simpleboat.png");

                event.registerEntityRenderer(
                        mbEntityType,
                        ctx -> new MotorboatRenderer(ctx, baseTexture)
                );

                event.registerEntityRenderer(
                        sbEntityType,
                        ctx -> new SailboatRenderer(ctx, baseTexture)
                );
            }
        }
    }

    @EventBusSubscriber(modid = SimpleBoats.MOD_ID, value = Dist.CLIENT)
    public static class GameEvents {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null) return;

            if (!(client.player.getVehicle() instanceof AbstractBoat)) return;

            boolean up = client.options.keyUp.isDown();
            boolean down = client.options.keyDown.isDown();

            if (up == throttleLastUp && down == throttleLastDown) return;

            throttleLastUp = up;
            throttleLastDown = down;

            ClientPacketDistributor.sendToServer(new SimpleBoatsControlPacket(up, down));
        }
    }

    public static void initialize() {
        SimpleBoatsConfigManagerClient.load();
    }
}