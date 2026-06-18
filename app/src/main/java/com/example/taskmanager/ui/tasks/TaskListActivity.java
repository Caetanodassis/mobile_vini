package com.example.taskmanager.ui.tasks;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.taskmanager.R;
import com.example.taskmanager.data.model.Task;
import com.example.taskmanager.databinding.ActivityTaskListBinding;
import com.example.taskmanager.ui.login.LoginActivity;
import com.example.taskmanager.viewmodel.TaskViewModel;
import java.util.ArrayList;
import java.util.List;

public class TaskListActivity extends AppCompatActivity {

    private ActivityTaskListBinding binding;
    private TaskViewModel viewModel;
    private TaskAdapter adapter;
    private static final String PREFS_NAME = "task_manager_prefs";
    private static final String KEY_LOGGED_IN = "logged_in";

    // Listas auxiliares para gerir a pesquisa localmente
    private List<Task> fullTaskList = new ArrayList<>();
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        adapter = new TaskAdapter(
                task -> showEditDialog(task),      // clique para editar
                task -> confirmDelete(task),       // clique para eliminar com confirmação
                task -> {                           // checkbox completar
                    task.completed = !task.completed;
                    viewModel.update(task);
                }
        );

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        // Atualiza a lista completa e aplica o filtro atual quando houver mudanças na BD
        viewModel.getAllTasks().observe(this, tasks -> {
            fullTaskList = tasks;
            filterTasks(currentQuery);
        });

        binding.fab.setOnClickListener(v -> showAddDialog());
    }

    // Método responsável por filtrar a lista com base no título ou descrição
    private void filterTasks(String query) {
        currentQuery = query;
        if (query.isEmpty()) {
            adapter.submitList(fullTaskList);
        } else {
            List<Task> filteredList = new ArrayList<>();
            String lowerCaseQuery = query.toLowerCase().trim();

            for (Task task : fullTaskList) {
                // Filtra por título ou descrição (ignora maiúsculas/minúsculas)
                if (task.title.toLowerCase().contains(lowerCaseQuery) ||
                        (task.description != null && task.description.toLowerCase().contains(lowerCaseQuery))) {
                    filteredList.add(task);
                }
            }
            adapter.submitList(filteredList);
        }
    }

    private void confirmDelete(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir Tarefa")
                .setMessage("Deseja realmente excluir a tarefa \"" + task.title + "\"?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    viewModel.delete(task);
                    Toast.makeText(this, "Tarefa removida", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Não", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        // Configuração da Barra de Pesquisa (SearchView)
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            searchView.setQueryHint("Pesquisar tarefas...");

            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    filterTasks(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    filterTasks(newText);
                    return true;
                }
            });
        }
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