package com.example.taskmanager.ui.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.taskmanager.databinding.ActivityLoginBinding;
import com.example.taskmanager.ui.tasks.TaskListActivity;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SharedPreferences prefs;

    private static final String PREFS_NAME = "task_manager_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_LOGGED_IN = "logged_in";

    // Credenciais padrão (demo)
    private static final String DEFAULT_USER = "admin";
    private static final String DEFAULT_PASS = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Se já estava logado, vai direto para a lista
        if (prefs.getBoolean(KEY_LOGGED_IN, false)) {
            goToTaskList();
            return;
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        binding.tvRegister.setOnClickListener(v -> {
            // Nesta demo, mostra um toast explicando o cadastro
            Toast.makeText(this,
                    "Use usuário: admin / senha: 1234",
                    Toast.LENGTH_LONG).show();
        });
    }

    private void attemptLogin() {
        String username = binding.etUsername.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username)) {
            binding.etUsername.setError("Digite o usuário");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Digite a senha");
            return;
        }

        // Verifica credenciais (demo com usuário padrão)
        String savedUser = prefs.getString(KEY_USERNAME, DEFAULT_USER);
        String savedPass = prefs.getString(KEY_PASSWORD, DEFAULT_PASS);

        if (username.equals(savedUser) && password.equals(savedPass)) {
            prefs.edit().putBoolean(KEY_LOGGED_IN, true).apply();
            goToTaskList();
        } else {
            Toast.makeText(this, "Usuário ou senha incorretos", Toast.LENGTH_SHORT).show();
        }
    }

    private void goToTaskList() {
        Intent intent = new Intent(this, TaskListActivity.class);
        startActivity(intent);
        finish();
    }
}
