package com.lzh.dto;

public class UploadedFile {
    private String originalName;
    private String contentType;
    private byte[] content;

    public long getSize() { return content == null ? 0L : content.length; }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }
}
