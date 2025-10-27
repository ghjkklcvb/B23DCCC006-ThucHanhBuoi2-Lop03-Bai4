package com.example.stask;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Calendar;
import android.view.View;

public class AddTaskActivity extends AppCompatActivity {

    private EditText edtTitle, edtDescription, edtDueDate;
    private Button btnSave;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        edtDueDate = findViewById(R.id.edtDueDate);
        btnSave = findViewById(R.id.btnSave);
        db = new DatabaseHelper(this);

        edtDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    edtDueDate.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void saveTask() {
        String title = edtTitle.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String due = edtDueDate.getText().toString().trim();

        if (title.isEmpty() || due.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ tên và ngày hết hạn!", Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(desc);
        task.setDueDate(due);
        task.setIsCompleted(0);

        long result = db.addTask(task);
        if (result > 0) {
            Toast.makeText(this, "Đã lưu công việc!", Toast.LENGTH_SHORT).show();

            // 🔔 Đặt thông báo nhắc việc
            try {
                String[] parts = due.split("/");
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]) - 1;
                int year = Integer.parseInt(parts[2]);

                Calendar cal = Calendar.getInstance();
                cal.set(year, month, day, 9, 0, 0); // Nhắc lúc 9h sáng ngày hết hạn

                setReminder(title, desc, cal);
            } catch (Exception e) {
                e.printStackTrace();
            }

            finish(); // Quay lại MainActivity
        } else {
            Toast.makeText(this, "Lỗi khi lưu!", Toast.LENGTH_SHORT).show();
        }
    }

    private void setReminder(String title, String desc, Calendar calendar) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("title", "Nhắc việc: " + title);
        intent.putExtra("message", desc.isEmpty() ? "Đến hạn công việc!" : desc);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

}
