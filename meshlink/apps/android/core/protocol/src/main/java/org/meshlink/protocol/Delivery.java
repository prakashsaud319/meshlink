package org.meshlink.protocol;

/** Deliberately no relay/read states until those protocols exist. */
public final class Delivery {
    public enum State { QUEUED, TRANSFERRING, RETRY_SCHEDULED, DESTINATION_DELIVERED, EXPIRED, CANCELLED }
    public static boolean terminal(State s) { return s==State.DESTINATION_DELIVERED || s==State.EXPIRED || s==State.CANCELLED; }
    public static State recover(State s, long expiresAt, long now) {
        if(terminal(s)) return s;
        if(now>=expiresAt) return State.EXPIRED;
        return s==State.TRANSFERRING ? State.RETRY_SCHEDULED : s;
    }
    public static State receipt(State s, boolean expectedPeer, long expiresAt, long now) {
        if(!expectedPeer || s==State.CANCELLED || s==State.EXPIRED || now>=expiresAt) return recover(s,expiresAt,now);
        return State.DESTINATION_DELIVERED;
    }
    public static long retryDelay(int attempts, double jitter) {
        return Math.min(300_000L, 2_000L * (1L << Math.min(8,Math.max(0,attempts)))) + (long)(Math.max(0,Math.min(1,jitter))*1000);
    }
}
