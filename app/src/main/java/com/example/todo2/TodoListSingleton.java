package com.example.todo2;


import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class TodoListSingleton {
    private static TodoListSingleton instance;

    public List<ToDoItem> getToDoItems() {
        return toDoItems;
    }

    public void setToDoItems(List<ToDoItem> list) {
        toDoItems = list;
    }

    public void addTodoItem(ToDoItem toDoItem) {
        toDoItems.add(toDoItem);
    }

    public void removeTodoItem(int index) {
        if(index >= 0 && index < toDoItems.size()) {
            toDoItems.remove(index);
        }
    }

    public void clearList() {
        toDoItems.clear();
    }

    private List<ToDoItem> toDoItems;

    private TodoListSingleton(){
        toDoItems = new ArrayList<>();
    }

    public static synchronized TodoListSingleton getInstance(){
        if(instance == null) {
            instance = new TodoListSingleton();
        }
        return instance;
    }

}
