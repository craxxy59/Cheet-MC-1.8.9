package com.cheetmc.util;

import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtil {

    private RandomUtil() {
    }

    public static int nextInt(int minInclusive, int maxInclusive) {
        if (minInclusive >= maxInclusive) {
            return minInclusive;
        }
        return ThreadLocalRandom.current().nextInt(minInclusive, maxInclusive + 1);
    }

    public static long nextLong(long minInclusive, long maxInclusive) {
        if (minInclusive >= maxInclusive) {
            return minInclusive;
        }
        return ThreadLocalRandom.current().nextLong(minInclusive, maxInclusive + 1);
    }

    public static float nextFloat(float minInclusive, float maxInclusive) {
        if (minInclusive >= maxInclusive) {
            return minInclusive;
        }
        return minInclusive + ThreadLocalRandom.current().nextFloat() * (maxInclusive - minInclusive);
    }

    public static double nextDouble(double minInclusive, double maxInclusive) {
        if (minInclusive >= maxInclusive) {
            return minInclusive;
        }
        return minInclusive + ThreadLocalRandom.current().nextDouble() * (maxInclusive - minInclusive);
    }
}
