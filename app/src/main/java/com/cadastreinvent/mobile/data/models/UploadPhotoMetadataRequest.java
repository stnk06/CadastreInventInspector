package com.cadastreinvent.mobile.data.models;

public class UploadPhotoMetadataRequest {
    private String inspectionTaskId;
    private String photoUrl;
    private double longitude;
    private double latitude;
    private double azimuth;
    private String captureDate;
    private String appLocalId;

    public UploadPhotoMetadataRequest(String inspectionTaskId, String photoUrl, double longitude, double latitude, double azimuth, String captureDate, String appLocalId) {
        this.inspectionTaskId = inspectionTaskId;
        this.photoUrl = photoUrl;
        this.longitude = longitude;
        this.latitude = latitude;
        this.azimuth = azimuth;
        this.captureDate = captureDate;
        this.appLocalId = appLocalId;
    }

    public String getInspectionTaskId() { return inspectionTaskId; }
    public String getPhotoUrl() { return photoUrl; }
    public double getLongitude() { return longitude; }
    public double getLatitude() { return latitude; }
    public double getAzimuth() { return azimuth; }
    public String getCaptureDate() { return captureDate; }
    public String getAppLocalId() { return appLocalId; }
}