package com.example.zd2_v4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/**
 * Главное меню и ближайший праздник из API.
 */
public class MenuActivity extends BaseActivity {

    private SessionManager session;
    private TextView holidayText;
    private TextView refreshButton;
    private HolidayApi holidayApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            openWelcome();
            return;
        }

        setContentView(R.layout.activity_menu);
        applySystemBars(findViewById(R.id.root));

        TextView greetingInput = findViewById(R.id.greetingInput);
        holidayText = findViewById(R.id.holidayText);
        refreshButton = findViewById(R.id.refreshButton);
        holidayApi = new HolidayApi();

        greetingInput.setText(session.getName());

        findViewById(R.id.tasksCard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MenuActivity.this, TasksActivity.class));
            }
        });

        findViewById(R.id.addCard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MenuActivity.this, AddTaskActivity.class));
            }
        });

        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadHoliday();
            }
        });

        findViewById(R.id.logoutButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                session.logout();
                openWelcome();
            }
        });

        loadHoliday();
    }

    private void loadHoliday() {
        holidayText.setText(R.string.holiday_loading);
        setRefreshEnabled(false);

        holidayApi.fetch(new HolidayApi.Callback() {
            @Override
            public void onSuccess(String text) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                holidayText.setText(text);
                setRefreshEnabled(true);
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                holidayText.setText(message);
                setRefreshEnabled(true);
            }
        });
    }

    private void setRefreshEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
        refreshButton.setAlpha(enabled ? 1f : 0.4f);
    }

    private void openWelcome() {
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (holidayApi != null) {
            holidayApi.shutdown();
        }
        super.onDestroy();
    }
}
