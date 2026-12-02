package com.example.zd2_v4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Список задач из Room: добавление и удаление.
 */
public class TasksActivity extends BaseActivity {

    private TaskAdapter adapter;
    private View emptyState;
    private RecyclerView tasksList;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        applySystemBars(findViewById(R.id.root));

        emptyState = findViewById(R.id.emptyState);
        tasksList = findViewById(R.id.tasksList);

        adapter = new TaskAdapter(new TaskAdapter.OnTaskDeleteListener() {
            @Override
            public void onDelete(Task task) {
                deleteTask(task);
            }
        });

        tasksList.setLayoutManager(new LinearLayoutManager(this));
        tasksList.setAdapter(adapter);

        findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        findViewById(R.id.addTaskButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(TasksActivity.this, AddTaskActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final List<Task> tasks;
                try {
                    tasks = AppDatabase.getInstance(getApplicationContext()).taskDao().getAll();
                } catch (Exception exception) {
                    return;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showTasks(tasks);
                    }
                });
            }
        });
    }

    private void showTasks(List<Task> tasks) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        adapter.setTasks(tasks);

        boolean isEmpty = tasks.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        tasksList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void deleteTask(final Task task) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    AppDatabase.getInstance(getApplicationContext()).taskDao().delete(task);
                } catch (Exception exception) {
                    return;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(TasksActivity.this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                        loadTasks();
                    }
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
