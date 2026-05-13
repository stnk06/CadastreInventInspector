package com.cadastreinvent.mobile.ui.login;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.cadastreinvent.mobile.data.api.ApiClient;
import com.cadastreinvent.mobile.data.api.AuthApi;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import com.cadastreinvent.mobile.domain.repositories.AuthRepository;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class LoginViewModelFactory implements ViewModelProvider.Factory {

    private final Context context;

    public LoginViewModelFactory(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            try {
                SecureStorage secureStorage = new SecureStorage(context);
                ApiClient apiClient = ApiClient.getInstance(secureStorage);
                AuthApi authApi = apiClient.createService(AuthApi.class);
                AuthRepository authRepository = new AuthRepository(authApi, secureStorage);
                return (T) new LoginViewModel(authRepository);
            } catch (GeneralSecurityException | IOException e) {
                throw new RuntimeException("Failed to initialize secure storage", e);
            }
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}