package com.example.todoapp.Utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.CharArrayBuffer;
import android.database.ContentObserver;
import android.database.Cursor;
import android.database.DataSetObserver;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.todoapp.Model.ToDoModel;

import java.util.ArrayList;
import java.util.List;

public class DataBaseHelper extends SQLiteOpenHelper {

    private SQLiteDatabase db;

    private static final String DATABASE_NAME = "TODO_DATABASE";
    private static final String TABLE_NAME = "TODO_TABLE";
    private static final String COL_1 = "ID";
    private static final String COL_2 = "TASK";
    private  static final String COL_3 = "STATUS";

    private static final String USER_TABLE = "USER_TABLE";
    private static final String U_COL_1 = "USER_ID";
    private  static  final  String U_COL_2 = "USERNAME";
    private  static  final  String U_COL_3 = "PASSWORD";

    public DataBaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(ID INTEGER PRIMARY KEY AUTOINCREMENT, TASK TEXT, STATUS INTEGER, USERNAME TEXT)");
        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + USER_TABLE + "(USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, USERNAME TEXT, PASSWORD TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " +USER_TABLE);
        onCreate(sqLiteDatabase);
    }

    public void insertTask(ToDoModel model, String username){
        db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_2, model.getTask());
        values.put(COL_3, 0);
        values.put("USERNAME",username);
        long result = db.insert(TABLE_NAME, null, values);
    }

    public void updateTask(int id, String task){
        db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_2, task);
        db.update(TABLE_NAME, values, "ID=?", new String[]{String.valueOf(id)});
    }

    public void updateStatus(int id, int status){
        db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_3, status);
        db.update(TABLE_NAME, values, "ID=?", new String[]{String.valueOf(id)});
    }

    public void deleteTask(int id){
        db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "ID=?", new String[]{String.valueOf(id)});
    }

    public  boolean registerUser(String username, String password){
        db = this.getWritableDatabase();
        ContentValues values= new ContentValues();
        values.put(U_COL_2, username);
        values.put(U_COL_3, password);
        long result = db.insert(USER_TABLE, null, values);
        return result != -1;
    }

    public  boolean loginUser(String username, String password){
        db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + USER_TABLE + " WHERE USERNAME=? AND PASSWORD=?",new String[]{username,password}
        );
        if(cursor.getCount()>0){
            cursor.close();
            return true;
        }else {
            cursor.close();
            return false;
        }
    }

    public List<ToDoModel> getAllTasks(String username){
        db = this.getWritableDatabase();
        Cursor cursor = null;
        List<ToDoModel> modelList = new ArrayList<>();

        db.beginTransaction();
        try {
            cursor = db.rawQuery("SELECT * FROM " +TABLE_NAME + " WHERE USERNAME=?", new String[]{username});
            if(cursor !=null){
                if(cursor.moveToFirst()){
                    do{
                        ToDoModel task = new ToDoModel();
                        task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_1)));
                        task.setTask(cursor.getString(cursor.getColumnIndexOrThrow(COL_2)));
                        task.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(COL_3)));
                        modelList.add(task);
                    }while (cursor.moveToNext());
                }
            }

            db.setTransactionSuccessful();

        }finally {
            db.endTransaction();
            cursor.close();
        }
        return modelList;
    }
}
