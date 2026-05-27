package com.zerodegress.yaiconrenderer.exception;

public class FolderFileManagerException extends Exception {
    private String msg;

    public FolderFileManagerException(String msg) {
        this.msg = msg;
    }

    public String getMessage() {
        return this.msg;
    }
}
