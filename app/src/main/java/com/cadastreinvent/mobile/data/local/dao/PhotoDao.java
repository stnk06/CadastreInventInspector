package com.cadastreinvent.mobile.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.cadastreinvent.mobile.data.local.entities.PhotoEntity;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;

import java.util.List;

@Dao
public interface PhotoDao {

    @Insert
    void insertPhoto(PhotoEntity photo);

    @Query("SELECT * FROM photos WHERE appLocalId = :appLocalId LIMIT 1")
    PhotoEntity getByAppLocalId(String appLocalId);

    @Query("SELECT * FROM photos WHERE syncStatus = :status")
    List<PhotoEntity> getPhotosBySyncStatus(SyncStatus status);

    @Query("UPDATE photos SET syncStatus = :newStatus WHERE localId = :id")
    void updatePhotoSyncStatus(long id, SyncStatus newStatus);

    @Query("DELETE FROM photos WHERE syncStatus = :status")
    void deletePhotosBySyncStatus(SyncStatus status);
}