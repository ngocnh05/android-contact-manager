package com.example.contactmanager;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

final class ContactDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "contacts.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "contacts";

    private static final String ID = "_id";
    private static final String NAME = "name";
    private static final String PHONE = "phone";

    ContactDbHelper(Context context) {

        super(
                context.getApplicationContext(),
                DB_NAME,
                null,
                DB_VERSION
        );
    }

    // Tạo bảng khi database được khởi tạo lần đầu
    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE " + TABLE + " ("
                        + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + NAME + " TEXT NOT NULL, "
                        + PHONE + " TEXT NOT NULL)"
        );
    }

    // Nâng cấp database
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {

        throw new IllegalStateException(
                "Missing migration "
                        + oldVersion + " -> " + newVersion
        );
    }

    // Đưa dữ liệu vào ContentValues
    private ContentValues values(
            String name,
            String phone
    ) {

        ContentValues values = new ContentValues();

        values.put(NAME, name);
        values.put(PHONE, phone);

        return values;
    }

    // Thêm dữ liệu
    long insert(String name, String phone) {

        return getWritableDatabase().insertOrThrow(
                TABLE,
                null,
                values(name, phone)
        );
    }

    // Cập nhật dữ liệu
    int update(long id, String name, String phone) {
        return getWritableDatabase().update(
                TABLE,
                values(name, phone),
                ID + " = ?",
                new String[]{Long.toString(id)}
        );
    }

    // Xóa dữ liệu
    int delete(long id) {

        return getWritableDatabase().delete(
                TABLE,
                ID + " = ?",
                new String[]{Long.toString(id)}
        );
    }

    // Đọc toàn bộ dữ liệu
    List<Contact> findAll() {

        List<Contact> contacts = new ArrayList<>();

        String[] columns = {
                ID,
                NAME,
                PHONE
        };

        try (Cursor cursor = getReadableDatabase().query(
                TABLE,
                columns,
                null,
                null,
                null,
                null,
                ID + " DESC"
        )) {

            int idCol = cursor.getColumnIndexOrThrow(ID);
            int nameCol = cursor.getColumnIndexOrThrow(NAME);
            int phoneCol = cursor.getColumnIndexOrThrow(PHONE);

            while (cursor.moveToNext()) {

                contacts.add(
                        new Contact(
                                cursor.getLong(idCol),
                                cursor.getString(nameCol),
                                cursor.getString(phoneCol)
                        )
                );
            }
        }

        return contacts;
    }
}