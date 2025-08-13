package com.example.todo2;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    TodoListSingleton manager = TodoListSingleton.getInstance();
    RecyclerView recyclerView;
    ToDoItemAdapter adapter;
    private RequestQueue requestQueue;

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

//        // Load the list from the singleton
//        TodoListSingleton.getInstance().loadList(this);
//
//        // Set up RecyclerView and adapter
//        RecyclerView recyclerView = findViewById(R.id.recyclerView);
//        ToDoItemAdapter adapter = new ToDoItemAdapter(TodoListSingleton.getInstance().getTodoList());
//        recyclerView.setAdapter(adapter);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Set up RecyclerView and adapter
        recyclerView = findViewById(R.id.recyclerView);
        adapter = new ToDoItemAdapter(manager.getToDoItems());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        requestQueue = Volley.newRequestQueue(this);

        fetchFromApi();
        //loadList();

        Intent getFromCreateintent = getIntent();
        if (getFromCreateintent != null && getFromCreateintent.hasExtra("TodoItem")) {
            ToDoItem toDoItem = (ToDoItem) getFromCreateintent.getSerializableExtra("TodoItem");
            int editIndex = getFromCreateintent.getIntExtra("editIndex", -1);

            TodoListSingleton manager = TodoListSingleton.getInstance();

            if (editIndex != -1) {
                manager.getToDoItems().set(editIndex, toDoItem);
            } else {
                postToApi(toDoItem);
                //manager.addTodoItem(toDoItem);
            }

            saveList();
            adapter.notifyDataSetChanged(); // Notify adapter of data change
        }
        fetchFromApi();

        // Set up the adapter's item click listener
        adapter.setOnItemDeleteListener((id, position) -> {
            deleteFromApi(id, position);
        });
//            if (toDoItem != null) {;
//                // Add the new item to the singleton list
//                TodoListSingleton.getInstance().addTodoItem(toDoItem);
//                // Save the updated list to device
//                TodoListSingleton.getInstance().saveTodoList(this);
//            }
        findViewById(R.id.fob_add).setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), CreateActivity.class);
            startActivity(intent);
        });
    }

    public void saveList() {
        SharedPreferences prefs = getApplicationContext().getSharedPreferences("todoList", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        String json = new Gson().toJson(manager.getToDoItems());
        editor.putString("mylits", json);
        editor.apply();
    }

    public void loadList() {
        SharedPreferences prefs = getApplicationContext().getSharedPreferences("todoList", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        String json = prefs.getString("mylits", null);
        Type type = new TypeToken<List<ToDoItem>>() {
        }.getType();

        List<ToDoItem> items = new Gson().fromJson(json, type);

        if (items != null) {
            manager.setToDoItems(items);
        } else {
            manager.setToDoItems(new ArrayList<>()); // Initialize with an empty list if null
        }
    }

    private void fetchFromApi() {
        String url = "http://10.0.2.2:8989/todoitem"; // API endpoint URL
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        List<ToDoItem> items = new ArrayList<>();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            ToDoItem item = new ToDoItem();
                            item.setName(obj.getString("name"));
                            item.setPoint(obj.getInt("point"));
                            item.setDone(obj.getBoolean("done"));

                            items.add(item);
                        }
                        manager.setToDoItems(items);
                        adapter.updateList(items);
                        saveList();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    error.printStackTrace();
                }
        );
        requestQueue.add(jsonArrayRequest);
    }

    private void postToApi(ToDoItem item) {
        String url = "http://10.0.2.2:8989/todoitem";
        RequestQueue queue = Volley.newRequestQueue(this);
        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("name", item.getName());
            jsonBody.put("point", item.getPoint());
            jsonBody.put("done", item.isDone());

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    response -> {
                        fetchFromApi(); // Refresh the list after posting
                    },
                    error -> {
                        error.printStackTrace();
                    }
            );
            queue.add(request);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void deleteFromApi(int id, int position) {
        String url = "http://10.0.2.2:8989/todoitem/" + id;
        JsonObjectRequest deleteRequest = new JsonObjectRequest(
                Request.Method.DELETE, url, null,
                response -> {
                    // Remove the item from the local list
                    manager.removeTodoItem(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, manager.getToDoItems().size());
                    saveList(); // Save the updated list
                },
                error -> {
                    error.printStackTrace();
                }
        );
        requestQueue.add(deleteRequest);
    }
}