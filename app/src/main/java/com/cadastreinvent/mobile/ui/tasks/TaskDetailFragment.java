package com.cadastreinvent.mobile.ui.tasks;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.entities.PhotoEntity;
import com.cadastreinvent.mobile.data.local.entities.TaskEntity;
import com.cadastreinvent.mobile.domain.repositories.InspectionRepository;
import com.cadastreinvent.mobile.ui.camera.CameraActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.UUID;

public class TaskDetailFragment extends Fragment {

    private TaskViewModel taskViewModel;
    private String taskId;
    private TaskEntity currentTaskEntity;

    private TextView detailRefTextView;
    private TextView detailStatusTextView;
    private MaterialCardView reworkReasonCard;
    private TextView reworkReasonText;

    private MaterialButton btnMap;
    private MaterialButton btnStart;
    private MaterialButton btnCamera;
    private MaterialButton btnForm;
    private MaterialButton btnComplete;

    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            taskId = getArguments().getString("taskId");
        }

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        handleCameraResult(result.getData());
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        detailRefTextView = view.findViewById(R.id.detailRefTextView);
        detailStatusTextView = view.findViewById(R.id.detailStatusTextView);
        reworkReasonCard = view.findViewById(R.id.reworkReasonCard);
        reworkReasonText = view.findViewById(R.id.reworkReasonText);

        btnMap = view.findViewById(R.id.btnMap);
        btnStart = view.findViewById(R.id.btnStart);
        btnCamera = view.findViewById(R.id.btnCamera);
        btnForm = view.findViewById(R.id.btnForm);
        btnComplete = view.findViewById(R.id.btnComplete);
        ImageButton backButton = view.findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        taskViewModel = new ViewModelProvider(requireActivity(), new TaskViewModelFactory(requireContext())).get(TaskViewModel.class);

        taskViewModel.getCurrentTask().observe(getViewLifecycleOwner(), task -> {
            if (task != null) {
                currentTaskEntity = task;
                updateUI(task);
            }
        });

        btnMap.setOnClickListener(v -> {
            if (currentTaskEntity != null) {
                Intent intent = new Intent(requireContext(), TaskMapActivity.class);
                intent.putExtra("TARGET_LAT", currentTaskEntity.getTargetLat());
                intent.putExtra("TARGET_LON", currentTaskEntity.getTargetLon());
                intent.putExtra("SPATIAL_REF", currentTaskEntity.getSpatialUnitReference());
                startActivity(intent);
            }
        });

        btnStart.setOnClickListener(v -> taskViewModel.startTask(taskId));

        btnCamera.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CameraActivity.class);
            cameraLauncher.launch(intent);
        });

        btnForm.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("taskId", taskId);
            Navigation.findNavController(v).navigate(R.id.action_taskDetailFragment_to_inspectionFormFragment, args);
        });

        btnComplete.setOnClickListener(v -> taskViewModel.completeTask(taskId));

        if (taskId != null) {
            taskViewModel.loadTaskById(taskId);
        }
    }

    private void updateUI(TaskEntity task) {
        detailRefTextView.setText(task.getSpatialUnitReference());

        String statusText;
        String bgColor;

        btnStart.setVisibility(View.GONE);
        btnCamera.setVisibility(View.GONE);
        btnForm.setVisibility(View.GONE);
        btnComplete.setVisibility(View.GONE);

        switch (task.getState()) {
            case 1:
                statusText = "НАЗНАЧЕНО";
                bgColor = "#F59E0B";
                btnStart.setVisibility(View.VISIBLE);
                break;
            case 2:
                statusText = "В РАБОТЕ";
                bgColor = "#3B82F6";
                btnCamera.setVisibility(View.VISIBLE);
                btnForm.setVisibility(View.VISIBLE);
                btnComplete.setVisibility(View.VISIBLE);
                break;
            case 3:
            case 4:
                statusText = task.getState() == 3 ? "ОЖИДАЕТ ПРОВЕРКИ" : "УТВЕРЖДЕНО";
                bgColor = "#10B981";
                break;
            default:
                statusText = "ОТКЛОНЕНО";
                bgColor = "#EF4444";
                break;
        }

        if (task.getState() == 2 && task.getRejectionReason() != null && !task.getRejectionReason().isEmpty()) {
            reworkReasonCard.setVisibility(View.VISIBLE);
            reworkReasonText.setText("Требуется доработка:\n" + task.getRejectionReason());
        } else {
            reworkReasonCard.setVisibility(View.GONE);
        }

        detailStatusTextView.setText(statusText);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgColor));
        gd.setCornerRadius(16f);
        detailStatusTextView.setBackground(gd);
    }

    private void handleCameraResult(Intent data) {
        String path = data.getStringExtra("photo_path");
        double lat = data.getDoubleExtra("latitude", 0.0);
        double lon = data.getDoubleExtra("longitude", 0.0);
        double azimuth = data.getDoubleExtra("azimuth", 0.0);

        if (path != null) {
            new Thread(() -> {
                try {
                    AppDatabase db = AppDatabase.getInstance(requireContext());
                    InspectionRepository repo = new InspectionRepository(null, db, requireContext());
                    PhotoEntity photo = new PhotoEntity(
                            UUID.randomUUID().toString(),
                            taskId,
                            path,
                            lat,
                            lon,
                            azimuth,
                            System.currentTimeMillis(),
                            null
                    );
                    repo.savePhotoLocally(photo);

                    requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Фото сохранено и поставлено в очередь.", Toast.LENGTH_SHORT).show());
                } catch (Exception e) {
                    requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Ошибка сохранения фото", Toast.LENGTH_SHORT).show());
                }
            }).start();
        }
    }
}