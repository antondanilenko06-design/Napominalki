package com.example.lab6;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemClickListener {
    ListView listView;
    Button button;
    EditText editText;
   ArrayList< String> items ;
    SharedPreferences prefs;
    ArrayAdapter<String> adapter;
    int position;
    public void onItemClick(AdapterView a,View v,int position,long id)
    {
        String category = items.get(position);
         SharedPreferences prefs = getSharedPreferences("TasksPrefs", MODE_PRIVATE);
        if (!prefs.contains(category))
        {
            prefs.edit().putStringSet(category, new HashSet<>()).apply();
        }
          Intent intent = new Intent(MainActivity.this, ListActivity.class);
         intent.putExtra("category", category);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
         startActivity(intent);
    }
    public void onClick(View v)
    {
        editText = findViewById(R.id.editTextText);
        String s = editText.getText().toString().trim();
        if (!s.isEmpty()) {
            items.add(s);
            adapter.notifyDataSetChanged();
            editText.setText("");
            prefs.edit().putStringSet("my_list", new HashSet<>(items)).apply();
        }
    }
    @Override
    public void onCreateContextMenu(ContextMenu menu,View v ,ContextMenu.ContextMenuInfo info)
    {
        super.onCreateContextMenu(menu,v,info);
        getMenuInflater().inflate(R.menu.context_menu1 ,menu);
    }
    @Override
    public boolean onContextItemSelected(MenuItem item)
    {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        int position = info.position;
        String categoryName = items.get(position);
        if (item.getItemId() == R.id.delete) {
            String categoryToDelete = items.get(position);
            items.remove(position);
            adapter.notifyDataSetChanged();
            prefs.edit().putStringSet("my_list", new HashSet<>(items)).apply();
            prefs.edit().remove(categoryToDelete).apply();
            Toast.makeText(this, "Удалено: " + categoryToDelete, Toast.LENGTH_SHORT).show();
            return true;
        }
        else if(item.getItemId() == R.id.update)
        {
            Intent intent = new Intent(this,EditingActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivityForResult(intent,1);
        }
        else
        {
            Set<String> tasksSet = prefs.getStringSet(categoryName, new HashSet<>());
            if (tasksSet == null || tasksSet.isEmpty()) {
                Toast.makeText(this, "В этой категории нет задач для отправки", Toast.LENGTH_SHORT).show();
                return true;
            }
            StringBuilder message = new StringBuilder();
            message.append("Привет! Вот список дел, который ты должен выполнить (").append(categoryName).append("):\n\n");
            int count = 1;
            for (String task : tasksSet) {
                message.append(count).append(". ").append(task).append("\n");
                count++;
            }
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, message.toString());
            sendIntent.setType("text/plain");
            sendIntent.setPackage("org.telegram.messenger");
                startActivity(sendIntent);
            return true;
        }
        return super.onContextItemSelected(item);

    }
    @Override
    public void onActivityResult(int request_code,int result_code, Intent intent) {
        if (result_code == RESULT_OK) {
            super.onActivityResult(request_code, result_code, intent);
            String s = intent.getStringExtra("new_text");
            items.set(position, s);
            adapter.notifyDataSetChanged();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putStringSet("my_list", new HashSet<>(items));
            editor.apply();
            Toast.makeText(this, "Отредактировано", Toast.LENGTH_SHORT).show();
        }
    }
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
         prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        Set<String> savedSet = prefs.getStringSet("my_list", null);
        if (savedSet != null)
        {
            items = new ArrayList<>(savedSet);
        }
        else
        {
            items = new ArrayList<>(Arrays.asList(getResources().getStringArray(R.array.my_list)));
        }
         adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                 items );
        listView = (ListView) findViewById(R.id.listView);
        listView.setOnItemClickListener(this);
        registerForContextMenu(listView);
        listView.setAdapter(adapter);
        button = findViewById(R.id.button);
        button.setOnClickListener(this);
        listView = findViewById(R.id.listView);
        button = findViewById(R.id.button);
    }
}