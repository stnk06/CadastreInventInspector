package com.cadastreinvent.mobile.ui.tasks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.domain.Result;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class TasksFragment extends Fragment {

    private TaskViewModel taskViewModel;
    private TaskAdapter taskAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar globalProgressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        RecyclerView tasksRecyclerView = view.findViewById(R.id.tasksRecyclerView);
        ExtendedFloatingActionButton syncFab = view.findViewById(R.id.syncFab);
        globalProgressBar = view.findViewById(R.id.globalProgressBar);

        taskAdapter = new TaskAdapter(task -> {
            Bundle args = new Bundle();
            args.putString("taskId", task.getId());
            Navigation.findNavController(view).navigate(R.id.action_tasksFragment_to_taskDetailFragment, args);
        });

        tasksRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        tasksRecyclerView.setAdapter(taskAdapter);

        taskViewModel = new ViewModelProvider(requireActivity(), new TaskViewModelFactory(requireContext()))
                .get(TaskViewModel.class);

        taskViewModel.getTasks().observe(getViewLifecycleOwner(), tasks -> {
            taskAdapter.submitList(tasks);
        });

        taskViewModel.getSyncState().observe(getViewLifecycleOwner(), result -> {
            if (result instanceof Result.Loading) {
                swipeRefreshLayout.setRefreshing(true);
            } else if (result instanceof Result.Success) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(requireContext(), "База синхронизирована", Toast.LENGTH_SHORT).show();
            } else if (result instanceof Result.Error) {
                swipeRefreshLayout.setRefreshing(false);
                Result.Error<Boolean> error = (Result.Error<Boolean>) result;
                Toast.makeText(requireContext(), "Ошибка синхронизации: " + error.exception.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        swipeRefreshLayout.setOnRefreshListener(() -> taskViewModel.syncTasks());
        syncFab.setOnClickListener(v -> taskViewModel.syncTasks());

        taskViewModel.loadLocalTasks();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (taskViewModel != null) {
            taskViewModel.loadLocalTasks();
        }
    }
}