package com.cadastreinvent.mobile.ui.tasks;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.cadastreinvent.mobile.data.api.ApiClient;
import com.cadastreinvent.mobile.data.api.InspectionApi;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import com.cadastreinvent.mobile.domain.repositories.InspectionRepository;

public class TaskViewModelFactory implements ViewModelProvider.Factory {

    private final Context context;

    public TaskViewModelFactory(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(TaskViewModel.class)) {
            try {
                SecureStorage secureStorage = new SecureStorage(context);
                InspectionApi api = ApiClient.getInstance(secureStorage).createService(InspectionApi.class);
                AppDatabase db = AppDatabase.getInstance(context);
                InspectionRepository repository = new InspectionRepository(api, db, context);
                // Убрано внедрение InspectionApi в TaskViewModel, так как все запросы теперь идут через репозиторий локально
                return (T) new TaskViewModel(repository, db.taskDao());
            } catch (Exception e) {
                throw new RuntimeException("Failed to create TaskViewModel", e);
            }
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}