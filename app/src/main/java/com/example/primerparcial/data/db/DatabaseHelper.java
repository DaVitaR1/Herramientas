package com.example.primerparcial.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.primerparcial.data.model.Adventure;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "adventures.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ADVENTURES = "adventures";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_PHOTO_PATH = "photo_path";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LATITUDE = "latitude";
    public static final String COLUMN_LONGITUDE = "longitude";
    public static final String COLUMN_RATING = "rating";
    public static final String COLUMN_IS_ACTIVE = "is_active";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_ADVENTURES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_PHOTO_PATH + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_LATITUDE + " REAL, " +
                    COLUMN_LONGITUDE + " REAL, " +
                    COLUMN_RATING + " REAL, " +
                    COLUMN_IS_ACTIVE + " INTEGER" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADVENTURES);
        onCreate(db);
    }

    private Adventure cursorToAdventure(Cursor cursor) {
        Adventure adventure = new Adventure();
        adventure.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        adventure.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        adventure.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
        adventure.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO_PATH)));
        adventure.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
        adventure.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)));
        adventure.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE)));
        adventure.setRating(cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
        adventure.setIsActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_ACTIVE)));
        return adventure;
    }

    public boolean addAdventure(Adventure adventure) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, adventure.getTitle());
        values.put(COLUMN_DESCRIPTION, adventure.getDescription());
        values.put(COLUMN_PHOTO_PATH, adventure.getPhotoPath());
        values.put(COLUMN_DATE, adventure.getDate());
        values.put(COLUMN_LATITUDE, adventure.getLatitude());
        values.put(COLUMN_LONGITUDE, adventure.getLongitude());
        values.put(COLUMN_RATING, adventure.getRating());
        values.put(COLUMN_IS_ACTIVE, adventure.getIsActive());
        long result = db.insert(TABLE_ADVENTURES, null, values);
        db.close();
        return result != -1;
    }

    public List<Adventure> getActiveAdventures() {
        List<Adventure> adventureList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_IS_ACTIVE + " = ?";
        String[] selectionArgs = { "1" };
        Cursor cursor = db.query(TABLE_ADVENTURES, null, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                adventureList.add(cursorToAdventure(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return adventureList;
    }

    public List<Adventure> getInactiveAdventures() {
        List<Adventure> adventureList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_IS_ACTIVE + " = ?";
        String[] selectionArgs = { "0" };
        Cursor cursor = db.query(TABLE_ADVENTURES, null, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                adventureList.add(cursorToAdventure(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return adventureList;
    }

    public int updateAdventureStatus(int id, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_ACTIVE, isActive ? 1 : 0);
        int rowsAffected = db.update(TABLE_ADVENTURES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected;
    }

    public boolean checkLocationExists(double latitude, double longitude) {
        SQLiteDatabase db = this.getReadableDatabase();
        double epsilon = 0.0001;
        String selection = COLUMN_LATITUDE + " > ? AND " + COLUMN_LATITUDE + " < ? AND " +
                COLUMN_LONGITUDE + " > ? AND " + COLUMN_LONGITUDE + " < ?";
        String[] selectionArgs = new String[]{
                String.valueOf(latitude - epsilon), String.valueOf(latitude + epsilon),
                String.valueOf(longitude - epsilon), String.valueOf(longitude + epsilon)
        };
        Cursor cursor = db.query(TABLE_ADVENTURES, new String[]{COLUMN_ID}, selection, selectionArgs, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public Adventure getAdventureById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ADVENTURES, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        if (cursor == null || cursor.getCount() == 0) {
            if(cursor != null) cursor.close();
            db.close();
            return null;
        }
        cursor.moveToFirst();
        Adventure adventure = cursorToAdventure(cursor);
        cursor.close();
        db.close();
        return adventure;
    }

    public boolean updateAdventure(Adventure adventure) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, adventure.getTitle());
        values.put(COLUMN_DESCRIPTION, adventure.getDescription());
        values.put(COLUMN_PHOTO_PATH, adventure.getPhotoPath());
        values.put(COLUMN_RATING, adventure.getRating());
        values.put(COLUMN_LATITUDE, adventure.getLatitude());
        values.put(COLUMN_LONGITUDE, adventure.getLongitude());
        int rowsAffected = db.update(TABLE_ADVENTURES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(adventure.getId())});
        db.close();
        return rowsAffected > 0;
    }

    public List<Adventure> searchActiveAdventures(String query) {
        List<Adventure> adventureList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        int idQuery = -1;
        try {
            idQuery = Integer.parseInt(query);
        } catch (NumberFormatException e) { /* No es un número */ }

        if (idQuery != -1) {
            String selection = "(" + COLUMN_TITLE + " LIKE ? OR " + COLUMN_ID + " = ?) AND " + COLUMN_IS_ACTIVE + " = ?";
            String[] selectionArgs = new String[]{"%" + query + "%", String.valueOf(idQuery), "1"};
            cursor = db.query(TABLE_ADVENTURES, null, selection, selectionArgs, null, null, null);
        } else {
            String selection = COLUMN_TITLE + " LIKE ? AND " + COLUMN_IS_ACTIVE + " = ?";
            String[] selectionArgs = new String[]{"%" + query + "%", "1"};
            cursor = db.query(TABLE_ADVENTURES, null, selection, selectionArgs, null, null, null);
        }

        if (cursor.moveToFirst()) {
            do {
                adventureList.add(cursorToAdventure(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return adventureList;
    }

    public void deleteAdventure(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ADVENTURES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}