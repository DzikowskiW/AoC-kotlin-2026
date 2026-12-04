package aoc.lib

/**
 * For "simulate a billion steps" puzzles. Steps [initial] with [next] until a state repeats,
 * then jumps ahead to compute the state after [steps] steps.
 */
fun <T> stateAfter(initial: T, steps: Long, next: (T) -> T): T {
    val seen = HashMap<T, Long>()
    val history = mutableListOf<T>()
    var state = initial
    var i = 0L
    while (i < steps) {
        val prev = seen.put(state, i)
        if (prev != null) {
            val cycle = i - prev
            return history[(prev + (steps - prev) % cycle).toInt()]
        }
        history += state
        state = next(state)
        i++
    }
    return state
}

/** Detects a cycle: returns (start index of the cycle, cycle length), or null if [maxSteps] pass first. */
fun <T> findCycle(initial: T, maxSteps: Int = 10_000_000, next: (T) -> T): Pair<Int, Int>? {
    val seen = HashMap<T, Int>()
    var state = initial
    for (i in 0 until maxSteps) {
        seen.put(state, i)?.let { return it to i - it }
        state = next(state)
    }
    return null
}
