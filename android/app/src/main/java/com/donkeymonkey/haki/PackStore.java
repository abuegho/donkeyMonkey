package com.donkeymonkey.haki;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

public final class PackStore {
    public static final String MANIFEST = "https://raw.githubusercontent.com/abuegho/donkeyMonkey/main/packs/manifest.json";
    private static final long WEEK = 7L * 24L * 60L * 60L * 1000L;

    public static Pack load(Context context) {
        Pack bundled = readAsset(context);
        File file = new File(context.getFilesDir(), "pack.json");
        if (!file.exists()) return bundled;
        try {
            Pack downloaded = Pack.parse(readFile(file));
            if (downloaded.version >= bundled.version) return downloaded;
        } catch (Exception ignored) {
        }
        return bundled;
    }

    public static void maybeUpdate(Context context, boolean force) {
        Prefs prefs = new Prefs(context);
        if (!force && !prefs.autoUpdate()) return;
        if (!force && prefs.lastCheck() > 0 && System.currentTimeMillis() - prefs.lastCheck() < WEEK) return;
        if (!force && prefs.wifiOnly() && !onWifi(context)) {
            prefs.lastCheck(System.currentTimeMillis());
            prefs.note("التحديث التلقائي مستنى الواي فاي. الحصة المحلية شغّالة.");
            return;
        }
        try {
            HttpURLConnection connection = open(MANIFEST);
            if (prefs.etag().length() > 0) connection.setRequestProperty("If-None-Match", prefs.etag());
            connection.connect();
            int code = connection.getResponseCode();
            if (code == 304) {
                prefs.lastCheck(System.currentTimeMillis());
                prefs.note("ما في تحديث. ما نزل شي.");
                connection.disconnect();
                return;
            }
            if (code < 200 || code >= 300) throw new IllegalStateException("manifest");
            String body = readLimited(connection.getInputStream(), 100000);
            String etag = connection.getHeaderField("ETag");
            connection.disconnect();
            org.json.JSONObject manifest = new org.json.JSONObject(body);
            int remote = manifest.optInt("version", 0);
            Pack current = HakiApp.pack != null ? HakiApp.pack : load(context);
            if (remote <= current.version) {
                prefs.lastCheck(System.currentTimeMillis());
                if (etag != null) prefs.etag(etag);
                prefs.note("الحصة محدّثة. فحصّينا ملف صغير وما نزّلنا الدروس.");
                return;
            }
            String url = manifest.optString("url", "");
            if (!allowed(url)) throw new IllegalStateException("url");
            File tmp = new File(context.getFilesDir(), "pack.json.tmp");
            int bytes = download(url, tmp, 2000000);
            String expected = manifest.optString("sha256", "");
            if (expected.length() == 64 && !expected.equals(sha256(tmp))) {
                tmp.delete();
                throw new IllegalStateException("hash");
            }
            Pack parsed = Pack.parse(readFile(tmp));
            File dest = new File(context.getFilesDir(), "pack.json");
            if (dest.exists()) dest.delete();
            if (!tmp.renameTo(dest)) throw new IllegalStateException("rename");
            HakiApp.pack = parsed;
            prefs.lastCheck(System.currentTimeMillis());
            if (etag != null) prefs.etag(etag);
            prefs.note("تنزّل تحديث الحصة، " + Math.max(1, bytes / 1024) + " ك.ب، وصار جاهز.");
            considerApp(context, manifest.optJSONObject("app"));
        } catch (Exception error) {
            prefs.lastCheck(System.currentTimeMillis());
            prefs.note("ما قدرنا نتحقق هلق. الحصة المحفوظة لسا شغّالة من غير نت.");
        }
    }

    private static void considerApp(Context context, org.json.JSONObject app) {
        if (app == null) return;
        int code = app.optInt("versionCode", 0);
        String url = app.optString("apkUrl", "");
        String hash = app.optString("sha256", "");
        if (code <= BuildConfig.VERSION_CODE || url.length() == 0 || hash.length() != 64) return;
        if (!allowed(url)) return;
        try {
            File apk = new File(context.getExternalFilesDir(null), "haki-update.apk");
            download(url, apk, 80000000);
            if (!hash.equalsIgnoreCase(sha256(apk))) {
                apk.delete();
                return;
            }
            new Prefs(context).note("في تحديث للتطبيق جاهز للتثبيت من الإعدادات.");
            context.getSharedPreferences("haki", Context.MODE_PRIVATE).edit().putString("apk", apk.getAbsolutePath()).apply();
        } catch (Exception ignored) {
        }
    }

    private static boolean onWifi(Context context) {
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) return false;
        NetworkInfo info = manager.getActiveNetworkInfo();
        return info != null && info.isConnected() && info.getType() == ConnectivityManager.TYPE_WIFI;
    }

    private static boolean allowed(String url) {
        try {
            URL parsed = new URL(url);
            if (!"https".equals(parsed.getProtocol())) return false;
            String host = parsed.getHost();
            return "raw.githubusercontent.com".equals(host) || "github.com".equals(host) || host.endsWith(".githubusercontent.com");
        } catch (Exception error) {
            return false;
        }
    }

    private static HttpURLConnection open(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(30000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "HakiEnglish/1.0");
        return connection;
    }

    private static int download(String url, File dest, int max) throws Exception {
        HttpURLConnection connection = open(url);
        connection.setRequestProperty("Accept", "*/*");
        connection.connect();
        URL finalUrl = connection.getURL();
        if (finalUrl == null || !allowed(finalUrl.toString())) {
            connection.disconnect();
            throw new IllegalStateException("redirect");
        }
        InputStream input = connection.getInputStream();
        FileOutputStream output = new FileOutputStream(dest);
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) >= 0) {
            total += read;
            if (total > max) {
                output.close();
                input.close();
                dest.delete();
                throw new IllegalStateException("size");
            }
            output.write(buffer, 0, read);
        }
        output.close();
        input.close();
        connection.disconnect();
        return total;
    }

    private static Pack readAsset(Context context) {
        try {
            InputStream input = context.getAssets().open("packs/en-us-levantine.json");
            return Pack.parse(readLimited(input, 2000000));
        } catch (Exception error) {
            return new Pack();
        }
    }

    private static String readFile(File file) throws Exception {
        FileInputStream input = new FileInputStream(file);
        String text = readLimited(input, 2000000);
        return text;
    }

    private static String readLimited(InputStream input, int max) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) >= 0) {
            total += read;
            if (total > max) throw new IllegalStateException("size");
            output.write(buffer, 0, read);
        }
        input.close();
        return output.toString("UTF-8");
    }

    public static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        FileInputStream input = new FileInputStream(file);
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) >= 0) digest.update(buffer, 0, read);
        input.close();
        byte[] bytes = digest.digest();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) builder.append(String.format("%02x", bytes[i] & 0xff));
        return builder.toString();
    }
}
