package com.example.studenttaskmanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private final Context context;
    private ArrayList<Task> taskList;
    private OnTaskClickListener listener;

    public TaskAdapter(Context context, ArrayList<Task> taskList) {
        this.context = context;
        this.taskList = taskList;
    }

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setTasks(ArrayList<Task> tasks) {
        this.taskList = tasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        final Task task = taskList.get(position);

        holder.textTitle.setText(task.getTitle());
        holder.textSubject.setText(task.getSubject());
        holder.textDueDate.setText("Due: " + task.getDueDate());
        holder.textStatus.setText(task.getStatus());

        if (task.isCompleted()) {
            holder.textStatus.setTextColor(ContextCompat.getColor(context, R.color.completed));
            holder.textStatus.setBackgroundResource(R.drawable.bg_status_completed);
            holder.itemView.setAlpha(0.82f);
        } else {
            holder.textStatus.setTextColor(ContextCompat.getColor(context, R.color.pending));
            holder.textStatus.setBackgroundResource(R.drawable.bg_status_pending);
            holder.itemView.setAlpha(1f);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onTaskClick(task);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle;
        TextView textSubject;
        TextView textDueDate;
        TextView textStatus;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textSubject = itemView.findViewById(R.id.textSubject);
            textDueDate = itemView.findViewById(R.id.textDueDate);
            textStatus = itemView.findViewById(R.id.textStatus);
        }
    }
}
