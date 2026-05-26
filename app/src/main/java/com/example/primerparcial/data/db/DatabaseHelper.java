package com.example.primerparcial.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.data.model.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "adventures.db";
    private static final int DATABASE_VERSION = 4;

    // --- Tabla Adventures ---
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
    public static final String COLUMN_ADVENTURE_USER_ID = "user_id";

    // --- Tabla Users ---
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_GENDER = "gender";
    public static final String COLUMN_USER_BIRTH_DATE = "birth_date";
    public static final String COLUMN_USER_PHONE = "phone";

    private static final String TABLE_ADVENTURES_CREATE =
            "CREATE TABLE " + TABLE_ADVENTURES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_PHOTO_PATH + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_LATITUDE + " REAL, " +
                    COLUMN_LONGITUDE + " REAL, " +
                    COLUMN_RATING + " REAL, " +
                    COLUMN_IS_ACTIVE + " INTEGER, " +
                    COLUMN_ADVENTURE_USER_ID + " INTEGER DEFAULT 0" +
                    ");";

    private static final String TABLE_USERS_CREATE =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USER_NAME + " TEXT NOT NULL, " +
                    COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                    COLUMN_USER_PASSWORD + " TEXT NOT NULL, " +
                    COLUMN_USER_GENDER + " TEXT NOT NULL, " +
                    COLUMN_USER_BIRTH_DATE + " TEXT NOT NULL, " +
                    COLUMN_USER_PHONE + " TEXT NOT NULL UNIQUE" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_ADVENTURES_CREATE);
        db.execSQL(TABLE_USERS_CREATE);
        insertAdminUser(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(TABLE_USERS_CREATE);
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_ADVENTURES + " ADD COLUMN " +
                    COLUMN_ADVENTURE_USER_ID + " INTEGER DEFAULT 0");
        }
        insertAdminUser(db);
    }

    private void insertAdminUser(SQLiteDatabase db) {
        Cursor c = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + " = ?", new String[]{"admin"}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        if (!exists) {
            ContentValues v = new ContentValues();
            v.put(COLUMN_USER_NAME, "Admin");
            v.put(COLUMN_USER_EMAIL, "admin");
            v.put(COLUMN_USER_PASSWORD, "admin");
            v.put(COLUMN_USER_GENDER, "N/A");
            v.put(COLUMN_USER_BIRTH_DATE, "01/01/2000");
            v.put(COLUMN_USER_PHONE, "0000000000");
            db.insert(TABLE_USERS, null, v);
        }
    }

    // =====================================================================
    // MÉTODOS DE USUARIOS
    // =====================================================================

    public boolean addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_GENDER, user.getGender());
        values.put(COLUMN_USER_BIRTH_DATE, user.getBirthDate());
        values.put(COLUMN_USER_PHONE, user.getPhone());
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public User getUserByEmailAndPassword(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + " = ? AND " + COLUMN_USER_PASSWORD + " = ?",
                new String[]{email, password}, null, null, null);
        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) cursor.close();
            db.close();
            return null;
        }
        User user = cursorToUser(cursor);
        cursor.close();
        db.close();
        return user;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) cursor.close();
            db.close();
            return null;
        }
        User user = cursorToUser(cursor);
        cursor.close();
        db.close();
        return user;
    }

    public boolean isEmailTaken(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + " = ?", new String[]{email}, null, null, null);
        boolean taken = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return taken;
    }

    public boolean isPhoneTaken(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_PHONE + " = ?", new String[]{phone}, null, null, null);
        boolean taken = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return taken;
    }

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)));
        user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_GENDER)));
        user.setBirthDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_BIRTH_DATE)));
        user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)));
        return user;
    }

    public List<User> getAllUsersExceptAdmin() {
        List<User> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + " != ?", new String[]{"admin"}, null, null, COLUMN_USER_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do { users.add(cursorToUser(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return users;
    }

    public List<Adventure> getAllAdventures() {
        List<Adventure> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ADVENTURES, null, null, null, null, null, COLUMN_DATE + " DESC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToAdventure(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteUserAndAdventures(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ADVENTURES, COLUMN_ADVENTURE_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.delete(TABLE_USERS, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
    }

    public void deleteAllUsersExceptAdmin() {
        SQLiteDatabase db = this.getWritableDatabase();
        // First get all non-admin user IDs to delete their adventures
        Cursor c = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + " != ?", new String[]{"admin"}, null, null, null);
        if (c.moveToFirst()) {
            do {
                int uid = c.getInt(0);
                db.delete(TABLE_ADVENTURES, COLUMN_ADVENTURE_USER_ID + " = ?", new String[]{String.valueOf(uid)});
            } while (c.moveToNext());
        }
        c.close();
        db.delete(TABLE_USERS, COLUMN_USER_EMAIL + " != ?", new String[]{"admin"});
        db.close();
    }

    public void deleteAdventuresByIds(java.util.Set<Integer> ids) {
        SQLiteDatabase db = this.getWritableDatabase();
        for (int id : ids) {
            db.delete(TABLE_ADVENTURES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        }
        db.close();
    }

    public void deleteAllAdventures() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ADVENTURES, null, null);
        db.close();
    }

    public List<User> searchUsers(String query, int excludeUserId) {
        List<User> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        try {
            int idQuery = Integer.parseInt(query);
            cursor = db.query(TABLE_USERS, null,
                    COLUMN_USER_ID + " = ? AND " + COLUMN_USER_ID + " != ?",
                    new String[]{String.valueOf(idQuery), String.valueOf(excludeUserId)},
                    null, null, null);
        } catch (NumberFormatException e) {
            cursor = db.query(TABLE_USERS, null,
                    COLUMN_USER_NAME + " LIKE ? AND " + COLUMN_USER_ID + " != ?",
                    new String[]{"%" + query + "%", String.valueOf(excludeUserId)},
                    null, null, null);
        }
        if (cursor.moveToFirst()) {
            do { users.add(cursorToUser(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return users;
    }

    public List<Adventure> getAdventuresByUserId(int userId) {
        List<Adventure> adventures = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ADVENTURES, null,
                COLUMN_ADVENTURE_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, COLUMN_DATE + " DESC");
        if (cursor.moveToFirst()) {
            do { adventures.add(cursorToAdventure(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return adventures;
    }

    // =====================================================================
    // MÉTODOS DE AVENTURAS
    // =====================================================================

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
        int uidx = cursor.getColumnIndex(COLUMN_ADVENTURE_USER_ID);
        if (uidx >= 0) adventure.setUserId(cursor.getInt(uidx));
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
        values.put(COLUMN_ADVENTURE_USER_ID, adventure.getUserId());
        long result = db.insert(TABLE_ADVENTURES, null, values);
        db.close();
        return result != -1;
    }

    public List<Adventure> getActiveAdventures() {
        return getAdventuresByStatus(1, -1);
    }

    public List<Adventure> getActiveAdventures(int userId) {
        return getAdventuresByStatus(1, userId);
    }

    public List<Adventure> getInactiveAdventures() {
        return getAdventuresByStatus(0, -1);
    }

    public List<Adventure> getInactiveAdventures(int userId) {
        return getAdventuresByStatus(0, userId);
    }

    private List<Adventure> getAdventuresByStatus(int status, int userId) {
        List<Adventure> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (userId == -1) {
            cursor = db.query(TABLE_ADVENTURES, null, COLUMN_IS_ACTIVE + " = ?",
                    new String[]{String.valueOf(status)}, null, null, null);
        } else {
            cursor = db.query(TABLE_ADVENTURES, null,
                    COLUMN_IS_ACTIVE + " = ? AND " + COLUMN_ADVENTURE_USER_ID + " = ?",
                    new String[]{String.valueOf(status), String.valueOf(userId)}, null, null, null);
        }
        if (cursor.moveToFirst()) {
            do { list.add(cursorToAdventure(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int updateAdventureStatus(int id, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_ACTIVE, isActive ? 1 : 0);
        int rowsAffected = db.update(TABLE_ADVENTURES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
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
        Cursor cursor = db.query(TABLE_ADVENTURES, new String[]{COLUMN_ID}, selection,
                selectionArgs, null, null, null);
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
            if (cursor != null) cursor.close();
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
        return searchActiveAdventures(query, -1);
    }

    public List<Adventure> searchActiveAdventures(String query, int userId) {
        List<Adventure> adventureList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        int idQuery = -1;
        try { idQuery = Integer.parseInt(query); } catch (NumberFormatException e) { /* not a number */ }

        String userFilter = userId == -1 ? "" : " AND " + COLUMN_ADVENTURE_USER_ID + " = " + userId;

        if (idQuery != -1) {
            String sel = "(" + COLUMN_TITLE + " LIKE ? OR " + COLUMN_ID + " = ?) AND " + COLUMN_IS_ACTIVE + " = ?";
            cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVENTURES + " WHERE (" +
                    COLUMN_TITLE + " LIKE ? OR " + COLUMN_ID + " = ?) AND " + COLUMN_IS_ACTIVE + " = 1" + userFilter,
                    new String[]{"%" + query + "%", String.valueOf(idQuery)});
        } else {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVENTURES + " WHERE " +
                    COLUMN_TITLE + " LIKE ? AND " + COLUMN_IS_ACTIVE + " = 1" + userFilter,
                    new String[]{"%" + query + "%"});
        }

        if (cursor.moveToFirst()) {
            do { adventureList.add(cursorToAdventure(cursor)); } while (cursor.moveToNext());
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
