package com.example.phonepet.intelligence.memory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Local CRUD storage. No network access and no automatic collection of private app content. */
public final class MemoryStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "phonepet_memory.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "memories";

    public MemoryStore(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "type TEXT NOT NULL," +
                "content TEXT NOT NULL," +
                "source TEXT NOT NULL," +
                "created_at INTEGER NOT NULL," +
                "confidence INTEGER NOT NULL," +
                "user_confirmed INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE INDEX memories_created_at_idx ON " + TABLE + "(created_at DESC)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Deliberately non-destructive. Add explicit, tested migrations when the schema changes.
    }

    public long add(MemoryEntry entry) {
        if (entry == null) throw new IllegalArgumentException("entry is required");
        ContentValues values = new ContentValues();
        values.put("type", entry.getType().name());
        values.put("content", entry.getContent());
        values.put("source", entry.getSource());
        values.put("created_at", entry.getCreatedAt());
        values.put("confidence", entry.getConfidence());
        values.put("user_confirmed", entry.isUserConfirmed() ? 1 : 0);
        return getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    public List<MemoryEntry> recent(int limit) {
        int safeLimit = Math.max(1, Math.min(200, limit));
        List<MemoryEntry> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE, null, null, null, null, null,
                "created_at DESC", String.valueOf(safeLimit))) {
            while (cursor.moveToNext()) result.add(readEntry(cursor));
        }
        return result;
    }

    public List<MemoryEntry> search(String text, int limit) {
        String query = text == null ? "" : text.trim();
        if (query.isEmpty()) return recent(limit);
        int safeLimit = Math.max(1, Math.min(200, limit));
        List<MemoryEntry> result = new ArrayList<>();
        String escapedQuery = query.replace("\\", "\\\\")
                .replace("%", "\\%").replace("_", "\\_");
        try (Cursor cursor = getReadableDatabase().query(TABLE, null,
                "content LIKE ? ESCAPE '\\'", new String[]{"%" + escapedQuery + "%"},
                null, null, "created_at DESC", String.valueOf(safeLimit))) {
            while (cursor.moveToNext()) result.add(readEntry(cursor));
        }
        return result;
    }

    public int updateContent(long id, String content, boolean userConfirmed) {
        String clean = content == null ? "" : content.trim();
        if (clean.isEmpty() || clean.length() > 2000) {
            throw new IllegalArgumentException("content must contain 1..2000 characters");
        }
        ContentValues values = new ContentValues();
        values.put("content", clean);
        values.put("user_confirmed", userConfirmed ? 1 : 0);
        return getWritableDatabase().update(TABLE, values, "_id=?",
                new String[]{String.valueOf(id)});
    }

    public int updateType(long id, MemoryEntry.Type type) {
        if (type == null) throw new IllegalArgumentException("type is required");
        ContentValues values = new ContentValues();
        values.put("type", type.name());
        return getWritableDatabase().update(TABLE, values, "_id=?",
                new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete(TABLE, "_id=?", new String[]{String.valueOf(id)});
    }

    public int clearAll() {
        return getWritableDatabase().delete(TABLE, null, null);
    }

    private MemoryEntry readEntry(Cursor cursor) {
        return new MemoryEntry(
                cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
                MemoryEntry.Type.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("type"))),
                cursor.getString(cursor.getColumnIndexOrThrow("content")),
                cursor.getString(cursor.getColumnIndexOrThrow("source")),
                cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                cursor.getInt(cursor.getColumnIndexOrThrow("confidence")),
                cursor.getInt(cursor.getColumnIndexOrThrow("user_confirmed")) == 1);
    }
}
