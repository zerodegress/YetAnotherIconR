package com.zerodegress.yaiconrenderer.meta;

import com.zerodegress.yaiconrenderer.collect.CollectedItem;
import com.zerodegress.yaiconrenderer.render.ItemFrame;

public final class CollectedItemToItemMetaMapper {
    private final ItemFrame itemFrame;

    public CollectedItemToItemMetaMapper() {
        this(new ItemFrame());
    }

    public CollectedItemToItemMetaMapper(ItemFrame itemFrame) {
        this.itemFrame = itemFrame;
    }

    public ItemMeta map(CollectedItem collectedItem) {
        return new ItemMeta(collectedItem.itemStack(), this.itemFrame).setCreativeTab(collectedItem.creativeTabName());
    }
}
