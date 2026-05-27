package com.zerodegress.yaiconrenderer.export;

import java.util.List;

import com.zerodegress.yaiconrenderer.collect.CollectedItem;
import com.zerodegress.yaiconrenderer.exception.FolderFileManagerException;
import com.zerodegress.yaiconrenderer.file.FolderFileManager;
import com.zerodegress.yaiconrenderer.meta.CollectedItemToItemMetaMapper;

public final class ModItemExportTask {
    private final String modId;
    private final List<CollectedItem> collectedItems;
    private final CollectedItemToItemMetaMapper itemMetaMapper;
    private final FolderFileManager fileManager;
    private final StringBuilder contentBuilder = new StringBuilder();
    private int nextIndex;

    public ModItemExportTask(
        String modId,
        List<CollectedItem> collectedItems,
        CollectedItemToItemMetaMapper itemMetaMapper,
        FolderFileManager fileManager
    ) {
        this.modId = modId;
        this.collectedItems = collectedItems;
        this.itemMetaMapper = itemMetaMapper;
        this.fileManager = fileManager;
    }

    public String modId() {
        return this.modId;
    }

    public int totalItems() {
        return this.collectedItems.size();
    }

    public boolean isComplete() {
        return this.nextIndex >= this.collectedItems.size();
    }

    public void processNextItem() {
        if (this.isComplete()) {
            return;
        }

        if (this.nextIndex > 0) {
            this.contentBuilder.append('\n');
        }
        this.contentBuilder.append(this.itemMetaMapper.map(this.collectedItems.get(this.nextIndex)).toJsonObject());
        this.nextIndex++;
    }

    public ModItemExportResult finish() throws FolderFileManagerException {
        String fileName = this.modId + ".json";
        if (!this.collectedItems.isEmpty()) {
            this.contentBuilder.append('\n');
        }
        this.fileManager.writeFile(fileName, this.contentBuilder.toString());
        return new ModItemExportResult(this.modId, ModItemJsonExporter.DEFAULT_OUTPUT_DIR.resolve(fileName), this.collectedItems.size());
    }
}
