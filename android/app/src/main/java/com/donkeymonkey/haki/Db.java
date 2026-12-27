package com.donkeymonkey.haki;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public final class Db extends SQLiteOpenHelper {
    public static final class Card {
        public double ease = 2.5;
        public int interval;
        public int reps;
        public long due;
        public int lapses;
        public boolean seen;
    }

    public Db(Context context) {
        super(context, "haki.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE cards (id TEXT PRIMARY KEY, ease REAL, interval INTEGER, reps INTEGER, due INTEGER, lapses INTEGER, seen INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
    }

    public synchronized Card get(String id) {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT ease, interval, reps, due, lapses, seen FROM cards WHERE id=?", new String[]{id});
        Card card = new Card();
        if (cursor.moveToFirst()) {
            card.ease = cursor.getDouble(0);
            card.interval = cursor.getInt(1);
            card.reps = cursor.getInt(2);
            card.due = cursor.getLong(3);
            card.lapses = cursor.getInt(4);
            card.seen = cursor.getInt(5) == 1;
        }
        cursor.close();
        return card;
    }

    public synchronized void markSeen(String id) {
        Card card = get(id);
        if (card.seen) return;
        card.seen = true;
        card.due = System.currentTimeMillis();
        save(id, card);
    }

    public synchronized void grade(String id, String grade) {
        Card card = get(id);
        long now = System.currentTimeMillis();
        card.seen = true;
        if ("again".equals(grade)) {
            card.ease = Math.max(1.3, Math.round((card.ease - 0.2) * 100.0) / 100.0);
            card.reps = 0;
            card.interval = 0;
            card.due = now + 10L * 60L * 1000L;
            card.lapses += 1;
        } else {
            card.reps += 1;
            int interval = card.reps == 1 ? 1 : card.reps == 2 ? 3 : Math.max(1, (int) Math.round(card.interval * card.ease));
            if ("easy".equals(grade)) {
                card.ease = Math.round((card.ease + 0.15) * 100.0) / 100.0;
                interval = Math.max(interval + 1, (int) Math.round(interval * 1.3));
            }
            card.interval = interval;
            card.due = now + interval * 86400000L;
        }
        save(id, card);
    }

    public synchronized int dueCount(Pack pack) {
        return dueIds(pack).size();
    }

    public synchronized List<String> dueIds(Pack pack) {
        List<String> ids = new ArrayList<String>();
        long now = System.currentTimeMillis();
        List<Pack.Item> items = pack.all();
        for (int i = 0; i < items.size(); i++) {
            Card card = get(items.get(i).id);
            if (card.seen && card.due <= now) ids.add(items.get(i).id);
        }
        return ids;
    }

    public synchronized int seenCount(Pack pack) {
        int count = 0;
        List<Pack.Item> items = pack.all();
        for (int i = 0; i < items.size(); i++) if (get(items.get(i).id).seen) count++;
        return count;
    }

    public synchronized void reset() {
        getWritableDatabase().delete("cards", null, null);
    }

    private void save(String id, Card card) {
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("ease", card.ease);
        values.put("interval", card.interval);
        values.put("reps", card.reps);
        values.put("due", card.due);
        values.put("lapses", card.lapses);
        values.put("seen", card.seen ? 1 : 0);
        getWritableDatabase().insertWithOnConflict("cards", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public static String today() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.YEAR) + "-" + (calendar.get(Calendar.MONTH) + 1) + "-" + calendar.get(Calendar.DAY_OF_MONTH);
    }
}
