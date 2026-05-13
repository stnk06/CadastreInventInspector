package com.cadastreinvent.mobile.data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "action_logs")
public class ActionLogEntity {

    @PrimaryKey(autoGenerate = true)
    private long localId;

    @NonNull
    private String taskId;

    @NonNull
    private ActionType actionType;

    private String referenceId;

    private long createdAt;

    private SyncStatus syncStatus;

    public ActionLogEntity(@NonNull String taskId, @NonNull ActionType actionType, String referenceId, long createdAt, SyncStatus syncStatus) {
        this.taskId = taskId;
        this.actionType = actionType;
        this.referenceId = referenceId;
        this.createdAt = createdAt;
        this.syncStatus = syncStatus;
    }

    public long getLocalId() {
        return localId;
    }

    public void setLocalId(long localId) {
        this.localId = localId;
    }

    @NonNull
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(@NonNull String taskId) {
        this.taskId = taskId;
    }

    @NonNull
    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(@NonNull ActionType actionType) {
        this.actionType = actionType;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public SyncStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(SyncStatus syncStatus) {
        this.syncStatus = syncStatus;
    }
}