package com.cadastreinvent.mobile.data.models;

public class PresignRequest {
    private String fileName;
    private String contentType;

    public PresignRequest(String fileName, String contentType) {
        this.fileName = fileName;
        this.contentType = contentType;
    }

    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
}