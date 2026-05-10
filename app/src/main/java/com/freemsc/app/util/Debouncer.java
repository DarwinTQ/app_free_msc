package com.freemsc.app.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.atomic.AtomicLong;

public class Debouncer {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final AtomicLong lastCall = new AtomicLong(0);
    private final long delayMs;

    public Debouncer(long delayMs) {
        this.delayMs = delayMs;
    }

    public void debounce(Runnable runnable) {
        long callId = System.nanoTime();
        lastCall.set(callId);

        handler.postDelayed(() -> {
            if (lastCall.get() == callId) {
                runnable.run();
            }
        }, delayMs);
    }

    public void cancel() {
        handler.removeCallbacksAndMessages(null);
    }
}
