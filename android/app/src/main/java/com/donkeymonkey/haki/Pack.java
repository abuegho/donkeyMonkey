package com.donkeymonkey.haki;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Pack {
    public int version;
    public String titleAr = "حكي";
    public final List<Lesson> lessons = new ArrayList<Lesson>();
    public final Map<String, Item> items = new HashMap<String, Item>();

    public static final class Item {
        public String id;
        public String en;
        public String ar;
        public String say;
        public String exEn;
        public String exAr;
        public String tip;
        public String lessonId;
        public String level;
    }

    public static final class Lesson {
        public String id;
        public String level;
        public String titleAr;
        public String titleEn;
        public String blurbAr;
        public final List<Item> items = new ArrayList<Item>();
    }

    public static Pack parse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        Pack pack = new Pack();
        pack.version = root.getInt("version");
        pack.titleAr = root.optString("titleAr", "حكي");
        JSONArray lessons = root.getJSONArray("lessons");
        for (int i = 0; i < lessons.length(); i++) {
            JSONObject node = lessons.getJSONObject(i);
            Lesson lesson = new Lesson();
            lesson.id = node.getString("id");
            lesson.level = node.getString("level");
            lesson.titleAr = node.getString("titleAr");
            lesson.titleEn = node.getString("titleEn");
            lesson.blurbAr = node.getString("blurbAr");
            JSONArray rawItems = node.getJSONArray("items");
            for (int j = 0; j < rawItems.length(); j++) {
                JSONObject row = rawItems.getJSONObject(j);
                Item item = new Item();
                item.id = row.getString("id");
                item.en = row.getString("en");
                item.ar = row.getString("ar");
                item.say = row.getString("say");
                item.exEn = row.getString("exEn");
                item.exAr = row.getString("exAr");
                item.tip = row.optString("tip", "");
                item.lessonId = lesson.id;
                item.level = lesson.level;
                lesson.items.add(item);
                pack.items.put(item.id, item);
            }
            pack.lessons.add(lesson);
        }
        return pack;
    }

    public Lesson lesson(String id) {
        for (int i = 0; i < lessons.size(); i++) {
            if (lessons.get(i).id.equals(id)) return lessons.get(i);
        }
        return null;
    }

    public Lesson nextUnseen(Db db) {
        for (int i = 0; i < lessons.size(); i++) {
            Lesson lesson = lessons.get(i);
            for (int j = 0; j < lesson.items.size(); j++) {
                if (!db.get(lesson.items.get(j).id).seen) return lesson;
            }
        }
        return lessons.isEmpty() ? null : lessons.get(0);
    }

    public List<Item> all() {
        List<Item> all = new ArrayList<Item>();
        for (int i = 0; i < lessons.size(); i++) all.addAll(lessons.get(i).items);
        return all;
    }
}
