package com.zerodegress.yaiconrenderer.collect;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabItemCollector {
    private static final Set<ResourceKey<CreativeModeTab>> DEFAULT_BLACKLIST = Set.of(
        CreativeModeTabs.HOTBAR,
        CreativeModeTabs.INVENTORY,
        CreativeModeTabs.SEARCH
    );

    public List<CollectedItem> collect(String modId) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null || minecraft.level == null) {
            return List.of();
        }

        HolderLookup.Provider lookup = minecraft.level.registryAccess();
        CreativeModeTabs.tryRebuildTabContents(connection.enabledFeatures(), true, lookup);

        List<CollectedItem> collectedItems = new ArrayList<>();
        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            if (this.isBlacklisted(tab)) {
                continue;
            }

            String creativeTabName = tab.getDisplayName().getString();
            for (ItemStack itemStack : tab.getDisplayItems()) {
                String namespace = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(itemStack.getItem())).getNamespace();
                if (namespace.equals(modId)) {
                    collectedItems.add(new CollectedItem(itemStack.copy(), creativeTabName));
                }
            }
        }

        return collectedItems;
    }

    private boolean isBlacklisted(CreativeModeTab tab) {
        return BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).map(DEFAULT_BLACKLIST::contains).orElse(false);
    }
}
