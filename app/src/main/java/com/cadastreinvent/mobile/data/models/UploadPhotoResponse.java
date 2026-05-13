package com.cadastreinvent.mobile.data.models;

import com.google.gson.annotations.SerializedName;

public class UploadPhotoResponse {
    @SerializedName("photoId")
    private String photoId;

    @SerializedName("url")
    private String url;

    public String getPhotoId() {
        return photoId;
    }

    public String getUrl() {
        return url;
    }
}