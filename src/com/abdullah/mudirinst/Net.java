package com.abdullah.mudirinst;

import android.content.Context;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** قراءة وكتابة قاعدة البيانات باسم حساب الجهاز. */
final class Net {
    private Net() {
    }

    static String get(Context context, String path) throws Exception {
        return req(context, "GET", path, null, false);
    }

    static String put(Context context, String path, String body) throws Exception {
        return req(context, "PUT", path, body, false);
    }

    /** زي get، بس بيرجّع مفاتيح العقدة بس (shallow) عشان التنضيف ما ينزّلش محتوى. */
    static String getShallow(Context context, String path) throws Exception {
        Auth.load(context);
        String token = Auth.token(context);
        Auth.save(context);
        HttpURLConnection c = (HttpURLConnection) new URL(Cfg.db(context) + path + ".json?auth=" + token + "&shallow=true").openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(25000);
        int code = c.getResponseCode();
        String text = Auth.read(code >= 400 ? c.getErrorStream() : c.getInputStream());
        if (code >= 400) {
            throw new IOException("db " + code + " " + text);
        }
        return text;
    }

    static String patch(Context context, String path, String body) throws Exception {
        return req(context, "PATCH", path, body, false);
    }

    static void del(Context context, String path) throws Exception {
        req(context, "DELETE", path, null, false);
    }

    static HttpURLConnection stream(Context context, String path) throws Exception {
        HttpURLConnection c = connect(context, path);
        c.setReadTimeout(70000);
        c.setRequestProperty("Accept", "text/event-stream");
        return c;
    }

    private static HttpURLConnection connect(Context context, String path) throws Exception {
        Auth.load(context);
        String token = Auth.token(context);
        Auth.save(context);
        HttpURLConnection c = (HttpURLConnection) new URL(Cfg.db(context) + path + ".json?auth=" + token).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(25000);
        return c;
    }

    private static String req(Context context, String method, String path, String body, boolean retried) throws Exception {
        HttpURLConnection c = connect(context, path);
        c.setRequestMethod(method);
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            OutputStream out = c.getOutputStream();
            try {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            } finally {
                out.close();
            }
        }
        int code = c.getResponseCode();
        String text = Auth.read(code >= 400 ? c.getErrorStream() : c.getInputStream());
        if (code == 401 && !retried) {
            Auth.forget();
            return req(context, method, path, body, true);
        }
        if (code >= 400) {
            throw new IOException("db " + code + " " + text);
        }
        return text;
    }

    static InputStream open(Context context, String path) throws Exception {
        HttpURLConnection c = connect(context, path);
        return c.getInputStream();
    }
}
