package com.cruzer.simpleboats;

import com.cruzer.simpleboats.config.SimpleBoatsConfigManagerServer;
import com.cruzer.simpleboats.registry.SimpleBoatsEntities;
import com.cruzer.simpleboats.registry.SimpleBoatsItems;
import com.cruzer.simpleboats.network.SimpleBoatsNetworking;
import com.cruzer.simpleboats.registry.SimpleBoatsSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SimpleBoats.MOD_ID)
public class SimpleBoats
{
	public static final String MOD_ID = "simpleboats";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public SimpleBoats(IEventBus modEventBus, ModContainer modContainer)
	{
		SimpleBoatsEntities.register(modEventBus);
		SimpleBoatsItems.register(modEventBus);
		SimpleBoatsSounds.register(modEventBus);

		modEventBus.addListener(SimpleBoatsNetworking::register);
		modEventBus.addListener(SimpleBoatsItems::addCreativeTabContents);
		modEventBus.addListener(this::onClientSetup);

		SimpleBoatsConfigManagerServer.load();
	}

	private void onClientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event)
	{
		SimpleBoatsClient.initialize();
	}
}