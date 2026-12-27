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
    public static final String RELEASE = "https://api.github.com/repos/abuegho/donkeyMonkey/releases/latest";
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

    public static void checkRelease(Context context) {
        Prefs prefs = new Prefs(context);
        try {
            prefs.note("عم نفحص إصدارات التطبيق…");
            HttpURLConnection connection = open(RELEASE);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.connect();
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new IllegalStateException("release");
            String body = readLimited(connection.getInputStream(), 400000);
            connection.disconnect();
            org.json.JSONObject release = new org.json.JSONObject(body);
            String remote = release.optString("tag_name", "").replaceFirst("^[vV]", "");
            if (remote.length() == 0 || compareVersions(remote, BuildConfig.VERSION_NAME) <= 0) {
                prefs.note("التطبيق محدّث. النسخة " + BuildConfig.VERSION_NAME + ".");
                return;
            }
            org.json.JSONArray assets = release.optJSONArray("assets");
            String url = "";
            String hashUrl = "";
            if (assets != null) {
                for (int i = 0; i < assets.length(); i++) {
                    org.json.JSONObject asset = assets.getJSONObject(i);
                    String name = asset.optString("name", "");
                    String link = asset.optString("browser_download_url", "");
                    if ("haki-english.apk".equals(name)) url = link;
                    if ("haki-english.apk.sha256".equals(name)) hashUrl = link;
                }
            }
            if (!releaseAsset(url)) throw new IllegalStateException("asset");
            File apk = new File(context.getExternalFilesDir(null), "haki-update.apk");
            download(url, apk, 80000000);
            String hash = hashUrl.length() > 0 && releaseAsset(hashUrl) ? readHash(hashUrl) : "";
            if (hash.length() == 64 && !hash.equalsIgnoreCase(sha256(apk))) {
                apk.delete();
                throw new IllegalStateException("hash");
            }
            context.getSharedPreferences("haki", Context.MODE_PRIVATE).edit()
                .putString("apk", apk.getAbsolutePath())
                .putString("apkVersion", remote)
                .apply();
            prefs.note("تنزّل إصدار " + remote + ". اضغط ثبّت تحديث التطبيق.");
        } catch (Exception error) {
            prefs.note("ما قدرنا نجيب إصدار جديد. النسخة " + BuildConfig.VERSION_NAME + " لسا شغّالة.");
        }
    }

    private static boolean releaseAsset(String url) {
        return allowed(url) && url.startsWith("https://github.com/abuegho/donkeyMonkey/releases/download/") && url.indexOf("..") < 0;
    }

    private static String readHash(String url) throws Exception {
        HttpURLConnection connection = open(url);
        connection.setRequestProperty("Accept", "text/plain");
        connection.connect();
        String text = readLimited(connection.getInputStream(), 200).trim();
        connection.disconnect();
        int space = text.indexOf(' ');
        if (space > 0) text = text.substring(0, space);
        return text.trim();
    }

    private static int compareVersions(String left, String right) {
        String[] a = left.split("\\.");
        String[] b = right.split("\\.");
        int count = Math.max(a.length, b.length);
        for (int i = 0; i < count; i++) {
            int av = i < a.length ? number(a[i]) : 0;
            int bv = i < b.length ? number(b[i]) : 0;
            if (av != bv) return av - bv;
        }
        return 0;
    }

    private static int number(String part) {
        int value = 0;
        for (int i = 0; i < part.length(); i++) {
            char c = part.charAt(i);
            if (c < '0' || c > '9') break;
            value = value * 10 + (c - '0');
        }
        return value;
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
