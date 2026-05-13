package com.cadastreinvent.mobile.data.models;

import com.google.gson.annotations.SerializedName;

public class AddObservationRequest {
    @SerializedName("inspectionTaskId")
    private final String inspectionTaskId;

    @SerializedName("category")
    private final int category;

    @SerializedName("remarksJson")
    private final String remarksJson;

    @SerializedName("observationDate")
    private final String observationDate;

    @SerializedName("appLocalId")
    private final String appLocalId;

    public AddObservationRequest(String inspectionTaskId, int category, String remarksJson, String observationDate, String appLocalId) {
        this.inspectionTaskId = inspectionTaskId;
        this.category = category;
        this.remarksJson = remarksJson;
        this.observationDate = observationDate;
        this.appLocalId = appLocalId;
    }

    public String getInspectionTaskId() {
        return inspectionTaskId;
    }

    public int getCategory() {
        return category;
    }

    public String getRemarksJson() {
        return remarksJson;
    }

    public String getObservationDate() {
        return observationDate;
    }

    public String getAppLocalId() {
        return appLocalId;
    }
}