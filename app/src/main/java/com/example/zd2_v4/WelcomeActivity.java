package com.example.zd2_v4;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

/**
 * Приветственный экран с авторизацией.
 * Имя и пароль сохраняются в SharedPreferences, пустой ввод не пропускается.
 */
public class WelcomeActivity extends BaseActivity {

    private EditText nameInput;
    private EditText passwordInput;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMenu();
            return;
        }

        setContentView(R.layout.activity_welcome);
        applySystemBars(findViewById(R.id.root));

        nameInput = findViewById(R.id.nameInput);
        passwordInput = findViewById(R.id.passwordInput);
        MaterialButton loginButton = findViewById(R.id.loginButton);

        if (session.hasAccount()) {
            loginButton.setText(R.string.action_login);
            nameInput.setText(session.getName());
            passwordInput.requestFocus();
        } else {
            loginButton.setText(R.string.action_start);
        }

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                submit();
            }
        });
    }

    private void submit() {
        nameInput.setError(null);
        passwordInput.setError(null);

        String name = textOf(nameInput).trim();
        String password = textOf(passwordInput);

        if (name.isEmpty()) {
            nameInput.setError(getString(R.string.error_name));
            nameInput.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            passwordInput.setError(getString(R.string.error_password));
            passwordInput.requestFocus();
            return;
        }

        if (!session.hasAccount()) {
            session.register(name, password);
            openMenu();
            return;
        }

        if (session.login(name, password)) {
            openMenu();
        } else {
            passwordInput.setText("");
            passwordInput.requestFocus();
            Toast.makeText(this, R.string.error_credentials, Toast.LENGTH_SHORT).show();
        }
    }

    private void openMenu() {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String textOf(EditText input) {
        Editable value = input.getText();
        return value == null ? "" : value.toString();
    }
}
