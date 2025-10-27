//package com.example.stask;
//
//import android.content.Context;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.TextView;
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//import java.util.ArrayList;
//
//public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
//
//    private Context context;
//    private ArrayList<Task> tasks;
//
//    public TaskAdapter(Context context, ArrayList<Task> tasks) {
//        this.context = context;
//        this.tasks = tasks;
//    }
//
//    @NonNull
//    @Override
//    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
//        return new TaskViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
//        Task task = tasks.get(position);
//        holder.tvTitle.setText(task.getTitle());
//        holder.tvDescription.setText(task.getDescription());
//        holder.tvDueDate.setText("Hết hạn: " + task.getDueDate());
//    }
//
//    @Override
//    public int getItemCount() {
//        return tasks.size();
//    }
//
//    public static class TaskViewHolder extends RecyclerView.ViewHolder {
//        TextView tvTitle, tvDescription, tvDueDate;
//
//        public TaskViewHolder(@NonNull View itemView) {
//            super(itemView);
//            tvTitle = itemView.findViewById(R.id.tvTitle);
//            tvDescription = itemView.findViewById(R.id.tvDescription);
//            tvDueDate = itemView.findViewById(R.id.tvDueDate);
//        }
//    }
//}





package com.example.stask;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private ArrayList<Task> tasks;
    private OnTaskActionListener listener; // Interface để giao tiếp với Activity

    // 🌟 Interface mới
    public interface OnTaskActionListener {
        void onTaskDelete(int position);
        void onTaskEdit(int position);
        void onTaskStatusChange(int position, boolean isChecked);
    }

    public TaskAdapter(Context context, ArrayList<Task> tasks, OnTaskActionListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());
        holder.tvDueDate.setText("Hết hạn: " + task.getDueDate());

        // 1. Logic cho Checkbox và gạch ngang (Strikethrough)
        boolean isCompleted = task.getIsCompleted() == 1;
        holder.cbIsCompleted.setChecked(isCompleted);
        applyStrikethrough(holder.tvTitle, isCompleted);
        applyStrikethrough(holder.tvDescription, isCompleted);
        applyStrikethrough(holder.tvDueDate, isCompleted);

        // 2. Xử lý sự kiện CheckBox (Đánh dấu đã làm)
        holder.cbIsCompleted.setOnClickListener(v -> {
            // Khi CheckBox được bấm, gọi hàm xử lý trạng thái trong Activity
            if (listener != null) {
                listener.onTaskStatusChange(position, holder.cbIsCompleted.isChecked());
            }
        });

        // 3. Xử lý sự kiện Xóa
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskDelete(position);
            }
        });

        // 4. Xử lý sự kiện Sửa
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskEdit(position);
            }
        });
    }

    // Phương thức trợ giúp để gạch ngang text
    private void applyStrikethrough(TextView textView, boolean strikethrough) {
        if (strikethrough) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    // 🌟 Cập nhật TaskViewHolder
    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDueDate;
        CheckBox cbIsCompleted;
        ImageButton btnEdit, btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            cbIsCompleted = itemView.findViewById(R.id.cbIsCompleted);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}