package com.cadastreinvent.mobile.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.cadastreinvent.mobile.data.local.entities.ObservationEntity;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;

import java.util.List;

@Dao
public interface ObservationDao {

    @Insert
    void insertObservation(ObservationEntity observation);

    @Query("SELECT * FROM observations WHERE appLocalId = :appLocalId LIMIT 1")
    ObservationEntity getByAppLocalId(String appLocalId);

    @Query("SELECT * FROM observations WHERE syncStatus = :status")
    List<ObservationEntity> getObservationsBySyncStatus(SyncStatus status);

    @Query("UPDATE observations SET syncStatus = :newStatus WHERE localId = :id")
    void updateObservationSyncStatus(long id, SyncStatus newStatus);

    @Query("DELETE FROM observations WHERE syncStatus = :status")
    void deleteObservationsBySyncStatus(SyncStatus status);
}