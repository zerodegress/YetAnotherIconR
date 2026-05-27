package com.zerodegress.yaiconrenderer.export;

import java.nio.file.Path;

public record ModItemExportResult(String modId, Path outputPath, int itemCount) {
}
