package com.example.zd2_v4;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Форма ввода новой задачи.
 */
public class AddTaskActivity extends BaseActivity {

    private EditText titleInput;
    private EditText noteInput;
    private EditText dateInput;
    private MaterialButton saveButton;

    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        applySystemBars(findViewById(R.id.root));

        titleInput = findViewById(R.id.titleInput);
        noteInput = findViewById(R.id.noteInput);
        dateInput = findViewById(R.id.dateInput);
        saveButton = findViewById(R.id.saveButton);

        dateInput.setText(dateFormat.format(calendar.getTime()));

        findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        dateInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveTask();
            }
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker picker, int year, int month, int day) {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, day);
                        dateInput.setText(dateFormat.format(calendar.getTime()));
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void saveTask() {
        titleInput.setError(null);
        String title = textOf(titleInput).trim();
        if (title.isEmpty()) {
            titleInput.setError(getString(R.string.error_task_title));
            titleInput.requestFocus();
            return;
        }

        final Task task = new Task(
                title,
                textOf(noteInput).trim(),
                textOf(dateInput).trim(),
                System.currentTimeMillis());

        saveButton.setEnabled(false);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    AppDatabase.getInstance(getApplicationContext()).taskDao().insert(task);
                } catch (Exception exception) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            saveButton.setEnabled(true);
                            Toast.makeText(AddTaskActivity.this, R.string.error_save, Toast.LENGTH_SHORT).show();
                        }
                    });
                    return;
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(AddTaskActivity.this, R.string.task_added, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }
        });
    }

    private String textOf(EditText input) {
        Editable value = input.getText();
        return value == null ? "" : value.toString();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
