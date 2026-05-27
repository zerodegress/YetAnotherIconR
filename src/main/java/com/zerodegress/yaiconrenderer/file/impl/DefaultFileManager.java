package com.zerodegress.yaiconrenderer.file.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.annotation.Nonnull;

import com.zerodegress.yaiconrenderer.exception.FolderFileManagerException;
import com.zerodegress.yaiconrenderer.file.FolderFileManager;

public final class DefaultFileManager implements FolderFileManager {
    @Nonnull
    private final Path base;

    public DefaultFileManager(Path base) {
        this.base = base;
    }

	@Override
	public void writeFile(String fileName, String content) throws FolderFileManagerException {
        Path targetPath = this.base.resolve(fileName);
        Path targetParentPath = targetPath.getParent();
        try {
            if (targetParentPath != null) {
                Files.createDirectories(targetParentPath);
            }
        } catch (IOException e) {
            throw new FolderFileManagerException(String.format("文件夹不存在：%s", targetParentPath));
        }
        if (Files.exists(targetPath) && Files.isDirectory(targetPath)) {
            throw new FolderFileManagerException(String.format("目标文件为文件夹：%s", targetPath));
        }
        try {
            Files.writeString(targetPath, content);
        } catch (IOException e) {
            throw new FolderFileManagerException(String.format("写入目标文件失败：%s", targetPath));
        }
	}

	@Override
	public String readFile(String fileName) throws FolderFileManagerException {
	    Path targetPath = this.base.resolve(fileName);
		if(Files.notExists(targetPath)) {
            throw new FolderFileManagerException(String.format("目标文件不存在：%s", targetPath));
        }
        try {
            return Files.readString(targetPath);
        } catch(IOException e) {
            throw new FolderFileManagerException(String.format("读取目标文件失败：%s", targetPath));
        }
	}

}
