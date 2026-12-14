package com.pyrodon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class PyrodonMod implements ModInitializer {
    public static final String ID = "pyrodon";

    public static final EntityType<PyrodonEntity> PYRODON = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id("pyrodon"),
            EntityType.Builder.of(PyrodonEntity::new, MobCategory.MONSTER)
                    .sized(30.0F, 95.0F)
                    .fireImmune()
                    .clientTrackingRange(16)
                    .build("pyrodon"));

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(PYRODON, PyrodonEntity.createAttributes());
        Item egg = Registry.register(BuiltInRegistries.ITEM, id("pyrodon_spawn_egg"),
                new SpawnEggItem(PYRODON, 0x1A0D0A, 0xFF6A00, new Item.Properties()));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> e.accept(egg));
    }
}
