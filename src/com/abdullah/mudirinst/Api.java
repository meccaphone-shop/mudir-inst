package com.abdullah.mudirinst;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.Iterator;
import org.json.JSONObject;

/** قناة الأوامر: أوامر موقّعة لكل جهاز على حدة. */
final class Api {
    private static Context app;

    private Api() {
    }

    static void init(Context context) {
        if (app == null && context != null) {
            app = context.getApplicationContext();
        }
    }

    static Context ctx() {
        return app;
    }

    static JSONObject tasks() throws Exception {
        return tasks(app);
    }

    static JSONObject tasks(Context context) throws Exception {
        String raw = Net.get(context, "/cmd/" + Auth.uid(context)).trim();
        JSONObject out = new JSONObject();
        if (raw.isEmpty() || "null".equals(raw)) {
            return out;
        }
        JSONObject all = new JSONObject(raw);
        Iterator<String> keys = all.keys();
        while (keys.hasNext()) {
            String id = keys.next();
            JSONObject verified = Cmd.verify(context, id, all.optJSONObject(id));
            if (verified != null) {
                out.put(id, verified);
            }
        }
        return out;
    }

    static JSONObject task(String id) throws Exception {
        return task(app, id);
    }

    static JSONObject task(Context context, String id) throws Exception {
        String raw = Net.get(context, "/cmd/" + Auth.uid(context) + "/" + id).trim();
        if (raw.isEmpty() || "null".equals(raw)) {
            return null;
        }
        return Cmd.verify(context, id, new JSONObject(raw));
    }

    static String status(Context context, String id) throws Exception {
        return Net.get(context, "/res/" + Auth.uid(context) + "/" + id + "/status").trim();
    }

    static HttpURLConnection stream() throws Exception {
        return Net.stream(app, "/cmd/" + Auth.uid(app));
    }

    static String read(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        in.close();
        return bos.toString("UTF-8");
    }
}
