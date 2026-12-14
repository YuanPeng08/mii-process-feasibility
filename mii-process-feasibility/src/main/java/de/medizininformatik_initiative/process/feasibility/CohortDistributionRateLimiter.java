
package de.medizininformatik_initiative.process.feasibility;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class CohortDistributionRateLimiter {

    private final int maxRequests;
    private final Duration interval;

    private final Deque<Instant> requestTimestamps =
            new ArrayDeque<>();

    public CohortDistributionRateLimiter(
            int maxRequests,
            Duration interval) {

        if (maxRequests <= 0) {
            throw new IllegalArgumentException(
                    "maxRequests must be greater than zero");
        }

        if (interval == null
                || interval.isZero()
                || interval.isNegative()) {

            throw new IllegalArgumentException(
                    "Interval must be positive");
        }

        this.maxRequests = maxRequests;
        this.interval = interval;
    }

    public synchronized boolean countRequestAndCheckLimit() {

        Instant now = Instant.now();
        Instant cutoff = now.minus(interval);

        // Remove expired requests
        while (!requestTimestamps.isEmpty()
                && !requestTimestamps.peekFirst().isAfter(cutoff)) {

            requestTimestamps.removeFirst();
        }

        // Check the current request rate
        if (requestTimestamps.size() >= maxRequests) {
            return false;
        }

        // Register the accepted request
        requestTimestamps.addLast(now);

        return true;
    }
}
