package com.cadastreinvent.mobile.data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "photos",
        indices = {
                @Index("taskId"),
                @Index(value = "appLocalId", unique = true)
        }
)
public class PhotoEntity {

    @PrimaryKey(autoGenerate = true)
    private long localId;

    @NonNull
    private String appLocalId;

    @NonNull
    private String taskId;

    private String localFilePath;

    private double latitude;

    private double longitude;

    private double azimuth;

    private long captureDate;

    private SyncStatus syncStatus;

    public PhotoEntity(@NonNull String appLocalId, @NonNull String taskId, String localFilePath, double latitude, double longitude, double azimuth, long captureDate, SyncStatus syncStatus) {
        this.appLocalId = appLocalId;
        this.taskId = taskId;
        this.localFilePath = localFilePath;
        this.latitude = latitude;
        this.longitude = longitude;
        this.azimuth = azimuth;
        this.captureDate = captureDate;
        this.syncStatus = syncStatus;
    }

    public long getLocalId() {
        return localId;
    }

    public void setLocalId(long localId) {
        this.localId = localId;
    }

    @NonNull
    public String getAppLocalId() {
        return appLocalId;
    }

    public void setAppLocalId(@NonNull String appLocalId) {
        this.appLocalId = appLocalId;
    }

    @NonNull
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(@NonNull String taskId) {
        this.taskId = taskId;
    }

    public String getLocalFilePath() {
        return localFilePath;
    }

    public void setLocalFilePath(String localFilePath) {
        this.localFilePath = localFilePath;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getAzimuth() {
        return azimuth;
    }

    public void setAzimuth(double azimuth) {
        this.azimuth = azimuth;
    }

    public long getCaptureDate() {
        return captureDate;
    }

    public void setCaptureDate(long captureDate) {
        this.captureDate = captureDate;
    }

    public SyncStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(SyncStatus syncStatus) {
        this.syncStatus = syncStatus;
    }
}