package com.zerodegress.yaiconrenderer.meta;

import java.util.Objects;
import java.util.stream.Collectors;

import com.google.gson.JsonObject;
import com.zerodegress.yaiconrenderer.render.ItemFrame;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ItemMeta {
    private final ItemStack itemStack;
    private final ItemFrame itemFrame;
    private String zhName;
    private String enName;
    private String creativeTab;
    private int smallIconSize = 32;
    private int largeIconSize = 128;

    public ItemMeta(ItemStack itemStack) {
        this(itemStack, new ItemFrame());
    }

    public ItemMeta(ItemStack itemStack, ItemFrame itemFrame) {
        if (itemStack.isEmpty()) {
            throw new IllegalArgumentException("Cannot build ItemMeta from an empty ItemStack.");
        }
        this.itemStack = itemStack.copy();
        this.itemFrame = Objects.requireNonNull(itemFrame, "itemFrame");
    }

    public ItemMeta setZhName(String zhName) {
        this.zhName = zhName;
        return this;
    }

    public ItemMeta setEnName(String enName) {
        this.enName = enName;
        return this;
    }

    public ItemMeta setCreativeTab(String creativeTab) {
        this.creativeTab = creativeTab;
        return this;
    }

    public ItemMeta setSmallIconSize(int smallIconSize) {
        if (smallIconSize <= 0) {
            throw new IllegalArgumentException("smallIconSize must be greater than zero.");
        }
        this.smallIconSize = smallIconSize;
        return this;
    }

    public ItemMeta setLargeIconSize(int largeIconSize) {
        if (largeIconSize <= 0) {
            throw new IllegalArgumentException("largeIconSize must be greater than zero.");
        }
        this.largeIconSize = largeIconSize;
        return this;
    }

    public JsonObject toJsonObject() {
        Item item = this.itemStack.getItem();
        JsonObject result = new JsonObject();
        result.addProperty("name", this.resolveZhName());
        result.addProperty("englishName", this.resolveEnName());
        result.addProperty("registerName", Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).toString());
        result.addProperty("CreativeTabName", this.creativeTab);
        result.addProperty("type", item instanceof BlockItem ? ItemRenderType.Block.toString() : ItemRenderType.Item.toString());
        result.addProperty("OredictList", this.resolveTags());
        result.addProperty("maxStacksSize", this.itemStack.getMaxStackSize());
        result.addProperty("maxDurability", this.itemStack.getMaxDamage());
        result.addProperty("smallIcon", this.itemFrame.renderBase64(this.itemStack, this.smallIconSize));
        result.addProperty("largeIcon", this.itemFrame.renderBase64(this.itemStack, this.largeIconSize));
        return result;
    }

    private String resolveZhName() {
        return this.zhName != null ? this.zhName : this.itemStack.getHoverName().getString();
    }

    private String resolveEnName() {
        return this.enName != null ? this.enName : this.itemStack.getHoverName().getString();
    }

    private String resolveTags() {
        return this.itemStack.typeHolder().tags().map(tag -> tag.location().toString()).collect(Collectors.joining(", ", "[", "]"));
    }

    private enum ItemRenderType {
        Block,
        Item
    }
}
