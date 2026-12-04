package aoc.lib

/**
 * Memoization helpers.
 *
 * Recursive memo (the common AoC case):
 *
 *     val count = memoize<Pair<Int, Int>, Long> { (i, j) ->
 *         if (i == 0) 1 else this(i - 1 to j) + this(i to j - 1)   // `this` is the memoized function
 *     }
 *     count(10 to 10)
 *
 * Keys must have proper equals/hashCode: use data classes, Pairs, Triples or Lists (not arrays).
 */
class Memo<K, V>(private val fn: Memo<K, V>.(K) -> V) {
    val cache = HashMap<K, V>()
    operator fun invoke(key: K): V {
        cache[key]?.let { return it }
        // Not getOrPut: the recursive call may modify the map while we compute.
        val v = fn(key)
        cache[key] = v
        return v
    }
    fun clear() = cache.clear()
}

fun <K, V> memoize(fn: Memo<K, V>.(K) -> V) = Memo(fn)

/** Memoizes a plain (non-recursive) function. */
fun <K, V> ((K) -> V).memoized(): (K) -> V {
    val cache = HashMap<K, V>()
    return { k -> cache[k] ?: this(k).also { cache[k] = it } }
}
