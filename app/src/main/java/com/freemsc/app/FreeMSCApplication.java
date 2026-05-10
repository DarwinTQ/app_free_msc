package com.freemsc.app;

import android.app.Application;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.ViewTarget;

public class FreeMSCApplication extends Application {

    private static FreeMSCApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        ViewTarget.setTagId(R.id.glide_tag);

        if (BuildConfig.DEBUG) {
            android.os.StrictMode.setThreadPolicy(
                    new android.os.StrictMode.ThreadPolicy.Builder()
                            .detectAll()
                            .penaltyLog()
                            .build()
            );
        }
    }

    public static FreeMSCApplication getInstance() {
        return instance;
    }
}
