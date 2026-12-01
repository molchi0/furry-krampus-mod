package net.furrykrampus.registry;

import java.util.function.Function;

import net.furrykrampus.FurryKrampusMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
    private ModItems() {}

    public static final Item FURRY_KRAMPUS_SPAWN_EGG = register(
            "furry_krampus_spawn_egg", SpawnEggItem::new,
            new Item.Properties().spawnEgg(ModEntities.FURRY_KRAMPUS));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FurryKrampusMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void init() {}
}
