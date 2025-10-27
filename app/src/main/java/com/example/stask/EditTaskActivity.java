package com.example.stask;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Calendar;

public class EditTaskActivity extends AppCompatActivity {

    private EditText edtTitle, edtDescription, edtDueDate;
    private Button btnSave;
    private DatabaseHelper db;
    private int taskId = -1; // ID của Task đang được chỉnh sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task); // Dùng lại layout AddTask

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Chỉnh Sửa Công Việc");
        }

        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        edtDueDate = findViewById(R.id.edtDueDate);
        btnSave = findViewById(R.id.btnSave);
        db = new DatabaseHelper(this);

        // 1. Lấy Task ID từ Intent
        taskId = getIntent().getIntExtra("TASK_ID", -1);
        if (taskId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID công việc.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2. Tải dữ liệu cũ vào các trường
        loadTaskData(taskId);


        edtDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateTask(); // 🌟 Gọi hàm update thay vì save
            }
        });
    }

    private void loadTaskData(int id) {
        // Tạm thời cần thêm hàm getTaskById() vào DatabaseHelper nếu muốn làm đúng
        // Tuy nhiên, để đơn giản, ta sẽ lấy toàn bộ và tìm Task theo ID
        Task task = null;
        for (Task t : db.getAllTasks()) {
            if (t.getId() == id) {
                task = t;
                break;
            }
        }

        if (task != null) {
            edtTitle.setText(task.getTitle());
            edtDescription.setText(task.getDescription());
            edtDueDate.setText(task.getDueDate());
        } else {
            Toast.makeText(this, "Không thể tải dữ liệu công việc.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDatePicker() {
        // (Giữ nguyên logic showDatePicker từ AddTaskActivity)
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

    private void updateTask() { // 🌟 Logic Cập nhật
        String title = edtTitle.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String due = edtDueDate.getText().toString().trim();

        if (title.isEmpty() || due.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ tên và ngày hết hạn!", Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task();
        task.setId(taskId); // Cần set ID để biết task nào cần cập nhật
        task.setTitle(title);
        task.setDescription(desc);
        task.setDueDate(due);
        task.setIsCompleted(0); // Giả sử khi sửa, ta không thay đổi trạng thái hoàn thành

        long result = db.updateTask(task); // 🌟 Gọi hàm updateTask mới
        if (result > 0) {
            Toast.makeText(this, "Đã cập nhật công việc!", Toast.LENGTH_SHORT).show();
            // Không cần đặt lại Alarm cho trường hợp này, nhưng có thể thêm nếu cần
            finish(); // Quay lại MainActivity
        } else {
            Toast.makeText(this, "Lỗi khi cập nhật!", Toast.LENGTH_SHORT).show();
        }
    }
}