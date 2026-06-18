package com.example.taskmanager.ui.tasks;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.taskmanager.data.model.Task;
import com.example.taskmanager.databinding.ItemTaskBinding;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener { void onClick(Task task); }
    public interface OnTaskLongClickListener { void onLongClick(Task task); }
    public interface OnTaskCheckListener { void onCheck(Task task); }

    private final OnTaskClickListener clickListener;
    private final OnTaskLongClickListener longClickListener;
    private final OnTaskCheckListener checkListener;

    public TaskAdapter(
            OnTaskClickListener clickListener,
            OnTaskLongClickListener longClickListener,
            OnTaskCheckListener checkListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
        this.checkListener = checkListener;
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.id == b.id;
        }
        @Override
        public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.title.equals(b.title)
                    && a.description.equals(b.description)
                    && a.completed == b.completed;
        }
    };

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ItemTaskBinding binding;

        TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Task task) {
            binding.tvTitle.setText(task.title);
            binding.tvDescription.setText(task.description);

            // Tachado se completada
            if (task.completed) {
                binding.tvTitle.setPaintFlags(
                        binding.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                binding.tvTitle.setPaintFlags(
                        binding.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }

            binding.checkBox.setOnCheckedChangeListener(null);
            binding.checkBox.setChecked(task.completed);
            binding.checkBox.setOnCheckedChangeListener((btn, checked) -> checkListener.onCheck(task));

            binding.getRoot().setOnClickListener(v -> clickListener.onClick(task));
            binding.getRoot().setOnLongClickListener(v -> {
                longClickListener.onLongClick(task);
                return true;
            });
        }
    }
}
