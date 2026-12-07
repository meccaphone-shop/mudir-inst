package com.abdullah.mudirinst;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class SessLog {
    private static final int MAX = 120;
    private static Context app;

    SessLog() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void init(Context context) {
        synchronized (SessLog.class) {
            if (context != null) {
                if (app == null) {
                    app = context.getApplicationContext();
                }
            }
        }
    }

    private static File f() {
        return new File(app.getFilesDir(), "sessions.log");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void add(Context context, String str) {
        init(context);
        add(str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void add(String str) {
        synchronized (SessLog.class) {
            if (app == null || str == null) {
                return;
            }
            try {
                if (str.length() > 140) {
                    str = str.substring(0, 140);
                }
                List<String> readAll = readAll();
                readAll.add(new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + "  " + str);
                while (readAll.size() > MAX) {
                    readAll.remove(0);
                }
                StringBuilder sb = new StringBuilder();
                Iterator<String> it = readAll.iterator();
                while (it.hasNext()) {
                    sb.append(it.next());
                    sb.append('\n');
                }
                FileOutputStream fileOutputStream = new FileOutputStream(f());
                fileOutputStream.write(sb.toString().getBytes("UTF-8"));
                fileOutputStream.close();
            } catch (Exception unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized List<String> read(Context context) {
        List<String> readAll;
        synchronized (SessLog.class) {
            init(context);
            readAll = readAll();
        }
        return readAll;
    }

    private static List<String> readAll() {
        ArrayList arrayList = new ArrayList();
        if (app == null) {
            return arrayList;
        }
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(f()), "UTF-8"));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    break;
                }
                if (!readLine.trim().isEmpty()) {
                    arrayList.add(readLine);
                }
            }
            bufferedReader.close();
        } catch (Exception unused) {
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void clear(Context context) {
        synchronized (SessLog.class) {
            init(context);
            try {
                f().delete();
            } catch (Exception unused) {
            }
        }
    }
}
