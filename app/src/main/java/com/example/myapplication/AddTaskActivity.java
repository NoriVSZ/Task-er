package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddTaskActivity extends AppCompatActivity {
    public static final String EXTRA_TASK_NAME = "task_name";
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_RATING = "rating";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        EditText etTaskName = findViewById(R.id.etTaskName);
        Spinner spinnerCategory = findViewById(R.id.spinnerCategory);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        Button btnSave = findViewById(R.id.btnSaveTask);

        String[] categories = {"Sin categoría", "Estudio", "Que hacer"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etTaskName.getText().toString().trim();
                String category = spinnerCategory.getSelectedItem().toString();
                float rating = ratingBar.getRating();

                if (name.isEmpty()) {
                    Toast.makeText(AddTaskActivity.this, "Por favor, ingresa un nombre", Toast.LENGTH_SHORT).show();
                    return;
                }


                Intent resultIntent = new Intent();
                resultIntent.putExtra(EXTRA_TASK_NAME, name);
                resultIntent.putExtra(EXTRA_CATEGORY, "Sin categoría".equals(category) ? null : category);
                resultIntent.putExtra(EXTRA_RATING, rating);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });
    }
}
