package com.cadastreinvent.mobile.data.api;

import androidx.annotation.NonNull;

import com.cadastreinvent.mobile.data.storage.SecureStorage;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final SecureStorage secureStorage;

    public AuthInterceptor(SecureStorage secureStorage) {
        this.secureStorage = secureStorage;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();
        Request.Builder requestBuilder = originalRequest.newBuilder();

        String token = secureStorage.getAuthToken();
        if (token != null && !token.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + token);
        }

        requestBuilder.header("Accept", "application/json");
        requestBuilder.header("Content-Type", "application/json");

        Request newRequest = requestBuilder.build();
        return chain.proceed(newRequest);
    }
}