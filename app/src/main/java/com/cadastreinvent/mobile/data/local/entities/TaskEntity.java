package com.cadastreinvent.mobile.data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {

    @PrimaryKey
    @NonNull
    private String id;

    private String spatialUnitReference;

    private double targetLat;

    private double targetLon;

    private long deadline;

    private String description;

    private int state;

    private String rejectionReason;

    // НОВОЕ ПОЛЕ В БД Room
    private String currentCharacteristicsJson;

    public TaskEntity(@NonNull String id, String spatialUnitReference, double targetLat, double targetLon, long deadline, String description, int state, String rejectionReason, String currentCharacteristicsJson) {
        this.id = id;
        this.spatialUnitReference = spatialUnitReference;
        this.targetLat = targetLat;
        this.targetLon = targetLon;
        this.deadline = deadline;
        this.description = description;
        this.state = state;
        this.rejectionReason = rejectionReason;
        this.currentCharacteristicsJson = currentCharacteristicsJson;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getSpatialUnitReference() {
        return spatialUnitReference;
    }

    public void setSpatialUnitReference(String spatialUnitReference) {
        this.spatialUnitReference = spatialUnitReference;
    }

    public double getTargetLat() {
        return targetLat;
    }

    public void setTargetLat(double targetLat) {
        this.targetLat = targetLat;
    }

    public double getTargetLon() {
        return targetLon;
    }

    public void setTargetLon(double targetLon) {
        this.targetLon = targetLon;
    }

    public long getDeadline() {
        return deadline;
    }

    public void setDeadline(long deadline) {
        this.deadline = deadline;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getCurrentCharacteristicsJson() {
        return currentCharacteristicsJson;
    }

    public void setCurrentCharacteristicsJson(String currentCharacteristicsJson) {
        this.currentCharacteristicsJson = currentCharacteristicsJson;
    }
}