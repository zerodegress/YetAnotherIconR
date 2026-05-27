package com.zerodegress.yaiconrenderer.collect;

import net.minecraft.world.item.ItemStack;

public record CollectedItem(ItemStack itemStack, String creativeTabName) {
}
