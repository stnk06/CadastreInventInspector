package com.cadastreinvent.mobile.domain.repositories;

import com.cadastreinvent.mobile.data.api.AuthApi;
import com.cadastreinvent.mobile.data.models.AuthResponse;
import com.cadastreinvent.mobile.data.models.LoginRequest;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import com.cadastreinvent.mobile.domain.Result;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Response;

public class AuthRepository {

    private final AuthApi authApi;
    private final SecureStorage secureStorage;

    public AuthRepository(AuthApi authApi, SecureStorage secureStorage) {
        this.authApi = authApi;
        this.secureStorage = secureStorage;
    }

    public Result<Boolean> login(String email, String password) {
        try {
            LoginRequest request = new LoginRequest(email, password);
            Call<AuthResponse> call = authApi.login(request);
            Response<AuthResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                AuthResponse authResponse = response.body();
                secureStorage.saveAuthToken(authResponse.getToken());
                secureStorage.saveUserId(authResponse.getUserId());
                return new Result.Success<>(true);
            } else {
                return new Result.Error<>(new Exception("Invalid credentials or server error. Code: " + response.code()));
            }
        } catch (IOException e) {
            return new Result.Error<>(new Exception("Network error occurred.", e));
        }
    }

    public void logout() {
        secureStorage.clearAll();
    }

    public boolean isUserLoggedIn() {
        return secureStorage.isLoggedIn();
    }
}