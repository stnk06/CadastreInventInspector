package com.cadastreinvent.mobile.data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "observations",
        indices = {
                @Index("taskId"),
                @Index(value = "appLocalId", unique = true)
        }
)
public class ObservationEntity {

    @PrimaryKey(autoGenerate = true)
    private long localId;

    @NonNull
    private String appLocalId;

    @NonNull
    private String taskId;

    private int category;

    private String remarksJson;

    private long observationDate;

    private SyncStatus syncStatus;

    public ObservationEntity(@NonNull String appLocalId, @NonNull String taskId, int category, String remarksJson, long observationDate, SyncStatus syncStatus) {
        this.appLocalId = appLocalId;
        this.taskId = taskId;
        this.category = category;
        this.remarksJson = remarksJson;
        this.observationDate = observationDate;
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

    public int getCategory() {
        return category;
    }

    public void setCategory(int category) {
        this.category = category;
    }

    public String getRemarksJson() {
        return remarksJson;
    }

    public void setRemarksJson(String remarksJson) {
        this.remarksJson = remarksJson;
    }

    public long getObservationDate() {
        return observationDate;
    }

    public void setObservationDate(long observationDate) {
        this.observationDate = observationDate;
    }

    public SyncStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(SyncStatus syncStatus) {
        this.syncStatus = syncStatus;
    }
}