package com.example.lab6;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ListActivity extends AppCompatActivity implements View.OnClickListener {
    private ListView listView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> tasks;
    private SharedPreferences prefs;
    private String category;
    private static final int REQUEST_ADD_TASK = 100;
    public void onClick(View v)
    {
        if(v.getId() == R.id.button2)
        {
            prefs.edit().putStringSet(category, new HashSet<>(tasks)).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
        else if(v.getId() == R.id.button4)
        {
            Set<String> categoriesSet = prefs.getStringSet("my_list", new HashSet<>());
            ArrayList<String> categoriesList = new ArrayList<>(categoriesSet);
            categoriesList.remove(category);
            String[] options = categoriesList.toArray(new String[0]);
            if (options.length == 0) {
                Toast.makeText(this, "Нет других категорий для переноса", Toast.LENGTH_SHORT).show();
                return;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Перенести на...")
                    .setItems(options, (dialog, which) -> {
                        String targetCategory = options[which];
                        SparseBooleanArray checked = listView.getCheckedItemPositions();
                        ArrayList<String> tasksToTransfer = new ArrayList<>();
                        for (int i = 0; i < tasks.size(); i++)
                        {
                            if (checked.get(i)) {
                                tasksToTransfer.add(tasks.get(i));
                            }
                        }
                        if (tasksToTransfer.isEmpty()) {
                            Toast.makeText(this, "Ничего не выбрано", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Set<String> targetSet = prefs.getStringSet(targetCategory, new HashSet<>());
                        Set<String> newTargetSet = new HashSet<>(targetSet);
                        newTargetSet.addAll(tasksToTransfer);
                        prefs.edit().putStringSet(targetCategory, newTargetSet).apply();
                        tasks.removeAll(tasksToTransfer);
                        prefs.edit().putStringSet(category, new HashSet<>(tasks)).apply();
                        adapter.notifyDataSetChanged();
                        listView.clearChoices();
                        Toast.makeText(this, "Задачи перенесены в " + targetCategory, Toast.LENGTH_SHORT).show();
                    });
            builder.show();
        }
        else if(v.getId() == R.id.button5)
        {
            prefs.edit().remove(category).apply();
            tasks.clear();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Кто Молодец? Я Молодец!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
        else
        {
            Intent intent = new Intent(this, EditingActivity.class);
            startActivityForResult(intent, REQUEST_ADD_TASK);
        }
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_TASK && resultCode == RESULT_OK)
        {
            String newTask = data.getStringExtra("new_text");
            if (newTask != null && !newTask.isEmpty())
            {
                tasks.add(newTask);
                adapter.notifyDataSetChanged();
                prefs.edit().putStringSet(category, new HashSet<>(tasks)).apply();
            }
        }
    }

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Button b1 = findViewById(R.id.button2);
        Button b2 = findViewById(R.id.button4);
        Button b3 = findViewById(R.id.button5);
        Button b4 = findViewById(R.id.button6);
        b1.setOnClickListener(this);
        b2.setOnClickListener(this);
        b3.setOnClickListener(this);
        b4.setOnClickListener(this);
        listView = findViewById(R.id.listview2);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        category = getIntent().getStringExtra("category");
        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        Set<String> savedSet = prefs.getStringSet(category, new HashSet<>());
        if (savedSet != null)
        {
            tasks = new ArrayList<>(savedSet);
        }
        else
        {
            tasks = new ArrayList<>();
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, tasks);
        listView.setAdapter(adapter);
    }
}