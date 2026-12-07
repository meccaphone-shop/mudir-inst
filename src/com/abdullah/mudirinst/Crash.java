package com.abdullah.mudirinst;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

/** يحفظ آخر خطأ على الهاتف عشان يظهر في الشاشة الرئيسية. */
final class Crash {
    private static final String FILE = "crash.txt";

    private Crash() {
    }

    static void install(final Context context) {
        try {
            final Context app = context.getApplicationContext();
            final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread thread, Throwable error) {
                    try {
                        StringWriter sw = new StringWriter();
                        error.printStackTrace(new PrintWriter(sw));
                        String text = thread.getName() + "  SDK " + android.os.Build.VERSION.SDK_INT + "\n" + sw.toString();
                        if (text.length() > 4000) {
                            text = text.substring(0, 4000);
                        }
                        FileOutputStream out = new FileOutputStream(new File(app.getFilesDir(), FILE));
                        out.write(text.getBytes("UTF-8"));
                        out.close();
                    } catch (Throwable ignored) {
                    }
                    if (prev != null) {
                        prev.uncaughtException(thread, error);
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    static String text(Context context) {
        try {
            File file = new File(context.getFilesDir(), FILE);
            if (!file.exists()) {
                return "";
            }
            FileInputStream in = new FileInputStream(file);
            byte[] buffer = new byte[(int) file.length()];
            int read = in.read(buffer);
            in.close();
            if (read <= 0) {
                return "";
            }
            String text = new String(buffer, 0, read, "UTF-8");
            if (text.length() > 900) {
                text = text.substring(0, 900);
            }
            return text;
        } catch (Throwable ignored) {
            return "";
        }
    }

    static void clear(Context context) {
        try {
            new File(context.getFilesDir(), FILE).delete();
        } catch (Throwable ignored) {
        }
    }
}
