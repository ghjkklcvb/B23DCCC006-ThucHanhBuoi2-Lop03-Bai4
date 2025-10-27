package com.example.stask;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "stask.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_TASKS = "tasks";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TASKS + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT," +
                "description TEXT," +
                "dueDate TEXT," +
                "isCompleted INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", task.getTitle());
        cv.put("description", task.getDescription());
        cv.put("dueDate", task.getDueDate());
        cv.put("isCompleted", task.getIsCompleted());
        long result = db.insert(TABLE_TASKS, null, cv);
        db.close();
        return result;
    }

    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS, null);
        if (cursor.moveToFirst()) {
            do {
                Task t = new Task();
                t.setId(cursor.getInt(0));
                t.setTitle(cursor.getString(1));
                t.setDescription(cursor.getString(2));
                t.setDueDate(cursor.getString(3));
                t.setIsCompleted(cursor.getInt(4));
                list.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteAllTasks() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, null, null);
        db.close();
    }


    // 🌟 Hàm mới: Xóa một công việc cụ thể
    public int deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TASKS, "id = ?", new String[]{String.valueOf(taskId)});
        db.close();
        return result; // Trả về số hàng bị xóa
    }

    // 🌟 Hàm mới: Cập nhật trạng thái (hoàn thành)
    public int updateTaskStatus(int taskId, int isCompleted) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isCompleted", isCompleted);
        int result = db.update(TABLE_TASKS, cv, "id = ?", new String[]{String.valueOf(taskId)});
        db.close();
        return result; // Trả về số hàng bị cập nhật
    }

    // 🌟 Hàm mới: Cập nhật thông tin công việc (dùng cho Edit)
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", task.getTitle());
        cv.put("description", task.getDescription());
        cv.put("dueDate", task.getDueDate());
        cv.put("isCompleted", task.getIsCompleted());

        int result = db.update(TABLE_TASKS, cv, "id = ?", new String[]{String.valueOf(task.getId())});
        db.close();
        return result;
    }

    // 🌟 Hàm mới: Lấy công việc theo trạng thái
    public ArrayList<Task> getTasksByStatus(int status) {
        ArrayList<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query;
        String[] selectionArgs = null;

        if (status == -1) {
            // Lấy TẤT CẢ công việc
            query = "SELECT * FROM " + TABLE_TASKS;
        } else {
            // Lấy công việc theo trạng thái (0 hoặc 1)
            query = "SELECT * FROM " + TABLE_TASKS + " WHERE isCompleted = ?";
            selectionArgs = new String[]{String.valueOf(status)};
        }

        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                Task t = new Task();
                t.setId(cursor.getInt(0));
                t.setTitle(cursor.getString(1));
                t.setDescription(cursor.getString(2));
                t.setDueDate(cursor.getString(3));
                t.setIsCompleted(cursor.getInt(4));
                list.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

}
