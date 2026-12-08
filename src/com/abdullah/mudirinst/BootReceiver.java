package com.abdullah.mudirinst;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** إعادة تشغيل الاستماع بعد إعادة التشغيل، ومعاه منبه كل ربع ساعة لو النظام قتل الخدمة. */
public class BootReceiver extends BroadcastReceiver {
    static final String WAKE = "com.abdullah.mudirinst.WAKE";
    static final long PERIOD = 900000L;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Tasks.enabled(context) && Pair.linked(context)) {
            try {
                WatcherService.start(context);
            } catch (Exception unused) {
            }
            arm(context);
        }
    }

    /** منبه غير دقيق كل ربع ساعة: بيرجّع الخدمة لو اتقتلت في الخلفية. */
    static void arm(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) {
                return;
            }
            Intent i = new Intent(context, BootReceiver.class);
            i.setAction(WAKE);
            PendingIntent pi = PendingIntent.getBroadcast(context, 7, i, 134217728);
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + PERIOD, PERIOD, pi);
        } catch (Throwable ignored) {
        }
    }
}
