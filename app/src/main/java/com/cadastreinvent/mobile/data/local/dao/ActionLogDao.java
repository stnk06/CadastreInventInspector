package com.cadastreinvent.mobile.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.cadastreinvent.mobile.data.local.entities.ActionLogEntity;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;

import java.util.List;

@Dao
public interface ActionLogDao {

    @Insert
    void insertActionLog(ActionLogEntity actionLog);

    @Query("SELECT * FROM action_logs WHERE syncStatus = :status ORDER BY localId ASC")
    List<ActionLogEntity> getPendingActions(SyncStatus status);

    @Query("UPDATE action_logs SET syncStatus = :newStatus WHERE localId = :id")
    void updateActionStatus(long id, SyncStatus newStatus);

    @Query("DELETE FROM action_logs WHERE syncStatus = :status")
    void deleteActionsByStatus(SyncStatus status);
}