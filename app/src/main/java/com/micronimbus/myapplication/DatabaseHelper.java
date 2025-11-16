package com.micronimbus.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "carcar.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE cars (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT)");

        db.execSQL("CREATE TABLE maintenance (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "car_id INTEGER, " +
                "description TEXT, " +
                "date TEXT, " +
                "time TEXT, " +
                "money TEXT, " +
                "FOREIGN KEY(car_id) REFERENCES cars(id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {

            db.execSQL("ALTER TABLE maintenance ADD COLUMN money TEXT");
        }
    }

    public ArrayList<String> getAllCars() {
        ArrayList<String> carList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, name FROM cars", null);
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            carList.add(id + ": " + name);
        }
        cursor.close();
        return carList;
    }

    public boolean insertCar(String carName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", carName);
        long result = db.insert("cars", null, values);
        return result != -1;
    }

    public boolean insertMaintenance(int carId, String description, String date, String time, String money) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("car_id", carId);
        values.put("description", description);
        values.put("date", date);
        values.put("time", time);
        values.put("money", money);
        long result = db.insert("maintenance", null, values);
        return result != -1;
    }

    public ArrayList<String> getMaintenanceRecordsByCarId(int carId) {
        ArrayList<String> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT m.description, m.date, m.time, m.money, c.name " +
                        "FROM maintenance m " +
                        "JOIN cars c ON m.car_id = c.id " +
                        "WHERE m.car_id = ? " +
                        "ORDER BY m.date, m.time", new String[]{String.valueOf(carId)});
        while (cursor.moveToNext()) {
            String desc = cursor.getString(0);
            String date = cursor.getString(1);
            String time = cursor.getString(2);
            String money = cursor.getString(3);
            records.add("Description: " + desc + "\nDate: " + date + "\nTime: " + time + "\nMoney: " + money);
        }
        cursor.close();
        return records;
    }

    public void deleteCar(int carId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("cars", "id = ?", new String[]{String.valueOf(carId)});
    }
}
