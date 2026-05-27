package com.zerodegress.yaiconrenderer.export;

import java.util.List;

import com.zerodegress.yaiconrenderer.collect.CollectedItem;
import com.zerodegress.yaiconrenderer.collect.ModCreativeTabItemCollector;
import com.zerodegress.yaiconrenderer.exception.FolderFileManagerException;
import com.zerodegress.yaiconrenderer.file.FolderFileManager;
import com.zerodegress.yaiconrenderer.file.impl.DefaultFileManager;
import com.zerodegress.yaiconrenderer.meta.CollectedItemToItemMetaMapper;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public final class ModItemExportManager {
    private final ModCreativeTabItemCollector collector;
    private final CollectedItemToItemMetaMapper itemMetaMapper;
    private final FolderFileManager fileManager;
    private ModItemExportTask activeTask;

    public ModItemExportManager() {
        this(new ModCreativeTabItemCollector(), new CollectedItemToItemMetaMapper(), new DefaultFileManager(ModItemJsonExporter.DEFAULT_OUTPUT_DIR));
    }

    public ModItemExportManager(
        ModCreativeTabItemCollector collector,
        CollectedItemToItemMetaMapper itemMetaMapper,
        FolderFileManager fileManager
    ) {
        this.collector = collector;
        this.itemMetaMapper = itemMetaMapper;
        this.fileManager = fileManager;
    }

    public boolean hasActiveTask() {
        return this.activeTask != null;
    }

    public String getActiveModId() {
        return this.activeTask == null ? null : this.activeTask.modId();
    }

    public ModItemExportTask start(String modId) {
        if (this.activeTask != null) {
            throw new IllegalStateException("An export task is already running for mod " + this.activeTask.modId() + ".");
        }

        List<CollectedItem> collectedItems = this.collector.collect(modId);
        this.activeTask = new ModItemExportTask(modId, collectedItems, this.itemMetaMapper, this.fileManager);
        return this.activeTask;
    }

    public void onClientTickPost(ClientTickEvent.Post event) {
        if (this.activeTask == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            this.activeTask = null;
            return;
        }

        try {
            this.activeTask.processNextItem();
            if (this.activeTask.isComplete()) {
                ModItemExportResult result = this.activeTask.finish();
                minecraft.gui.getChat().addClientSystemMessage(
                    Component.literal("Exported " + result.itemCount() + " items for mod " + result.modId() + " to " + result.outputPath())
                );
                this.activeTask = null;
            }
        } catch (FolderFileManagerException exception) {
            minecraft.gui.getChat().addClientSystemMessage(
                Component.literal("Failed to write export for mod " + this.activeTask.modId() + ": " + exception.getMessage())
            );
            this.activeTask = null;
        } catch (RuntimeException exception) {
            minecraft.gui.getChat().addClientSystemMessage(
                Component.literal("Failed to export items for mod " + this.activeTask.modId() + ": " + exception.getMessage())
            );
            this.activeTask = null;
        }
    }
}
