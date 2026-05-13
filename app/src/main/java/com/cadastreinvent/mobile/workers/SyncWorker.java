package com.cadastreinvent.mobile.workers;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.cadastreinvent.mobile.data.api.ApiClient;
import com.cadastreinvent.mobile.data.api.InspectionApi;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.dao.ActionLogDao;
import com.cadastreinvent.mobile.data.local.dao.ObservationDao;
import com.cadastreinvent.mobile.data.local.dao.PhotoDao;
import com.cadastreinvent.mobile.data.local.entities.ActionLogEntity;
import com.cadastreinvent.mobile.data.local.entities.ActionType;
import com.cadastreinvent.mobile.data.local.entities.ObservationEntity;
import com.cadastreinvent.mobile.data.local.entities.PhotoEntity;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;
import com.cadastreinvent.mobile.data.models.AddObservationRequest;
import com.cadastreinvent.mobile.data.models.IdResponse;
import com.cadastreinvent.mobile.data.models.PresignRequest;
import com.cadastreinvent.mobile.data.models.PresignResponse;
import com.cadastreinvent.mobile.data.models.UploadPhotoMetadataRequest;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

public class SyncWorker extends Worker {

    private final ObservationDao observationDao;
    private final PhotoDao photoDao;
    private final ActionLogDao actionLogDao;
    private final InspectionApi inspectionApi;
    private final OkHttpClient httpClient;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        try {
            SecureStorage secureStorage = new SecureStorage(context);
            this.inspectionApi = ApiClient.getInstance(secureStorage).createService(InspectionApi.class);
            AppDatabase appDatabase = AppDatabase.getInstance(context);
            this.observationDao = appDatabase.observationDao();
            this.photoDao = appDatabase.photoDao();
            this.actionLogDao = appDatabase.actionLogDao();
            this.httpClient = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();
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
            // Статусы задач (Start/Complete) обрабатываются в отдельном высокоприоритетном StatusSyncWorker
            if (action.getActionType() == ActionType.START || action.getActionType() == ActionType.COMPLETE) {
                continue;
            }

            actionLogDao.updateActionStatus(action.getLocalId(), SyncStatus.UPLOADING);
            boolean success = false;

            if (action.getActionType() == ActionType.OBSERVATION) {
                ObservationEntity obs = observationDao.getByAppLocalId(action.getReferenceId());
                if (obs != null) {
                    success = syncObservation(obs);
                    if (success) {
                        observationDao.updateObservationSyncStatus(obs.getLocalId(), SyncStatus.SYNCED);
                    }
                } else {
                    success = true; // Запись не найдена, пропускаем
                }
            } else if (action.getActionType() == ActionType.PHOTO) {
                PhotoEntity photo = photoDao.getByAppLocalId(action.getReferenceId());
                if (photo != null) {
                    success = syncPhoto(photo);
                    if (success) {
                        photoDao.updatePhotoSyncStatus(photo.getLocalId(), SyncStatus.SYNCED);
                        deleteLocalFile(photo.getLocalFilePath());
                    }
                } else {
                    success = true;
                }
            }

            if (success) {
                actionLogDao.updateActionStatus(action.getLocalId(), SyncStatus.SYNCED);
            } else {
                actionLogDao.updateActionStatus(action.getLocalId(), SyncStatus.PENDING);
                hasFailures = true;
            }
        }

        actionLogDao.deleteActionsByStatus(SyncStatus.SYNCED);
        observationDao.deleteObservationsBySyncStatus(SyncStatus.SYNCED);
        photoDao.deletePhotosBySyncStatus(SyncStatus.SYNCED);

        if (hasFailures) {
            return Result.retry();
        }

        return Result.success();
    }

    private boolean syncObservation(ObservationEntity obs) {
        try {
            String isoDate = Instant.ofEpochMilli(obs.getObservationDate()).toString();
            AddObservationRequest request = new AddObservationRequest(
                    obs.getTaskId(),
                    obs.getCategory(),
                    obs.getRemarksJson(),
                    isoDate,
                    obs.getAppLocalId()
            );

            Call<IdResponse> call = inspectionApi.addObservation(request);
            Response<IdResponse> response = call.execute();

            return response.isSuccessful() || response.code() == 409 || (response.code() >= 400 && response.code() < 500);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean syncPhoto(PhotoEntity photo) {
        try {
            File file = new File(photo.getLocalFilePath());
            if (!file.exists() || !file.isFile()) {
                return true; // Файл удален локально
            }

            // Шаг 1: Запрос Presigned URL
            PresignRequest presignReq = new PresignRequest(file.getName(), "image/jpeg");
            Response<PresignResponse> presignRes = inspectionApi.getPresignedUrl(presignReq).execute();

            if (!presignRes.isSuccessful() || presignRes.body() == null) {
                return false;
            }

            String uploadUrl = presignRes.body().getUploadUrl();
            String finalUrl = presignRes.body().getFinalUrl();

            // Шаг 2: Прямая загрузка байтов в S3 MinIO
            RequestBody fileBody = RequestBody.create(MediaType.parse("image/jpeg"), file);
            Request s3Request = new Request.Builder()
                    .url(uploadUrl)
                    .put(fileBody)
                    .build();

            okhttp3.Response s3Response = httpClient.newCall(s3Request).execute();

            if (!s3Response.isSuccessful()) {
                return false;
            }

            // Шаг 3: Сохранение метаданных (координат) на бэкенде
            String isoDate = Instant.ofEpochMilli(photo.getCaptureDate()).toString();
            UploadPhotoMetadataRequest metadataReq = new UploadPhotoMetadataRequest(
                    photo.getTaskId(),
                    finalUrl,
                    photo.getLongitude(),
                    photo.getLatitude(),
                    photo.getAzimuth(),
                    isoDate,
                    photo.getAppLocalId()
            );

            Call<IdResponse> metaCall = inspectionApi.uploadPhotoMetadata(metadataReq);
            Response<IdResponse> metaResponse = metaCall.execute();

            return metaResponse.isSuccessful() || metaResponse.code() == 409 || (metaResponse.code() >= 400 && metaResponse.code() < 500);
        } catch (Exception e) {
            return false;
        }
    }

    private void deleteLocalFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) return;
        try {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        } catch (SecurityException ignored) {
        }
    }
}