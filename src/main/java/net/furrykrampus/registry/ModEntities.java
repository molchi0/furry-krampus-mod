package net.furrykrampus.registry;

import net.furrykrampus.FurryKrampusMod;
import net.furrykrampus.entity.FurryKrampus;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;

public final class ModEntities {
    private ModEntities() {}

    public static final EntityType<FurryKrampus> FURRY_KRAMPUS = register(
            "furry_krampus",
            EntityType.Builder.<FurryKrampus>of(FurryKrampus::new, MobCategory.MONSTER)
                    // Около 2x2 блока (у разорителя 1.95 x 2.2).
                    .sized(2.0F, 2.2F)
                    // Два места для эльфов на «плечах»: слева и справа на спине.
                    .passengerAttachments(new Vec3(-0.6D, 2.0D, 0.0D), new Vec3(0.6D, 2.0D, 0.0D))
                    .clientTrackingRange(10)
    );

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FurryKrampusMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    /** Вызов нужен, чтобы статические поля инициализировались в нужный момент. */
    public static void init() {}
}
