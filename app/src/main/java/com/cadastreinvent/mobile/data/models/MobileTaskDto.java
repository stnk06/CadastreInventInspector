package com.cadastreinvent.mobile.data.models;

import com.google.gson.annotations.SerializedName;

public class MobileTaskDto {
    @SerializedName("id")
    private String id;

    @SerializedName("spatialUnitReference")
    private String spatialUnitReference;

    @SerializedName("state")
    private int state;

    @SerializedName("deadline")
    private String deadline;

    @SerializedName("longitude")
    private double longitude;

    @SerializedName("latitude")
    private double latitude;

    @SerializedName("rejectionReason")
    private String rejectionReason;

    @SerializedName("currentCharacteristicsJson")
    private String currentCharacteristicsJson;

    public String getId() {
        return id;
    }

    public String getSpatialUnitReference() {
        return spatialUnitReference;
    }

    public int getState() {
        return state;
    }

    public String getDeadline() {
        return deadline;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getCurrentCharacteristicsJson() {
        return currentCharacteristicsJson;
    }
}