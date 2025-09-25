package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

import java.util.ArrayList;
import java.util.List;

public class TaskActivity extends AppCompatActivity {

    private List<Task> allTasks;
    private List<Task> filteredTasks;
    private RecyclerView recyclerView;
    private Spinner spinner;
    private Button btnAdd;
    private static final String PREFS_NAME = "TaskMasterPrefs";
    private static final String TASKS_KEY = "tasks";

    private ActivityResultLauncher<Intent> addTaskLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);

        recyclerView = findViewById(R.id.recyclerViewTasks);
        spinner = findViewById(R.id.spinnerFilter);
        btnAdd = findViewById(R.id.btnAddTask);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadTasks();

        String[] options = {"Todas", "Estudio", "Que hacer", "Completadas", "Pendientes"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter(options[position]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                applyFilter("Todas");
            }
        });

        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        String name = data.getStringExtra(AddTaskActivity.EXTRA_TASK_NAME);
                        String category = data.getStringExtra(AddTaskActivity.EXTRA_CATEGORY);
                        allTasks.add(new Task(name, category, false));
                        saveTasks(); // ✅ Guardar al crear
                        applyFilter(spinner.getSelectedItem().toString());
                        Toast.makeText(this, "Tarea creada", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(TaskActivity.this, AddTaskActivity.class);
            addTaskLauncher.launch(intent);
        });

        applyFilter("Todas");
    }

    private void loadTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = prefs.getString(TASKS_KEY, null);
        if (json == null) {

            allTasks = new ArrayList<>();
            allTasks.add(new Task("Realizar tarea de android", "Estudio", false));
            allTasks.add(new Task("Barrer", "Que hacer", true));
            allTasks.add(new Task("Alimentar a los perros", "Que hacer", false));
        } else {
            Gson gson = new Gson();
            Type type = new TypeToken<List<Task>>(){}.getType();
            allTasks = gson.fromJson(json, type);
            if (allTasks == null) allTasks = new ArrayList<>();
        }
    }

    private void saveTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(allTasks);
        editor.putString(TASKS_KEY, json);
        editor.apply();
    }

    private void applyFilter(String filter) {
        filteredTasks = new ArrayList<>();
        for (Task task : allTasks) {
            switch (filter) {
                case "Todas":
                    filteredTasks.add(task);
                    break;
                case "Estudio":
                    if ("Estudio".equals(task.category)) filteredTasks.add(task);
                    break;
                case "Que hacer":
                    if ("Que hacer".equals(task.category)) filteredTasks.add(task);
                    break;
                case "Completadas":
                    if (task.completed) filteredTasks.add(task);
                    break;
                case "Pendientes":
                    if (!task.completed) filteredTasks.add(task);
                    break;
            }
        }
        recyclerView.setAdapter(new TaskAdapter(filteredTasks));
    }

    static class Task {
        String title;
        String category;
        boolean completed;

        public Task() {}

        public Task(String title, String category, boolean completed) {
            this.title = title;
            this.category = category;
            this.completed = completed;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
    }

    class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
        private List<Task> tasks;

        TaskAdapter(List<Task> tasks) {
            this.tasks = tasks;
        }

        @Override
        public TaskViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
            return new TaskViewHolder(view);
        }

        @Override
        public void onBindViewHolder(TaskViewHolder holder, int position) {
            Task task = tasks.get(position);
            holder.title.setText(task.title);
            holder.category.setText(task.category != null ? task.category : "Sin categoría");
            holder.checkbox.setChecked(task.completed);

            holder.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                task.setCompleted(isChecked);
                saveTasks();
            });

            holder.btnDelete.setOnClickListener(v -> {
                allTasks.remove(task);
                saveTasks();
                applyFilter(spinner.getSelectedItem().toString());
                Toast.makeText(TaskActivity.this, "Tarea eliminada", Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return tasks.size();
        }

        class TaskViewHolder extends RecyclerView.ViewHolder {
            TextView title, category;
            CheckBox checkbox;
            Button btnDelete;

            TaskViewHolder(View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.tvTitle);
                category = itemView.findViewById(R.id.tvCategory);
                checkbox = itemView.findViewById(R.id.cbCompleted);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}