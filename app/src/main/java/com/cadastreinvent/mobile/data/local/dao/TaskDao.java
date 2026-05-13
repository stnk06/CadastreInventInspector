package com.cadastreinvent.mobile.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.cadastreinvent.mobile.data.local.entities.TaskEntity;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTasks(List<TaskEntity> tasks);

    @Query("SELECT * FROM tasks ORDER BY deadline ASC")
    List<TaskEntity> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    TaskEntity getTaskById(String taskId);

    @Query("UPDATE tasks SET state = :newState WHERE id = :taskId")
    void updateTaskState(String taskId, int newState);

    @Query("DELETE FROM tasks")
    void clearAllTasks();
}