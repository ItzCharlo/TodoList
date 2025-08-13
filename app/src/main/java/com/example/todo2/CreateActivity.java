package com.example.todo2;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreateActivity extends AppCompatActivity {
    private ToDoItem todoItem;
    private Thread messageThread;
    private boolean threadRunning = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private int lastPointValue = 0;
    private int editIndex = -1;
    private Runnable showToastRunnable;

    Button setDateTimeButton;
    EditText title;
    NumberPicker pickPoints;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initGui();

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("editName")) {
            String name = intent.getStringExtra("editName");
            int point = intent.getIntExtra("editPoint", 5);  // fallback til 5
            editIndex = intent.getIntExtra("editIndex", -1);

            title.setText(name);
            pickPoints.setValue(point);
        }

         //Check if we are editing an existing item
        if (intent != null && intent.hasExtra("editItem")) {
            todoItem = (ToDoItem) intent.getSerializableExtra("editItem");
            editIndex = intent.getIntExtra("editIndex", -1);

            title.setText(todoItem.getName());
            pickPoints.setValue(todoItem.getPoint());
        }
    }

    private void setupPointPicker() {
        final Handler handler = new Handler(Looper.getMainLooper());
        final int delayMillis = 700;

        pickPoints = findViewById(R.id.num_points);
        pickPoints.setMinValue(1);
        pickPoints.setMaxValue(10);
        pickPoints.setValue(5);

        pickPoints.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
            Runnable toastRunnable;

            @Override
            public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
                if (toastRunnable != null) {
                    handler.removeCallbacks(toastRunnable);
                }

                toastRunnable = () -> {
                    Toast.makeText(getApplicationContext(), "Valgte point: " + newVal, Toast.LENGTH_SHORT).show();
                };

                handler.postDelayed(toastRunnable, delayMillis);
            }
        });
    }

    private void initGui() {
        title = findViewById(R.id.edit_title);
        pickPoints = findViewById(R.id.num_points);
        setDateTimeButton = findViewById(R.id.btn_setdatetime);

        // Check if the NumberPicker was initialized correctly
        if (pickPoints == null) {
            Toast.makeText(this, "Fejl: NumberPicker blev ikke fundet!", Toast.LENGTH_SHORT).show();
            return;
        }
        // Check if the EditText was initialized correctly
        if (setDateTimeButton == null) {
            return;
        }

        pickPoints.setMinValue(1);
        pickPoints.setMaxValue(10);
        pickPoints.setValue(5);

        setupPointPicker();

        //setDateTimeButton.setOnClickListener(v -> showDatetimePopup());

        findViewById(R.id.btn_setdatetime).setOnClickListener(new View.OnClickListener() {;
            @Override
            public void onClick(View v) {
                showDatetimePopup();
            }
        });

        findViewById(R.id.btn_create).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //send data to MainActivity
                todoItem = new ToDoItem();
                todoItem.setName(title.getText().toString());
                todoItem.setPoint(pickPoints.getValue());
                //todoItem.setDeadline(dateTime);
                todoItem.setCreated(java.time.LocalDateTime.now());

                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.putExtra("TodoItem", todoItem);
                intent.putExtra("editIndex", editIndex);
                startActivity(intent);
                finish();
            }
//            public void onClick(View v) {
//                ToDoItem newItem = new ToDoItem();
//                newItem.setName(title.getText().toString());
//                newItem.setPoint(pickPoints.getValue());
//                newItem.setCreated(java.time.LocalDateTime.now());
//
//                Intent resultIntent = new Intent();
//                resultIntent.putExtra("TodoItem", newItem);
//                resultIntent.putExtra("editIndex", editIndex);
//                setResult(RESULT_OK, resultIntent);  // vigtigt: brug setResult!
//                finish();
//            }
        });
    }

    private void showDatetimePopup() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int year = calendar.get(java.util.Calendar.YEAR);
        int month = calendar.get(java.util.Calendar.MONTH);
        int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

        new android.app.DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            int hour = calendar.get(java.util.Calendar.HOUR_OF_DAY);
            int minute = calendar.get(java.util.Calendar.MINUTE);

            String monthName = new java.text.DateFormatSymbols().getMonths()[selectedMonth];

            new android.app.TimePickerDialog(this, (timeView, selectedHour, selectedMinute) -> {
                String dateTime = selectedDay + " " + monthName + " " + selectedYear +
                        " " + String.format("%02d:%02d", selectedHour, selectedMinute);
                setDateTimeButton.setText(dateTime);
                Toast.makeText(getApplicationContext(), "Selected: " + dateTime, Toast.LENGTH_SHORT).show();
            }, hour, minute, true).show();

        }, year, month, day).show();
    }

//    private void setupPointPicker(int newVal) {
//        if (threadRunning) messageThread.interrupt();
//        messageThread = new Thread(() -> {
//            threadRunning = true;
//            try {
//                Thread.sleep(200);
//                runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        Toast.makeText(getApplicationContext(), "points selected:" + newVal, Toast.LENGTH_LONG).show();
//                    }
//                });
//                threadRunning = false;
//            } catch (
//                    InterruptedException e) { }
//        });
//        messageThread.start();
//    }
}