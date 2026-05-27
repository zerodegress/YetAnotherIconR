package com.zerodegress.yaiconrenderer.render;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class ItemFrame {
    public static final int DEFAULT_SIZE = 128;
    private static final int FULL_BRIGHT = 15728880;
    private static final int TRANSPARENT = 0x00000000;
    private static final int SCREENSHOT_BUFFER_USAGE = 9;

    public String renderBase64(ItemStack itemStack) {
        return this.renderBase64(itemStack, DEFAULT_SIZE);
    }

    public String renderBase64(ItemStack itemStack, int size) {
        return Base64.getEncoder().encodeToString(this.renderPngBytes(itemStack, size));
    }

    public byte[] renderPngBytes(ItemStack itemStack) {
        return this.renderPngBytes(itemStack, DEFAULT_SIZE);
    }

    public byte[] renderPngBytes(ItemStack itemStack, int size) {
        if (itemStack.isEmpty()) {
            throw new IllegalArgumentException("Cannot render an empty ItemStack.");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Render size must be greater than zero.");
        }

        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.submit(() -> this.renderOnClientThread(itemStack.copy(), size)).join();
    }

    private byte[] renderOnClientThread(ItemStack itemStack, int size) {
        Minecraft minecraft = Minecraft.getInstance();
        TextureTarget target = new TextureTarget("yaiconr_item_frame", size, size, true);
        ProjectionMatrixBuffer projectionBuffer = new ProjectionMatrixBuffer("yaiconr_item_frame");

        try {
            TrackingItemStackRenderState renderState = new TrackingItemStackRenderState();
            minecraft.getItemModelResolver().updateForTopItem(renderState, itemStack, ItemDisplayContext.GUI, minecraft.level, null, 0);
            if (renderState.isEmpty()) {
                throw new IllegalStateException("Resolved item render state is empty.");
            }

            this.renderToTarget(minecraft, target, projectionBuffer, renderState, size);
            return this.capturePngBytes(target);
        } finally {
            projectionBuffer.close();
            target.destroyBuffers();
        }
    }

    private void renderToTarget(
        Minecraft minecraft,
        TextureTarget target,
        ProjectionMatrixBuffer projectionBuffer,
        TrackingItemStackRenderState renderState,
        int size
    ) {
        GpuTexture colorTexture = requireTexture(target.getColorTexture(), "color");
        GpuTexture depthTexture = requireTexture(target.getDepthTexture(), "depth");
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.clearColorAndDepthTextures(colorTexture, TRANSPARENT, depthTexture, 1.0);

        Projection projection = new Projection();
        projection.setupOrtho(-1000.0F, 1000.0F, size, size, true);

        RenderSystem.backupProjectionMatrix();
        RenderSystem.outputColorTextureOverride = target.getColorTextureView();
        RenderSystem.outputDepthTextureOverride = target.getDepthTextureView();

        try {
            GpuBufferSlice projectionSlice = projectionBuffer.getBuffer(projection);
            RenderSystem.setProjectionMatrix(projectionSlice, ProjectionType.ORTHOGRAPHIC);
            this.renderGuiItem(minecraft, renderState, size);
        } finally {
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
            RenderSystem.restoreProjectionMatrix();
        }
    }

    private void renderGuiItem(Minecraft minecraft, TrackingItemStackRenderState renderState, int size) {
        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.translate(size / 2.0F, size / 2.0F, 0.0F);
        poseStack.scale(size, -size, size);

        try {
            RenderSystem.enableScissorForRenderTypeDraws(0, 0, size, size);
            minecraft.gameRenderer.getLighting().setupFor(renderState.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
            renderState.submit(poseStack, minecraft.gameRenderer.getSubmitNodeStorage(), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            minecraft.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
            minecraft.renderBuffers().bufferSource().endBatch();
        } finally {
            RenderSystem.disableScissorForRenderTypeDraws();
            poseStack.popPose();
        }
    }

    private byte[] capturePngBytes(TextureTarget target) {
        GpuTexture colorTexture = requireTexture(target.getColorTexture(), "color");
        long byteSize = (long)target.width * target.height * colorTexture.getFormat().pixelSize();
        GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "yaiconr_screenshot_buffer", SCREENSHOT_BUFFER_USAGE, byteSize);

        try {
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToBuffer(colorTexture, buffer, 0L, () -> {
            }, 0);

            try (GpuFence fence = encoder.createFence()) {
                while (!fence.awaitCompletion(1_000_000L)) {
                }
            }

            try (GpuBuffer.MappedView mappedView = encoder.mapBuffer(buffer, true, false);
                 NativeImage image = new NativeImage(target.width, target.height, false)) {
                for (int y = 0; y < target.height; y++) {
                    for (int x = 0; x < target.width; x++) {
                        int abgr = mappedView.data().getInt((x + y * target.width) * colorTexture.getFormat().pixelSize());
                        image.setPixelABGR(x, target.height - y - 1, abgr);
                    }
                }

                return this.encodePng(image);
            }
        } finally {
            buffer.close();
        }
    }

    private byte[] encodePng(NativeImage image) {
        try {
            Path tempFile = Files.createTempFile("yaiconr-item-frame-", ".png");
            try {
                image.writeToFile(tempFile);
                return Files.readAllBytes(tempFile);
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to encode rendered item frame as PNG.", exception);
        }
    }

    private static GpuTexture requireTexture(GpuTexture texture, String name) {
        if (texture == null) {
            throw new IllegalStateException("Render target " + name + " texture is not available.");
        }
        return texture;
    }
}
