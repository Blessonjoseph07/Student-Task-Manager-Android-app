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

public class TaskAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_SECTION = 0;
    private static final int VIEW_TYPE_TASK = 1;

    private final Context context;
    private final ArrayList<Object> displayItems = new ArrayList<>();
    private OnTaskClickListener listener;

    public TaskAdapter(Context context, ArrayList<Task> taskList) {
        this.context = context;
        setTasks(taskList);
    }

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setTasks(ArrayList<Task> tasks) {
        displayItems.clear();

        ArrayList<Task> pendingTasks = new ArrayList<>();
        ArrayList<Task> completedTasks = new ArrayList<>();

        for (Task task : tasks) {
            if (task.isCompleted()) {
                completedTasks.add(task);
            } else {
                pendingTasks.add(task);
            }
        }

        addSection("Pending Tasks", pendingTasks);
        addSection("Completed Tasks", completedTasks);
        notifyDataSetChanged();
    }

    private void addSection(String title, ArrayList<Task> tasks) {
        if (tasks.isEmpty()) {
            return;
        }

        displayItems.add(title + " (" + tasks.size() + ")");
        displayItems.addAll(tasks);
    }

    public Task getTaskAtPosition(int position) {
        if (position < 0 || position >= displayItems.size()) {
            return null;
        }

        Object item = displayItems.get(position);
        return item instanceof Task ? (Task) item : null;
    }

    @Override
    public int getItemViewType(int position) {
        return displayItems.get(position) instanceof Task ? VIEW_TYPE_TASK : VIEW_TYPE_SECTION;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == VIEW_TYPE_SECTION) {
            View view = inflater.inflate(R.layout.item_task_section, parent, false);
            return new SectionViewHolder(view);
        }

        View view = inflater.inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == VIEW_TYPE_SECTION) {
            SectionViewHolder sectionHolder = (SectionViewHolder) holder;
            sectionHolder.textSectionTitle.setText(displayItems.get(position).toString());
            return;
        }

        TaskViewHolder taskHolder = (TaskViewHolder) holder;
        final Task task = (Task) displayItems.get(position);

        taskHolder.textTitle.setText(task.getTitle());
        taskHolder.textSubject.setText(task.getSubject());
        taskHolder.textDueDate.setText("Due: " + task.getDueDate());
        taskHolder.textStatus.setText(task.getStatus());
        taskHolder.textPriority.setText(task.getPriority());

        if (task.isCompleted()) {
            taskHolder.textStatus.setTextColor(ContextCompat.getColor(context, R.color.completed));
            taskHolder.textStatus.setBackgroundResource(R.drawable.bg_status_completed);
            taskHolder.itemView.setAlpha(0.82f);
        } else {
            taskHolder.textStatus.setTextColor(ContextCompat.getColor(context, R.color.pending));
            taskHolder.textStatus.setBackgroundResource(R.drawable.bg_status_pending);
            taskHolder.itemView.setAlpha(1f);
        }

        applyPriorityStyle(taskHolder, task);

        taskHolder.itemView.setOnClickListener(new View.OnClickListener() {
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
        return displayItems.size();
    }

    private void applyPriorityStyle(TaskViewHolder holder, Task task) {
        if (task.isHighPriority()) {
            holder.textPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_high));
            holder.textPriority.setBackgroundResource(R.drawable.bg_priority_high);
        } else if (task.isMediumPriority()) {
            holder.textPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_medium));
            holder.textPriority.setBackgroundResource(R.drawable.bg_priority_medium);
        } else {
            holder.textPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_low));
            holder.textPriority.setBackgroundResource(R.drawable.bg_priority_low);
        }
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle;
        TextView textSubject;
        TextView textDueDate;
        TextView textStatus;
        TextView textPriority;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textSubject = itemView.findViewById(R.id.textSubject);
            textDueDate = itemView.findViewById(R.id.textDueDate);
            textStatus = itemView.findViewById(R.id.textStatus);
            textPriority = itemView.findViewById(R.id.textPriority);
        }
    }

    public static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView textSectionTitle;

        public SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            textSectionTitle = itemView.findViewById(R.id.textSectionTitle);
        }
    }
}
