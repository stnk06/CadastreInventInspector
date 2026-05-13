package com.cadastreinvent.mobile.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.cadastreinvent.mobile.data.local.dao.ActionLogDao;
import com.cadastreinvent.mobile.data.local.dao.ObservationDao;
import com.cadastreinvent.mobile.data.local.dao.PhotoDao;
import com.cadastreinvent.mobile.data.local.dao.TaskDao;
import com.cadastreinvent.mobile.data.local.entities.ActionLogEntity;
import com.cadastreinvent.mobile.data.local.entities.ObservationEntity;
import com.cadastreinvent.mobile.data.local.entities.PhotoEntity;
import com.cadastreinvent.mobile.data.local.entities.TaskEntity;

// Увеличили версию БД из-за добавления нового поля
@Database(entities = {TaskEntity.class, PhotoEntity.class, ObservationEntity.class, ActionLogEntity.class}, version = 5, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract TaskDao taskDao();
    public abstract PhotoDao photoDao();
    public abstract ObservationDao observationDao();
    public abstract ActionLogDao actionLogDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "cadastre_offline_db"
                            )
                            .fallbackToDestructiveMigration() // Позволит пересоздать БД без крэша при смене версии
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}