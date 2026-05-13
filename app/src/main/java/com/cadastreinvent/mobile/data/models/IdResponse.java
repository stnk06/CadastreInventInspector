package com.cadastreinvent.mobile.data.models;

import com.google.gson.annotations.SerializedName;

public class IdResponse {
    @SerializedName("id")
    private String id;

    public String getId() {
        return id;
    }
}