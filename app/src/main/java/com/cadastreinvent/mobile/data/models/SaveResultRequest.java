package com.cadastreinvent.mobile.data.models;

import com.google.gson.annotations.SerializedName;

public class SaveResultRequest {
    @SerializedName("status")
    private final int status;

    @SerializedName("conclusion")
    private final String conclusion;

    public SaveResultRequest(int status, String conclusion) {
        this.status = status;
        this.conclusion = conclusion;
    }

    public int getStatus() {
        return status;
    }

    public String getConclusion() {
        return conclusion;
    }
}