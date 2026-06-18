package com.example.taskmanager.ui.tasks;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.taskmanager.data.model.Task;
import com.example.taskmanager.databinding.DialogTaskBinding;

public class TaskDialogFragment extends DialogFragment {

    private static final String ARG_TASK_ID = "task_id";
    private static final String ARG_TASK_TITLE = "task_title";
    private static final String ARG_TASK_DESC = "task_desc";

    public interface OnTaskSavedListener { void onSaved(Task task); }
    private OnTaskSavedListener listener;

    private Task existingTask;

    public static TaskDialogFragment newInstance(Task task) {
        TaskDialogFragment fragment = new TaskDialogFragment();
        if (task != null) {
            Bundle args = new Bundle();
            args.putInt(ARG_TASK_ID, task.id);
            args.putString(ARG_TASK_TITLE, task.title);
            args.putString(ARG_TASK_DESC, task.description);
            fragment.setArguments(args);
        }
        return fragment;
    }

    public void setOnTaskSaved(OnTaskSavedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        DialogTaskBinding binding = DialogTaskBinding.inflate(LayoutInflater.from(getContext()));

        Bundle args = getArguments();
        if (args != null) {
            existingTask = new Task(
                    args.getString(ARG_TASK_TITLE, ""),
                    args.getString(ARG_TASK_DESC, "")
            );
            existingTask.id = args.getInt(ARG_TASK_ID, 0);
            binding.etTitle.setText(existingTask.title);
            binding.etDescription.setText(existingTask.description);
        }

        boolean isEdit = existingTask != null;

        return new AlertDialog.Builder(requireContext())
                .setTitle(isEdit ? "Editar Tarefa" : "Nova Tarefa")
                .setView(binding.getRoot())
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String title = binding.etTitle.getText().toString().trim();
                    String desc = binding.etDescription.getText().toString().trim();

                    if (TextUtils.isEmpty(title)) {
                        binding.etTitle.setError("Título obrigatório");
                        return;
                    }

                    if (isEdit) {
                        existingTask.title = title;
                        existingTask.description = desc;
                        if (listener != null) listener.onSaved(existingTask);
                    } else {
                        Task newTask = new Task(title, desc);
                        if (listener != null) listener.onSaved(newTask);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .create();
    }
}
