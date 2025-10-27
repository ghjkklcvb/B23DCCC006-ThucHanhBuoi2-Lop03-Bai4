package com.example.stask;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.widget.Toast;
import java.util.ArrayList;

// 🌟 Triển khai Interface của Adapter
public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private ArrayList<Task> taskList;
    private DatabaseHelper db;
    private FloatingActionButton fabAdd;
    // 🌟 Biến mới để lưu trạng thái bộ lọc: -1=Tất cả, 0=Chưa hoàn thành, 1=Đã hoàn thành
    private int filterStatus = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewTasks);
        fabAdd = findViewById(R.id.fabAddTask);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadTasks();

        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(MainActivity.this, AddTaskActivity.class);
                startActivity(i);
            }
        });
    }


    // 🌟 Cập nhật loadTasks() để sử dụng biến filterStatus
    private void loadTasks() {
        if (filterStatus == -1) {
            taskList = db.getAllTasks(); // Giữ lại getAllTasks cho trạng thái Tất cả
        } else {
            taskList = db.getTasksByStatus(filterStatus); // Dùng hàm mới để lọc
        }

        adapter = new TaskAdapter(this, taskList, this);
        recyclerView.setAdapter(adapter);
    }

    // 🌟 Cập nhật onCreateOptionsMenu
// MainActivity.java

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // 🌟 1. Các mục menu CŨ (Thao tác)
        menu.add(0, 1, 0, "Thêm"); // ID 1
        menu.add(0, 2, 1, "Giới thiệu"); // ID 2
        menu.add(0, 3, 2, "Xóa tất cả"); // ID 3

        // 🌟 2. Các mục menu MỚI (Bộ lọc)
        // Dùng Group ID khác (ví dụ: 1) để phân biệt, nhưng vẫn nằm chung trong menu chính
        menu.add(1, 101, 3, "Lọc: Tất cả"); // ID 101
        menu.add(1, 102, 4, "Lọc: Chưa hoàn thành"); // ID 102
        menu.add(1, 103, 5, "Lọc: Đã hoàn thành"); // ID 103

        return true;
    }

    // MainActivity.java

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 1: // Thêm
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
                return true;

            case 2: // Giới thiệu
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
                return true;

            case 3: // Xóa tất cả 🌟 Cập nhật logic xác nhận
                new AlertDialog.Builder(this)
                        .setTitle("Xác nhận xóa tất cả")
                        .setMessage("Bạn có chắc chắn muốn xóa TẤT CẢ công việc không? Hành động này không thể hoàn tác!")
                        .setPositiveButton("Xóa hết", (dialog, which) -> {
                            // 🌟 Hành động xóa khi người dùng chọn YES
                            db.deleteAllTasks();
                            loadTasks();
                            Toast.makeText(this, "Đã xóa tất cả công việc!", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", (dialog, which) -> {
                            // Hủy bỏ hành động
                            dialog.dismiss();
                        })
                        .show();
                return true;

            case 101: // Lọc: Tất cả
                filterStatus = -1;
                loadTasks();
                Toast.makeText(this, "Hiển thị: Tất cả công việc", Toast.LENGTH_SHORT).show();
                return true;
            case 102: // Lọc: Chưa hoàn thành
                filterStatus = 0;
                loadTasks();
                Toast.makeText(this, "Hiển thị: Công việc chưa hoàn thành", Toast.LENGTH_SHORT).show();
                return true;
            case 103: // Lọc: Đã hoàn thành
                filterStatus = 1;
                loadTasks();
                Toast.makeText(this, "Hiển thị: Công việc đã hoàn thành", Toast.LENGTH_SHORT).show();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadTasks(); // Refresh lại danh sách khi quay lại từ AddTaskActivity
    }

//    private void loadTasks() {
//        taskList = db.getAllTasks();
//        // 🌟 Truyền 'this' (MainActivity) như là Listener cho Adapter
//        adapter = new TaskAdapter(this, taskList, this);
//        recyclerView.setAdapter(adapter);
//    }

//
//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        menu.add(0, 1, 0, "Thêm");
//        menu.add(0, 2, 1, "Giới thiệu");
//        menu.add(0, 3, 2, "Xóa tất cả");
//        return true;
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        switch (item.getItemId()) {
//            case 1: // Thêm
//                startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
//                return true;
//
//            case 2: // Giới thiệu
//                startActivity(new Intent(MainActivity.this, AboutActivity.class));
//                return true;
//
//            case 3: // Xóa tất cả
//                // Giả sử bạn có đối tượng db = new TaskDatabaseHelper(...)
//                db.deleteAllTasks();
//                loadTasks(); // gọi lại hàm load để cập nhật danh sách trống
//                Toast.makeText(this, "Đã xóa tất cả công việc!", Toast.LENGTH_SHORT).show();
//                return true;
//
//            default:
//                return super.onOptionsItemSelected(item);
//        }
//    }

    @Override
    public void onTaskDelete(int position) {
        Task taskToDelete = taskList.get(position);

        // 🌟 Hiển thị hộp thoại xác nhận
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa công việc '" + taskToDelete.getTitle() + "' không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    // Hành động xóa khi người dùng chọn YES
                    db.deleteTask(taskToDelete.getId());
                    loadTasks();
                    Toast.makeText(this, "Đã xóa công việc: " + taskToDelete.getTitle(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", (dialog, which) -> {
                    // Hủy bỏ hành động
                    dialog.dismiss();
                })
                .show();
    }
    @Override
    public void onTaskEdit(int position) {
        // Cần có một Activity mới (EditTaskActivity) để xử lý việc chỉnh sửa
        Task taskToEdit = taskList.get(position);
        Intent intent = new Intent(MainActivity.this, EditTaskActivity.class);
        // Truyền ID của Task để Activity mới biết chỉnh sửa Task nào
        intent.putExtra("TASK_ID", taskToEdit.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskStatusChange(int position, boolean isChecked) {
        Task taskToUpdate = taskList.get(position);
        int newStatus = isChecked ? 1 : 0;

        // Cập nhật trạng thái trong CSDL
        db.updateTaskStatus(taskToUpdate.getId(), newStatus);

        // Cập nhật đối tượng trong danh sách cục bộ (tùy chọn, loadTasks() cũng làm điều này)
        taskToUpdate.setIsCompleted(newStatus);

        // Cập nhật lại giao diện ngay lập tức mà không cần loadTasks() (Hiệu suất tốt hơn)
        adapter.notifyItemChanged(position);

        String msg = isChecked ? "Đã đánh dấu hoàn thành!" : "Đã hủy đánh dấu hoàn thành!";
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }


}
