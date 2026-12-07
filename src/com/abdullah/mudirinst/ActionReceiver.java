package com.abdullah.mudirinst;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/* loaded from: classes.dex */
public class ActionReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        final String stringExtra = intent.getStringExtra("id");
        final boolean equals = "approve".equals(intent.getAction());
        final BroadcastReceiver.PendingResult goAsync = goAsync();
        final Context applicationContext = context.getApplicationContext();
        ((NotificationManager) context.getSystemService("notification")).cancel(stringExtra.hashCode());
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.ActionReceiver$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ActionReceiver.lambda$onReceive$1(applicationContext, stringExtra, equals, goAsync);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$onReceive$1(final Context context, String str, boolean z, BroadcastReceiver.PendingResult pendingResult) {
        try {
            final String decide = Tasks.decide(context, str, z);
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.abdullah.mudirinst.ActionReceiver$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    Toast.makeText(context, decide, 1).show();
                }
            });
        } finally {
            pendingResult.finish();
        }
    }
}
