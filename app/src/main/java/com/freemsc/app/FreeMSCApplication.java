package com.freemsc.app;

import android.app.Application;
import android.util.Log;

import com.bumptech.glide.request.target.ViewTarget;

public class FreeMSCApplication extends Application {

    private static FreeMSCApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        try {
            ViewTarget.setTagId(R.id.glide_tag);
        } catch (Exception e) {
            Log.e("FreeMSC", "Error setting Glide tag ID", e);
        }

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.e("FreeMSC_CRASH", "App crashed on thread: " + thread.getName(), throwable);
        });
    }

    public static FreeMSCApplication getInstance() {
        return instance;
    }
}
