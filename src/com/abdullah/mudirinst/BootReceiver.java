package com.abdullah.mudirinst;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class BootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (Tasks.enabled(context)) {
            try {
                WatcherService.start(context);
            } catch (Exception unused) {
            }
        }
    }
}
