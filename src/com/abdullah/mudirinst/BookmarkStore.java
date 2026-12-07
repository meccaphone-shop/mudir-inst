package com.abdullah.mudirinst;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class BookmarkStore {

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static class Bm {
        String title;
        long ts;
        String url;

        Bm() {
        }
    }

    BookmarkStore() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static List<Bm> list(Context context) {
        ArrayList arrayList = new ArrayList();
        try {
            JSONArray jSONArray = new JSONArray(prefs(context).getString("list", "[]"));
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                Bm bm = new Bm();
                bm.title = jSONObject.optString("title");
                bm.url = jSONObject.optString("url");
                bm.ts = jSONObject.optLong("ts");
                arrayList.add(bm);
            }
        } catch (Exception unused) {
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean has(Context context, String str) {
        Iterator<Bm> it = list(context).iterator();
        while (it.hasNext()) {
            if (it.next().url.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void add(Context context, String str, String str2) {
        List<Bm> list = list(context);
        Iterator<Bm> it = list.iterator();
        while (it.hasNext()) {
            if (it.next().url.equals(str2)) {
                return;
            }
        }
        Bm bm = new Bm();
        if (str == null || str.isEmpty()) {
            str = str2;
        }
        bm.title = str;
        bm.url = str2;
        bm.ts = System.currentTimeMillis();
        list.add(0, bm);
        while (list.size() > 100) {
            list.remove(list.size() - 1);
        }
        save(context, list);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void remove(Context context, String str) {
        List<Bm> list = list(context);
        ArrayList arrayList = new ArrayList();
        for (Bm bm : list) {
            if (!bm.url.equals(str)) {
                arrayList.add(bm);
            }
        }
        save(context, arrayList);
    }

    private static void save(Context context, List<Bm> list) {
        try {
            JSONArray jSONArray = new JSONArray();
            for (Bm bm : list) {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("title", bm.title);
                jSONObject.put("url", bm.url);
                jSONObject.put("ts", bm.ts);
                jSONArray.put(jSONObject);
            }
            prefs(context).edit().putString("list", jSONArray.toString()).apply();
        } catch (Exception unused) {
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("bm", 0);
    }
}
