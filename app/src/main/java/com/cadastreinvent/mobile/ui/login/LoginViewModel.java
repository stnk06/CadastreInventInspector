package com.cadastreinvent.mobile.ui.login;

import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cadastreinvent.mobile.domain.Result;
import com.cadastreinvent.mobile.domain.repositories.AuthRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final ExecutorService executorService;
    private final MutableLiveData<Result<Boolean>> loginState = new MutableLiveData<>();

    public LoginViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<Result<Boolean>> getLoginState() {
        return loginState;
    }

    public void login(String email, String password) {
        if (!isEmailValid(email)) {
            loginState.setValue(new Result.Error<>(new IllegalArgumentException("Некорректный формат email")));
            return;
        }
        if (!isPasswordValid(password)) {
            loginState.setValue(new Result.Error<>(new IllegalArgumentException("Пароль не может быть пустым")));
            return;
        }

        loginState.setValue(new Result.Loading<>());

        executorService.execute(() -> {
            Result<Boolean> result = authRepository.login(email, password);
            loginState.postValue(result);
        });
    }

    public boolean checkAutoLogin() {
        return authRepository.isUserLoggedIn();
    }

    private boolean isEmailValid(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isPasswordValid(String password) {
        return password != null && password.trim().length() > 0;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}