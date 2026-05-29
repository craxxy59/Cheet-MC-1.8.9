package com.cheetmc.util;

public class Timer {

    private long lastMs;

    public Timer() {
        reset();
    }

    public void reset() {
        lastMs = System.currentTimeMillis();
    }

    public boolean hasElapsed(long ms) {
        return System.currentTimeMillis() - lastMs >= ms;
    }

    public long getElapsed() {
        return System.currentTimeMillis() - lastMs;
    }
}
