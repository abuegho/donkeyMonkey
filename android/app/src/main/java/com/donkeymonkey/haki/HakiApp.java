package com.donkeymonkey.haki;

import android.app.Application;

public final class HakiApp extends Application {
    public static Pack pack;
    public static Db db;
    public static Speaker speaker;
    public static Prefs prefs;

    @Override
    public void onCreate() {
        super.onCreate();
        db = new Db(this);
        prefs = new Prefs(this);
        pack = PackStore.load(this);
        speaker = new Speaker(this);
    }
}
