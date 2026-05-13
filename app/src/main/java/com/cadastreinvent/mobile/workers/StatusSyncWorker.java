package com.cadastreinvent.mobile.workers;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.cadastreinvent.mobile.data.api.ApiClient;
import com.cadastreinvent.mobile.data.api.InspectionApi;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.dao.ActionLogDao;
import com.cadastreinvent.mobile.data.local.entities.ActionLogEntity;
import com.cadastreinvent.mobile.data.local.entities.ActionType;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import java.util.List;
import retrofit2.Response;

public class StatusSyncWorker extends Worker {

    private final ActionLogDao actionLogDao;
    private final InspectionApi inspectionApi;

    public StatusSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        try {
            SecureStorage secureStorage = new SecureStorage(context);
            this.inspectionApi = ApiClient.getInstance(secureStorage).createService(InspectionApi.class);
            AppDatabase appDatabase = AppDatabase.getInstance(context);
            this.actionLogDao = appDatabase.actionLogDao();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @NonNull
    @Override
    public Result doWork() {
        List<ActionLogEntity> pendingActions = actionLogDao.getPendingActions(SyncStatus.PENDING);
        boolean hasFailures = false;

        for (ActionLogEntity action : pendingActions) {
            if (action.getActionType() != ActionType.START && action.getActionType() != ActionType.COMPLETE) {
                continue;
            }

            actionLogDao.updateActionStatus(action.getLocalId(), SyncStatus.UPLOADING);
            boolean success = false;

            if (action.getActionType() == ActionType.START) {
                success = syncStartTask(action.getTaskId());
            } else if (action.getActionType() == ActionType.COMPLETE) {
                success = syncCompleteTask(action.getTaskId());
            }

            if (success) {
                actionLogDao.updateActionStatus(action.getLocalId(), SyncStatus.SYNCED);
            } else {
                actionLogDao.updateActionStatus(action.getLocalId(), SyncStatus.PENDING);
                hasFailures = true;
            }
        }

        actionLogDao.deleteActionsByStatus(SyncStatus.SYNCED);

        if (hasFailures) {
            return Result.retry();
        }

        return Result.success();
    }

    private boolean syncStartTask(String taskId) {
        try {
            Response<Void> response = inspectionApi.startTask(taskId).execute();
            return response.isSuccessful() || response.code() == 409;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean syncCompleteTask(String taskId) {
        try {
            Response<Void> response = inspectionApi.completeTask(taskId).execute();
            return response.isSuccessful() || response.code() == 409;
        } catch (Exception e) {
            return false;
        }
    }
}