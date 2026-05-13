package com.cadastreinvent.mobile.ui.tasks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.data.local.entities.TaskEntity;
import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<TaskEntity> tasks = new ArrayList<>();
    private final OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(TaskEntity task);
    }

    public TaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<TaskEntity> newTasks) {
        this.tasks = newTasks != null ? newTasks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskEntity task = tasks.get(position);

        holder.taskIdTextView.setText(task.getSpatialUnitReference() != null ? task.getSpatialUnitReference() : "Задача без номера");
        holder.taskAddressTextView.setText(task.getDescription() != null ? task.getDescription() : "Нет описания");
        holder.taskDeadlineTextView.setText("Срок: Не указан");

        String statusStr;
        switch (task.getState()) {
            case 1: statusStr = "НАЗНАЧЕНО"; holder.taskStatusTextView.setTextColor(0xFFF59E0B); break;
            case 2: statusStr = "В РАБОТЕ"; holder.taskStatusTextView.setTextColor(0xFF3B82F6); break;
            case 3: statusStr = "ОЖИДАЕТ ПРОВЕРКИ"; holder.taskStatusTextView.setTextColor(0xFF10B981); break;
            case 4: statusStr = "УТВЕРЖДЕНО"; holder.taskStatusTextView.setTextColor(0xFF10B981); break;
            default: statusStr = "ОТКЛОНЕНО/КОНФЛИКТ"; holder.taskStatusTextView.setTextColor(0xFFEF4444); break;
        }
        holder.taskStatusTextView.setText(statusStr);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(task);
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskIdTextView;
        TextView taskStatusTextView;
        TextView taskAddressTextView;
        TextView taskDeadlineTextView;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskIdTextView = itemView.findViewById(R.id.taskIdTextView);
            taskStatusTextView = itemView.findViewById(R.id.taskStatusTextView);
            taskAddressTextView = itemView.findViewById(R.id.taskAddressTextView);
            taskDeadlineTextView = itemView.findViewById(R.id.taskDeadlineTextView);
        }
    }
}