package com.cadastreinvent.mobile.ui.tasks;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cadastreinvent.mobile.data.local.dao.TaskDao;
import com.cadastreinvent.mobile.data.local.entities.TaskEntity;
import com.cadastreinvent.mobile.domain.Result;
import com.cadastreinvent.mobile.domain.repositories.InspectionRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskViewModel extends ViewModel {

    private final InspectionRepository repository;
    private final TaskDao taskDao;
    private final ExecutorService executorService;

    private final MutableLiveData<List<TaskEntity>> tasksLiveData = new MutableLiveData<>();
    private final MutableLiveData<Result<Boolean>> syncState = new MutableLiveData<>();
    private final MutableLiveData<TaskEntity> currentTask = new MutableLiveData<>();

    public TaskViewModel(InspectionRepository repository, TaskDao taskDao) {
        this.repository = repository;
        this.taskDao = taskDao;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<TaskEntity>> getTasks() {
        return tasksLiveData;
    }

    public LiveData<Result<Boolean>> getSyncState() {
        return syncState;
    }

    public LiveData<TaskEntity> getCurrentTask() {
        return currentTask;
    }

    public void loadLocalTasks() {
        executorService.execute(() -> {
            List<TaskEntity> localTasks = repository.getLocalTasks();
            tasksLiveData.postValue(localTasks);
        });
    }

    public void loadTaskById(String id) {
        executorService.execute(() -> {
            TaskEntity task = taskDao.getTaskById(id);
            currentTask.postValue(task);
        });
    }

    public void syncTasks() {
        syncState.setValue(new Result.Loading<>());
        executorService.execute(() -> {
            Result<Boolean> result = repository.fetchAndCacheTasks();
            if (result instanceof Result.Success) {
                loadLocalTasks();
            }
            syncState.postValue(result);
            repository.scheduleSync();
        });
    }

    public void startTask(String taskId) {
        executorService.execute(() -> {
            repository.startTaskLocally(taskId);
            loadTaskById(taskId);
            loadLocalTasks();
        });
    }

    public void completeTask(String taskId) {
        executorService.execute(() -> {
            repository.completeTaskLocally(taskId);
            loadTaskById(taskId);
            loadLocalTasks();
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}