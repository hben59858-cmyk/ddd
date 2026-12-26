package dev.mome.nativeapp.ads

/** Pure mid-roll timing logic. It has no SDK or player dependency. */
class MidrollScheduler(durationMs: Long, intervalMs: Long = 8 * 60_000L) {
    private val pending = if (intervalMs <= 0) mutableListOf() else
        generateSequence(intervalMs) { it + intervalMs }
            .takeWhile { it < durationMs - 60_000L }.toMutableList()

    /** True once when playback passes one or more slots; skipped slots are not queued. */
    fun isDue(positionMs: Long): Boolean = pending.removeAll { it <= positionMs }
}
