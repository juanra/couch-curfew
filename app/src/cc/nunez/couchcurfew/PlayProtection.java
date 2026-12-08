package cc.nunez.couchcurfew;

import java.util.concurrent.atomic.AtomicBoolean;

/** Android-independent pieces of the Play Store guard. */
final class PlayProtection {
    static final String PACKAGE = "com.android.vending";
    static final String MARKER = "__COUCH_CURFEW_PLAY_EXIT__=";
    static final String COMMAND = "am force-stop com.android.vending; printf '\\n" + MARKER + "%s\\n' \"$?\"";
    static final long EVENT_TTL_MS = 5_000;
    private final AtomicBoolean pending = new AtomicBoolean();

    /** Event and now are both uptime milliseconds, not wall time or elapsed realtime. */
    static boolean isFresh(Long eventTime, long now) {
        return eventTime != null && eventTime > 0 && eventTime <= now && now - eventTime <= EVENT_TTL_MS;
    }

    static boolean shouldStop(String pkg, boolean kids, boolean freshEvent) {
        return freshEvent && kids && PACKAGE.equals(pkg);
    }

    boolean begin() { return pending.compareAndSet(false, true); }
    void end() { pending.set(false); }

    /** Legacy ADB shell does not report exit status; accept only a final, well-formed zero marker. */
    static boolean succeeded(String output) {
        if (output == null) return false;
        int start = output.lastIndexOf("\n" + MARKER);
        if (start < 0) return false;
        return output.substring(start).equals("\n" + MARKER + "0\n")
                || output.substring(start).equals("\n" + MARKER + "0\r\n");
    }
}
