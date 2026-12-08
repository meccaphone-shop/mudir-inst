package com.abdullah.mudirinst;

import android.content.Context;
import android.provider.Settings;
import android.util.Base64;
import java.io.File;
import java.io.FileInputStream;
import java.util.Arrays;
import java.util.Locale;
import org.json.JSONObject;

/** أوامر زيادة على اللي كان موجود: قراءة الإشعارات وقراءة ملف من التليفون. */
final class Extras {
    /** أي باكدج فيه واحدة من الكلمات دي ما بيتسجلش ولا بيتبعت: بنوك، محافظ، أكواد، باسوردات، إعدادات، متجر. */
    static final String[] BLOCK = {
            "bank", "wallet", "pay", "otp", "authy", "authenticat", "1password", "bitwarden",
            "lastpass", "keepass", "dashlane", "enpass", "password", "com.android.settings",
            "packageinstaller", "permissioncontroller", "vending", "google.android.gms",
            "instapay", "fawry", "banquemisr", "qnb", "cibeg", "paymob",
            "apps.messaging", "android.mms", "android.messaging"
    };

    private Extras() {
    }

    static boolean blocked(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return true;
        }
        if (Policy.blockedReason(pkg) != null) {
            return true;
        }
        String low = pkg.toLowerCase(Locale.US);
        for (String s : BLOCK) {
            if (low.contains(s)) {
                return true;
            }
        }
        return false;
    }

    /** قراءة الإشعارات اللي اتسمعت من غير ما تتسجل على القرص. */
    static JSONObject notifications(Context context, JSONObject p) throws Exception {
        int limit = p == null ? 30 : p.optInt("limit", 30);
        if (limit <= 0 || limit > 100) {
            limit = 30;
        }
        long since = p == null ? 0L : p.optLong("since", 0L);
        String pkg = p == null ? "" : p.optString("pkg", "");
        JSONObject o = new JSONObject();
        o.put("access", access(context));
        o.put("connected", NotifListener.connected);
        o.put("held", NotifListener.size());
        o.put("items", NotifListener.snapshot(since, pkg, limit));
        return o;
    }

    /** هل صلاحية «الوصول للإشعارات» مفتوحة للتطبيق. */
    static boolean access(Context context) {
        try {
            String s = Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
            return s != null && s.contains(context.getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    /** قراءة ملف من التليفون: نص لو نص، وإلا base64. النتيجة بتتقفل بمفتاح إنست زي أي نتيجة. */
    static JSONObject fileRead(Context context, JSONObject p) throws Exception {
        String path = p == null ? "" : p.optString("path", "").trim();
        if (path.isEmpty()) {
            throw new Exception("مفيش مسار للملف");
        }
        File f = new File(path);
        if (!f.isAbsolute()) {
            throw new Exception("المسار لازم يكون كامل من الجذر");
        }
        String real = f.getCanonicalPath();
        if (real.startsWith("/data/") || real.startsWith("/system") || real.startsWith("/proc")
                || real.startsWith("/sys") || real.startsWith("/root")) {
            throw new Exception("المسار ده ممنوع");
        }
        if (!f.exists()) {
            throw new Exception("الملف مش موجود");
        }
        if (f.isDirectory()) {
            throw new Exception("ده فولدر مش ملف");
        }
        long max = p == null ? 524288L : p.optLong("max", 524288L);
        if (max <= 0L || max > 1572864L) {
            max = 1572864L;
        }
        long size = f.length();
        int want = (int) Math.min(size, max);
        byte[] buf = new byte[want];
        FileInputStream in = new FileInputStream(f);
        int off = 0;
        try {
            while (off < want) {
                int n = in.read(buf, off, want - off);
                if (n <= 0) {
                    break;
                }
                off += n;
            }
        } finally {
            in.close();
        }
        JSONObject o = new JSONObject();
        o.put("path", real);
        o.put("name", f.getName());
        o.put("size", size);
        o.put("read", off);
        o.put("truncated", size > off);
        if (looksText(buf, off)) {
            o.put("kind", "text");
            o.put("text", new String(buf, 0, off, "UTF-8"));
        } else {
            o.put("kind", "binary");
            o.put("b64", Base64.encodeToString(off == buf.length ? buf : Arrays.copyOf(buf, off), Base64.NO_WRAP));
        }
        return o;
    }

    private static boolean looksText(byte[] b, int n) {
        if (n == 0) {
            return true;
        }
        int probe = Math.min(n, 4096);
        int bad = 0;
        for (int i = 0; i < probe; i++) {
            int v = b[i] & 0xff;
            if (v == 0) {
                return false;
            }
            if (v < 9 || (v > 13 && v < 32)) {
                bad++;
            }
        }
        return bad * 100 <= probe;
    }
}
