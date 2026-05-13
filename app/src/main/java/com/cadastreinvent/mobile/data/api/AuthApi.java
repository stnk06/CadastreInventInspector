package com.cadastreinvent.mobile.data.api;

import com.cadastreinvent.mobile.data.models.AuthResponse;
import com.cadastreinvent.mobile.data.models.LoginRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {
    @POST("api/Auth/mobile-login")
    Call<AuthResponse> login(@Body LoginRequest request);
}