package com.cadastreinvent.mobile.domain.repositories;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.cadastreinvent.mobile.data.api.InspectionApi;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.dao.ActionLogDao;
import com.cadastreinvent.mobile.data.local.dao.ObservationDao;
import com.cadastreinvent.mobile.data.local.dao.PhotoDao;
import com.cadastreinvent.mobile.data.local.dao.TaskDao;
import com.cadastreinvent.mobile.data.local.entities.ActionLogEntity;
import com.cadastreinvent.mobile.data.local.entities.ActionType;
import com.cadastreinvent.mobile.data.local.entities.ObservationEntity;
import com.cadastreinvent.mobile.data.local.entities.PhotoEntity;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;
import com.cadastreinvent.mobile.data.local.entities.TaskEntity;
import com.cadastreinvent.mobile.data.models.MobileTaskDto;
import com.cadastreinvent.mobile.domain.Result;
import com.cadastreinvent.mobile.workers.StatusSyncWorker;
import com.cadastreinvent.mobile.workers.SyncWorker;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Response;

public class InspectionRepository {

    private final InspectionApi inspectionApi;
    private final TaskDao taskDao;
    private final PhotoDao photoDao;
    private final ObservationDao observationDao;
    private final ActionLogDao actionLogDao;
    private final WorkManager workManager;

    public InspectionRepository(InspectionApi inspectionApi, AppDatabase appDatabase, Context context) {
        this.inspectionApi = inspectionApi;
        this.taskDao = appDatabase.taskDao();
        this.photoDao = appDatabase.photoDao();
        this.observationDao = appDatabase.observationDao();
        this.actionLogDao = appDatabase.actionLogDao();
        this.workManager = WorkManager.getInstance(context);
    }

    public Result<Boolean> fetchAndCacheTasks() {
        try {
            Call<List<MobileTaskDto>> call = inspectionApi.getMyTasks();
            Response<List<MobileTaskDto>> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                List<MobileTaskDto> dtos = response.body();
                List<TaskEntity> entities = new ArrayList<>();

                for (MobileTaskDto dto : dtos) {
                    long deadlineMillis = Instant.parse(dto.getDeadline()).toEpochMilli();
                    entities.add(new TaskEntity(
                            dto.getId(),
                            dto.getSpatialUnitReference(),
                            dto.getLatitude(),
                            dto.getLongitude(),
                            deadlineMillis,
                            "Плановое обследование контура",
                            dto.getState(),
                            dto.getRejectionReason(),
                            dto.getCurrentCharacteristicsJson()
                    ));
                }

                taskDao.clearAllTasks();
                taskDao.insertTasks(entities);
                return new Result.Success<>(true);
            } else {
                return new Result.Error<>(new Exception("API Request failed with code: " + response.code()));
            }
        } catch (Exception e) {
            return new Result.Error<>(e);
        }
    }

    public List<TaskEntity> getLocalTasks() {
        return taskDao.getAllTasks();
    }

    public void startTaskLocally(String taskId) {
        taskDao.updateTaskState(taskId, 2); // 2 = InProgress
        ActionLogEntity action = new ActionLogEntity(taskId, ActionType.START, null, System.currentTimeMillis(), SyncStatus.PENDING);
        actionLogDao.insertActionLog(action);
        scheduleSync();
    }

    public void completeTaskLocally(String taskId) {
        taskDao.updateTaskState(taskId, 3); // 3 = Completed
        ActionLogEntity action = new ActionLogEntity(taskId, ActionType.COMPLETE, null, System.currentTimeMillis(), SyncStatus.PENDING);
        actionLogDao.insertActionLog(action);
        scheduleSync();
    }

    public void saveObservationLocally(ObservationEntity observation) {
        observation.setSyncStatus(SyncStatus.PENDING);
        observationDao.insertObservation(observation);
        ActionLogEntity action = new ActionLogEntity(observation.getTaskId(), ActionType.OBSERVATION, observation.getAppLocalId(), System.currentTimeMillis(), SyncStatus.PENDING);
        actionLogDao.insertActionLog(action);
        scheduleSync();
    }

    public void savePhotoLocally(PhotoEntity photo) {
        photo.setSyncStatus(SyncStatus.PENDING);
        photoDao.insertPhoto(photo);
        ActionLogEntity action = new ActionLogEntity(photo.getTaskId(), ActionType.PHOTO, photo.getAppLocalId(), System.currentTimeMillis(), SyncStatus.PENDING);
        actionLogDao.insertActionLog(action);
        scheduleSync();
    }

    public void scheduleSync() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest statusSyncRequest = new OneTimeWorkRequest.Builder(StatusSyncWorker.class)
                .setConstraints(constraints)
                .build();

        OneTimeWorkRequest dataSyncRequest = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .build();

        workManager.beginUniqueWork(
                "InspectionSyncChain",
                ExistingWorkPolicy.REPLACE,
                statusSyncRequest
        ).then(dataSyncRequest).enqueue();
    }
}