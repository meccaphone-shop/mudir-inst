package com.abdullah.mudirinst;

import android.app.Application;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Crash.install(this);
        try {
            Api.init(this);
            SessLog.init(this);
            Dev.ensure(this);
            Pair.migrate(this);
            WatcherService.channels(this);
            if (Tasks.enabled(this) && Pair.linked(this)) {
                BootReceiver.arm(this);
            }
        } catch (Throwable e) {
            SessLog.add(this, "بدء التطبيق: " + e);
        }
    }
}
