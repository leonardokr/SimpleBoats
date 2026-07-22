package com.cruzer.simpleboats.registry;

import com.cruzer.simpleboats.SimpleBoats;
import com.cruzer.simpleboats.item.MotorboatItem;
import com.cruzer.simpleboats.item.SailboatItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.HashMap;
import java.util.Map;

public class SimpleBoatsItems
{
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SimpleBoats.MOD_ID);

    public static final DeferredItem<Item> BOAT_PROPELLER = ITEMS.registerSimpleItem("boat_propeller");
    public static final DeferredItem<Item> OUTBOARD_MOTOR = ITEMS.registerSimpleItem("outboard_motor");
    public static final DeferredItem<Item> BOAT_SAIL = ITEMS.registerSimpleItem("boat_sail");

    public static final Map<SimpleBoatsTypes, DeferredItem<Item>> MOTORBOAT_ITEMS = new HashMap<>();
    public static final Map<SimpleBoatsTypes, DeferredItem<Item>> SAILBOAT_ITEMS = new HashMap<>();

    public static void register(IEventBus modEventBus)
    {
        registerMotorboats();
        registerSailboats();
        ITEMS.register(modEventBus);
    }

    private static void registerMotorboats()
    {
        for (SimpleBoatsTypes type : SimpleBoatsTypes.values())
        {
            DeferredItem<Item> item = ITEMS.registerItem(
                    type.getName() + "_motorboat",
                    settings -> new MotorboatItem(
                            SimpleBoatsEntities.MOTORBOAT_TYPES.get(type),
                            settings
                    ),
                    properties -> properties.stacksTo(1)
            );

            MOTORBOAT_ITEMS.put(type, item);
        }
    }

    private static void registerSailboats()
    {
        for (SimpleBoatsTypes type : SimpleBoatsTypes.values())
        {
            DeferredItem<Item> item = ITEMS.registerItem(
                    type.getName() + "_sailboat",
                    settings -> new SailboatItem(
                            SimpleBoatsEntities.SAILBOAT_TYPES.get(type),
                            settings
                    ),
                    properties -> properties.stacksTo(1)
            );

            SAILBOAT_ITEMS.put(type, item);
        }
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS)
        {
            event.accept(BOAT_PROPELLER.get());
            event.accept(OUTBOARD_MOTOR.get());
            event.accept(BOAT_SAIL.get());
        }
        else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES)
        {
            for (SimpleBoatsTypes type : SimpleBoatsTypes.values())
            {
                event.accept(MOTORBOAT_ITEMS.get(type).get());
                event.accept(SAILBOAT_ITEMS.get(type).get());
            }
        }
    }
}
