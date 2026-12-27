package com.donkeymonkey.haki;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public final class UpdateService extends Service {
    public interface Listener { void onUpdate(); }
    public static Listener listener;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public int onStartCommand(final Intent intent, int flags, final int startId) {
        final boolean force = intent != null && intent.getBooleanExtra("force", false);
        final boolean app = intent != null && intent.getBooleanExtra("app", false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (app) PackStore.checkRelease(getApplicationContext());
                    else PackStore.maybeUpdate(getApplicationContext(), force);
                } finally {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            if (listener != null) listener.onUpdate();
                            stopSelf(startId);
                        }
                    });
                }
            }
        }).start();
        return START_NOT_STICKY;
    }
}
