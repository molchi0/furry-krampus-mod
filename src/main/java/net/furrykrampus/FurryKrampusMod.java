package net.furrykrampus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.furrykrampus.entity.FurryKrampus;
import net.furrykrampus.registry.ModEntities;
import net.furrykrampus.registry.ModItems;
import net.minecraft.resources.Identifier;

public class FurryKrampusMod implements ModInitializer {
    public static final String MOD_ID = "furry_krampus";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Порядок важен: предметы ссылаются на сущности.
        ModEntities.init();
        ModItems.init();

        FabricDefaultAttributeRegistry.register(ModEntities.FURRY_KRAMPUS, FurryKrampus.createAttributes());

        // Сам по себе мохнатый крампус не появляется: нигде нет спавна по биомам.
        // Только по команде /summon или из яйца призыва.
    }
}
