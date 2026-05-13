package com.cadastreinvent.mobile.ui.map;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.preference.PreferenceManager;
import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.entities.TaskEntity;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GlobalMapFragment extends Fragment {
    private MapView mapView;
    private ExecutorService executorService;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context ctx = requireActivity().getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        executorService = Executors.newSingleThreadExecutor();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_global_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        mapView = view.findViewById(R.id.mapView);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(12.0);

        loadTaskMarkers();
    }

    private void loadTaskMarkers() {
        executorService.execute(() -> {
            List<TaskEntity> tasks = AppDatabase.getInstance(requireContext()).taskDao().getAllTasks();
            requireActivity().runOnUiThread(() -> {
                if (!tasks.isEmpty() && tasks.get(0).getTargetLat() != 0) {
                    mapView.getController().setCenter(new GeoPoint(tasks.get(0).getTargetLat(), tasks.get(0).getTargetLon()));
                }
                for (TaskEntity task : tasks) {
                    if (task.getTargetLat() != 0 && task.getTargetLon() != 0) {
                        Marker marker = new Marker(mapView);
                        marker.setPosition(new GeoPoint(task.getTargetLat(), task.getTargetLon()));
                        marker.setTitle(task.getSpatialUnitReference());
                        marker.setOnMarkerClickListener((m, mv) -> {
                            Bundle args = new Bundle();
                            args.putString("taskId", task.getId());
                            Navigation.findNavController(getView()).navigate(R.id.action_globalMapFragment_to_taskDetailFragment, args);
                            return true;
                        });
                        mapView.getOverlays().add(marker);
                    }
                }
                mapView.invalidate();
            });
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) executorService.shutdown();
    }
}