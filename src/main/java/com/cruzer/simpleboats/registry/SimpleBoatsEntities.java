package com.cruzer.simpleboats.registry;

import com.cruzer.simpleboats.SimpleBoats;
import com.cruzer.simpleboats.entity.vehicle.AbstractPoweredBoatEntity;
import com.cruzer.simpleboats.entity.vehicle.MotorboatEntity;
import com.cruzer.simpleboats.entity.vehicle.SailboatEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SimpleBoatsEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SimpleBoats.MOD_ID);

    public static final Map<SimpleBoatsTypes, DeferredHolder<EntityType<?>, EntityType<MotorboatEntity>>> MOTORBOAT_TYPES = new HashMap<>();
    public static final Map<SimpleBoatsTypes, DeferredHolder<EntityType<?>, EntityType<SailboatEntity>>> SAILBOAT_TYPES = new HashMap<>();

    public static void register(IEventBus modEventBus)
    {
        registerMotorboats();
        registerSailboats();
        ENTITY_TYPES.register(modEventBus);
    }

    private static void registerMotorboats()
    {
        for (SimpleBoatsTypes type : SimpleBoatsTypes.values())
        {
            Supplier<Item> itemSupplier = () -> SimpleBoatsItems.MOTORBOAT_ITEMS.get(type).get();

            String name = type.getName() + "_motorboat";
            DeferredHolder<EntityType<?>, EntityType<MotorboatEntity>> holder = ENTITY_TYPES.register(
                    name,
                    () -> EntityType.Builder.of(getFactory(MotorboatEntity::new, itemSupplier), MobCategory.MISC)
                            .sized(4.4f, 0.675f)
                            .clientTrackingRange(80)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(SimpleBoats.MOD_ID, name)))
            );

            MOTORBOAT_TYPES.put(type, holder);
        }
    }

    private static void registerSailboats()
    {
        for (SimpleBoatsTypes type : SimpleBoatsTypes.values())
        {
            Supplier<Item> itemSupplier = () -> SimpleBoatsItems.SAILBOAT_ITEMS.get(type).get();

            String name = type.getName() + "_sailboat";
            DeferredHolder<EntityType<?>, EntityType<SailboatEntity>> holder = ENTITY_TYPES.register(
                    name,
                    () -> EntityType.Builder.of(getFactory(SailboatEntity::new, itemSupplier), MobCategory.MISC)
                            .sized(4.4f, 0.675f)
                            .clientTrackingRange(80)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(SimpleBoats.MOD_ID, name)))
            );

            SAILBOAT_TYPES.put(type, holder);
        }
    }

    private static <E extends AbstractPoweredBoatEntity> EntityType.EntityFactory<E> getFactory(
            BoatConstructor<E> constructor,
            Supplier<Item> itemSupplier
    )
    {
        return (entityType, world) -> constructor.create(entityType, world, itemSupplier);
    }

    @FunctionalInterface
    public interface BoatConstructor<T extends AbstractPoweredBoatEntity> {
        T create(
                EntityType<T> entityType,
                Level world,
                Supplier<Item> itemSupplier
        );
    }
}
