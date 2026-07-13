package com.example.assigment_app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static class User {
        public final String name;
        public final String email;
        public final long createdAt;

        public User(String name, String email, long createdAt) {
            this.name = name;
            this.email = email;
            this.createdAt = createdAt;
        }
    }

    public static class JournalEntry {
        public final String mood;
        public final String content;
        public final long createdAt;

        public JournalEntry(String mood, String content, long createdAt) {
            this.mood = mood;
            this.content = content;
            this.createdAt = createdAt;
        }
    }

    private static final String DATABASE_NAME = "calmu.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD_HASH = "password_hash";
    private static final String COLUMN_CREATED_AT = "created_at";

    private static final String TABLE_JOURNAL_ENTRIES = "journal_entries";
    private static final String COLUMN_JOURNAL_USER_EMAIL = "user_email";
    private static final String COLUMN_JOURNAL_MOOD = "mood";
    private static final String COLUMN_JOURNAL_CONTENT = "content";

    public static final int FREE_JOURNAL_ENTRY_LIMIT = 5;

    private static final String[] MOOD_ORDER = {"Low", "Neutral", "Good", "Happy"};

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + COLUMN_PASSWORD_HASH + " TEXT NOT NULL, "
                + COLUMN_CREATED_AT + " INTEGER NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_JOURNAL_ENTRIES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_JOURNAL_USER_EMAIL + " TEXT NOT NULL COLLATE NOCASE, "
                + COLUMN_JOURNAL_MOOD + " TEXT NOT NULL, "
                + COLUMN_JOURNAL_CONTENT + " TEXT NOT NULL, "
                + COLUMN_CREATED_AT + " INTEGER NOT NULL"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_JOURNAL_ENTRIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + " = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                null
        )) {
            return cursor.moveToFirst();
        }
    }

    public boolean createUser(String name, String email, String password) {
        if (emailExists(email)) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name.trim());
        values.put(COLUMN_EMAIL, normalizeEmail(email));
        values.put(COLUMN_PASSWORD_HASH, hashPassword(password));
        values.put(COLUMN_CREATED_AT, System.currentTimeMillis());

        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_USERS, null, values) != -1;
    }

    public boolean isValidLogin(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_PASSWORD_HASH},
                COLUMN_EMAIL + " = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                null
        )) {
            if (!cursor.moveToFirst()) {
                return false;
            }

            String storedHash = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD_HASH));
            return storedHash.equals(hashPassword(password));
        }
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_NAME, COLUMN_EMAIL, COLUMN_CREATED_AT},
                COLUMN_EMAIL + " = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                null
        )) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return new User(
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
            );
        }
    }

    public long insertJournalEntry(String email, String mood, String content) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_JOURNAL_USER_EMAIL, normalizeEmail(email));
        values.put(COLUMN_JOURNAL_MOOD, mood);
        values.put(COLUMN_JOURNAL_CONTENT, content);
        values.put(COLUMN_CREATED_AT, System.currentTimeMillis());

        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_JOURNAL_ENTRIES, null, values);
    }

    public int getJournalEntryCount(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_JOURNAL_ENTRIES,
                new String[]{"COUNT(*) AS entry_count"},
                COLUMN_JOURNAL_USER_EMAIL + " = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                null
        )) {
            if (!cursor.moveToFirst()) {
                return 0;
            }
            return cursor.getInt(cursor.getColumnIndexOrThrow("entry_count"));
        }
    }

    /**
     * Rounded average mood across all of this user's entries, or null if they have none yet.
     */
    public String getAverageMood(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_JOURNAL_ENTRIES,
                new String[]{COLUMN_JOURNAL_MOOD},
                COLUMN_JOURNAL_USER_EMAIL + " = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                null
        )) {
            int total = 0;
            int count = 0;
            while (cursor.moveToNext()) {
                String mood = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_MOOD));
                int weight = indexOfMood(mood);
                if (weight >= 0) {
                    total += weight;
                    count++;
                }
            }
            if (count == 0) {
                return null;
            }
            int rounded = Math.round(total / (float) count);
            rounded = Math.max(0, Math.min(MOOD_ORDER.length - 1, rounded));
            return MOOD_ORDER[rounded];
        }
    }

    public List<JournalEntry> getRecentJournalEntries(String email, int limit) {
        List<JournalEntry> entries = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_JOURNAL_ENTRIES,
                new String[]{COLUMN_JOURNAL_MOOD, COLUMN_JOURNAL_CONTENT, COLUMN_CREATED_AT},
                COLUMN_JOURNAL_USER_EMAIL + " = ?",
                new String[]{normalizeEmail(email)},
                null,
                null,
                COLUMN_CREATED_AT + " DESC",
                String.valueOf(limit)
        )) {
            while (cursor.moveToNext()) {
                entries.add(new JournalEntry(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_MOOD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JOURNAL_CONTENT)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                ));
            }
        }
        return entries;
    }

    private static int indexOfMood(String mood) {
        for (int i = 0; i < MOOD_ORDER.length; i++) {
            if (MOOD_ORDER[i].equals(mood)) {
                return i;
            }
        }
        return -1;
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
