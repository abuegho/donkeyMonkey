package com.donkeymonkey.haki;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Handler;
import android.os.Looper;

/** Receives the system install result and opens the confirmation screen. */
public final class InstallReceiver extends BroadcastReceiver {
    public static final String ACTION = "com.donkeymonkey.haki.INSTALL_RESULT";

    public static PendingIntent callback(Context context, int sessionId) {
        Intent intent = new Intent(context, InstallReceiver.class);
        intent.setAction(ACTION);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
        return PendingIntent.getBroadcast(context, sessionId, intent, flags);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = intent.getParcelableExtra(Intent.EXTRA_INTENT);
            if (confirm != null) {
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(confirm);
            }
            return;
        }
        Prefs prefs = new Prefs(context);
        if (status == PackageInstaller.STATUS_SUCCESS) prefs.note("تم تثبيت التحديث.");
        else prefs.note("ما ثبت التحديث. اضغط الزر مرة ثانية.");
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (HostActivity.visible != null) HostActivity.visible.refresh();
            }
        });
    }
}
