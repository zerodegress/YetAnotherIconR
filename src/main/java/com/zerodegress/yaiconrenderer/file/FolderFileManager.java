package com.zerodegress.yaiconrenderer.file;

import com.zerodegress.yaiconrenderer.exception.FolderFileManagerException;

public interface FolderFileManager {
    void writeFile(String fileName, String content) throws FolderFileManagerException;
    String readFile(String fileName) throws FolderFileManagerException;
}
