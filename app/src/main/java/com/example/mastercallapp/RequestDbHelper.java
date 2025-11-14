package com.example.mastercallapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class RequestDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "master_requests.db";
    private static final int DB_VERSION = 2;

    public RequestDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Миграция с версии 1 на 2
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE requests ADD COLUMN type TEXT DEFAULT ''");
                db.execSQL("ALTER TABLE requests ADD COLUMN date TEXT DEFAULT ''");
                db.execSQL("ALTER TABLE requests ADD COLUMN time TEXT DEFAULT ''");
                Log.d("RequestDbHelper", "Миграция базы данных выполнена успешно");
            } catch (Exception e) {
                Log.e("RequestDbHelper", "Ошибка миграции базы данных", e);
                // Если миграция не удалась, создаем таблицу заново
                db.execSQL("DROP TABLE IF EXISTS requests");
                createTable(db);
            }
        }
    }

    private void createTable(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE requests (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "client_name TEXT, " +
                "phone TEXT, " +
                "issue TEXT, " +
                "status TEXT, " +
                "type TEXT, " +
                "date TEXT, " +
                "time TEXT)";
        db.execSQL(CREATE_TABLE);
        Log.d("RequestDbHelper", "Таблица создана");
    }

    public long insertRequest(Request request) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("client_name", request.getClientName());
        values.put("phone", request.getPhone());
        values.put("issue", request.getIssue());
        values.put("status", request.getStatus());
        values.put("type", request.getType());
        values.put("date", request.getDate());
        values.put("time", request.getTime());

        long result = db.insert("requests", null, values);
        db.close();

        Log.d("RequestDbHelper", "Заявка добавлена с ID: " + result);
        return result;
    }

    public List<Request> getAllRequests() {
        List<Request> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Используем прямой запрос для получения всех данных
        Cursor cursor = db.rawQuery("SELECT * FROM requests", null);

        if (cursor != null) {
            try {
                final int idIndex = cursor.getColumnIndex("id");
                final int clientNameIndex = cursor.getColumnIndex("client_name");
                final int phoneIndex = cursor.getColumnIndex("phone");
                final int issueIndex = cursor.getColumnIndex("issue");
                final int statusIndex = cursor.getColumnIndex("status");
                final int typeIndex = cursor.getColumnIndex("type");
                final int dateIndex = cursor.getColumnIndex("date");
                final int timeIndex = cursor.getColumnIndex("time");

                Log.d("RequestDbHelper", "Получено записей: " + cursor.getCount());
                Log.d("RequestDbHelper", "Колонки: " + cursor.getColumnCount());

                if (cursor.moveToFirst()) {
                    do {
                        Request r = new Request();
                        r.setId(cursor.getInt(idIndex));

                        if (clientNameIndex != -1) r.setClientName(cursor.getString(clientNameIndex));
                        if (phoneIndex != -1) r.setPhone(cursor.getString(phoneIndex));
                        if (issueIndex != -1) r.setIssue(cursor.getString(issueIndex));
                        if (statusIndex != -1) r.setStatus(cursor.getString(statusIndex));
                        if (typeIndex != -1) r.setType(cursor.getString(typeIndex));
                        if (dateIndex != -1) r.setDate(cursor.getString(dateIndex));
                        if (timeIndex != -1) r.setTime(cursor.getString(timeIndex));

                        list.add(r);
                        Log.d("RequestDbHelper", "Загружена заявка: " + r.toString());
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }

        db.close();
        Log.d("RequestDbHelper", "Всего заявок в базе: " + list.size());
        return list;
    }

    public int updateRequest(Request request) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("client_name", request.getClientName());
        values.put("phone", request.getPhone());
        values.put("issue", request.getIssue());
        values.put("status", request.getStatus());
        values.put("type", request.getType());
        values.put("date", request.getDate());
        values.put("time", request.getTime());

        int result = db.update("requests", values, "id = ?", new String[]{String.valueOf(request.getId())});
        db.close();

        Log.d("RequestDbHelper", "Заявка обновлена. Результат: " + result);
        return result;
    }

    public void deleteRequest(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("requests", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        Log.d("RequestDbHelper", "Заявка удалена с ID: " + id);
    }
}