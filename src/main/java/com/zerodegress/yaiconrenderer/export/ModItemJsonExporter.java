package com.zerodegress.yaiconrenderer.export;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import com.zerodegress.yaiconrenderer.collect.CollectedItem;
import com.zerodegress.yaiconrenderer.collect.ModCreativeTabItemCollector;
import com.zerodegress.yaiconrenderer.exception.FolderFileManagerException;
import com.zerodegress.yaiconrenderer.file.FolderFileManager;
import com.zerodegress.yaiconrenderer.file.impl.DefaultFileManager;
import com.zerodegress.yaiconrenderer.meta.CollectedItemToItemMetaMapper;

import net.minecraft.client.Minecraft;

public final class ModItemJsonExporter {
    public static final Path DEFAULT_OUTPUT_DIR = Path.of("./YetAnotherIconRendererOutput");

    private final ModCreativeTabItemCollector collector;
    private final CollectedItemToItemMetaMapper itemMetaMapper;
    private final FolderFileManager fileManager;

    public ModItemJsonExporter() {
        this(new ModCreativeTabItemCollector(), new CollectedItemToItemMetaMapper(), new DefaultFileManager(DEFAULT_OUTPUT_DIR));
    }

    public ModItemJsonExporter(
        ModCreativeTabItemCollector collector,
        CollectedItemToItemMetaMapper itemMetaMapper,
        FolderFileManager fileManager
    ) {
        this.collector = collector;
        this.itemMetaMapper = itemMetaMapper;
        this.fileManager = fileManager;
    }

    public ModItemExportResult export(String modId) throws FolderFileManagerException {
        List<CollectedItem> collectedItems = Minecraft.getInstance().submit(() -> this.collector.collect(modId)).join();
        String content = collectedItems.stream()
            .map(this.itemMetaMapper::map)
            .map(itemMeta -> itemMeta.toJsonObject().toString())
            .collect(Collectors.joining("\n", "", collectedItems.isEmpty() ? "" : "\n"));
        String fileName = modId + ".json";
        this.fileManager.writeFile(fileName, content);
        return new ModItemExportResult(modId, DEFAULT_OUTPUT_DIR.resolve(fileName), collectedItems.size());
    }
}
