package com.cadastreinvent.mobile.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.data.api.ApiClient;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import com.cadastreinvent.mobile.domain.repositories.InspectionRepository;
import com.cadastreinvent.mobile.ui.login.LoginActivity;
import com.google.android.material.button.MaterialButton;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {
    private TextView syncStatusText;
    private TextView queueSizeText;
    private ProgressBar progressIndicator;
    private ExecutorService executorService;
    private InspectionRepository repository;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newSingleThreadExecutor();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        syncStatusText = view.findViewById(R.id.syncStatusText);
        queueSizeText = view.findViewById(R.id.queueSizeText);
        progressIndicator = view.findViewById(R.id.progressIndicator);
        MaterialButton forceSyncBtn = view.findViewById(R.id.forceSyncBtn);
        MaterialButton logoutBtn = view.findViewById(R.id.logoutBtn);

        try {
            repository = new InspectionRepository(
                    ApiClient.getInstance(new SecureStorage(requireContext())).createService(com.cadastreinvent.mobile.data.api.InspectionApi.class),
                    AppDatabase.getInstance(requireContext()),
                    requireContext()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        forceSyncBtn.setOnClickListener(v -> {
            progressIndicator.setIndeterminate(true);
            if (repository != null) {
                repository.scheduleSync();
            }
        });

        logoutBtn.setOnClickListener(v -> {
            try {
                SecureStorage secureStorage = new SecureStorage(requireContext());
                secureStorage.clearAll();
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        WorkManager.getInstance(requireContext()).getWorkInfosForUniqueWorkLiveData("InspectionSyncWorker")
                .observe(getViewLifecycleOwner(), workInfos -> {
                    if (workInfos != null && !workInfos.isEmpty()) {
                        WorkInfo info = workInfos.get(0);
                        if (info.getState() == WorkInfo.State.RUNNING) {
                            syncStatusText.setText("Статус: Синхронизация...");
                            progressIndicator.setIndeterminate(true);
                        } else if (info.getState() == WorkInfo.State.SUCCEEDED) {
                            syncStatusText.setText("Статус: Синхронизировано");
                            progressIndicator.setIndeterminate(false);
                            progressIndicator.setProgress(100);
                            updateQueueSize();
                        } else if (info.getState() == WorkInfo.State.FAILED || info.getState() == WorkInfo.State.CANCELLED) {
                            syncStatusText.setText("Статус: Ошибка сети/Отменено");
                            progressIndicator.setIndeterminate(false);
                            progressIndicator.setProgress(0);
                        }
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        updateQueueSize();
    }

    private void updateQueueSize() {
        executorService.execute(() -> {
            int pendingCount = AppDatabase.getInstance(requireContext()).actionLogDao().getPendingActions(SyncStatus.PENDING).size();
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> queueSizeText.setText("Элементов в очереди: " + pendingCount));
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) executorService.shutdown();
    }
}