package com.cadastreinvent.mobile.data.api;

import com.cadastreinvent.mobile.data.models.AddObservationRequest;
import com.cadastreinvent.mobile.data.models.FormTemplateDto;
import com.cadastreinvent.mobile.data.models.IdResponse;
import com.cadastreinvent.mobile.data.models.MobileTaskDto;
import com.cadastreinvent.mobile.data.models.PresignRequest;
import com.cadastreinvent.mobile.data.models.PresignResponse;
import com.cadastreinvent.mobile.data.models.UploadPhotoMetadataRequest;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface InspectionApi {

    @GET("api/Inspection/forms/templates")
    Call<List<FormTemplateDto>> getFormTemplates();

    @GET("api/Inspection/mobile/my-tasks")
    Call<List<MobileTaskDto>> getMyTasks();

    @PUT("api/Inspection/tasks/{id}/start")
    Call<Void> startTask(@Path("id") String id);

    @PUT("api/Inspection/tasks/{id}/complete")
    Call<Void> completeTask(@Path("id") String id);

    @POST("api/Inspection/observations")
    Call<IdResponse> addObservation(@Body AddObservationRequest request);

    @POST("api/Inspection/mobile/photos/presign")
    Call<PresignResponse> getPresignedUrl(@Body PresignRequest request);

    @POST("api/Inspection/mobile/photos/metadata")
    Call<IdResponse> uploadPhotoMetadata(@Body UploadPhotoMetadataRequest request);
}