package com.example.taskmanager.ui.tasks;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.taskmanager.R;
import com.example.taskmanager.data.model.Task;
import com.example.taskmanager.databinding.ActivityTaskListBinding;
import com.example.taskmanager.ui.login.LoginActivity;
import com.example.taskmanager.viewmodel.TaskViewModel;

public class TaskListActivity extends AppCompatActivity {

    private ActivityTaskListBinding binding;
    private TaskViewModel viewModel;
    private TaskAdapter adapter;

    private static final String PREFS_NAME = "task_manager_prefs";
    private static final String KEY_LOGGED_IN = "logged_in";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        adapter = new TaskAdapter(
                task -> showEditDialog(task),      // clique para editar
                task -> {                           // clique longo para deletar
                    viewModel.delete(task);
                    Toast.makeText(this, "Tarefa removida", Toast.LENGTH_SHORT).show();
                },
                task -> {                           // checkbox completar
                    task.completed = !task.completed;
                    viewModel.update(task);
                }
        );

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        viewModel.getAllTasks().observe(this, tasks -> adapter.submitList(tasks));

        binding.fab.setOnClickListener(v -> showAddDialog());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAddDialog() {
        TaskDialogFragment dialog = TaskDialogFragment.newInstance(null);
        dialog.setOnTaskSaved(task -> viewModel.insert(task));
        dialog.show(getSupportFragmentManager(), "AddTask");
    }

    private void showEditDialog(Task task) {
        TaskDialogFragment dialog = TaskDialogFragment.newInstance(task);
        dialog.setOnTaskSaved(updated -> viewModel.update(updated));
        dialog.show(getSupportFragmentManager(), "EditTask");
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply();
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
