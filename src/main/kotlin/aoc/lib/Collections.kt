package aoc.lib

fun Iterable<Int>.product(): Long = fold(1L) { a, b -> a * b }
@JvmName("productLong") fun Iterable<Long>.product(): Long = fold(1L) { a, b -> a * b }

/** Transposes a list of equal-length rows. */
fun <T> List<List<T>>.transpose(): List<List<T>> =
    if (isEmpty()) emptyList() else first().indices.map { c -> map { it[c] } }

/** Every unordered pair (i < j). */
fun <T> List<T>.pairs(): Sequence<Pair<T, T>> = sequence {
    for (i in indices) for (j in i + 1 until size) yield(this@pairs[i] to this@pairs[j])
}

/** All k-element combinations, in index order. */
fun <T> List<T>.combinations(k: Int): Sequence<List<T>> = sequence {
    if (k > size) return@sequence
    val idx = IntArray(k) { it }
    while (true) {
        yield(idx.map { this@combinations[it] })
        var i = k - 1
        while (i >= 0 && idx[i] == size - k + i) i--
        if (i < 0) break
        idx[i]++
        for (j in i + 1 until k) idx[j] = idx[j - 1] + 1
    }
}

/** All permutations (Heap's-style recursion, fine for the small lists AoC uses). */
fun <T> List<T>.permutations(): Sequence<List<T>> = sequence {
    if (size <= 1) { yield(this@permutations); return@sequence }
    for (i in indices) {
        val rest = take(i) + drop(i + 1)
        for (p in rest.permutations()) yield(listOf(this@permutations[i]) + p)
    }
}

/** Cartesian product of several lists. */
fun <T> List<List<T>>.cartesianProduct(): Sequence<List<T>> =
    fold(sequenceOf(emptyList())) { acc, list -> acc.flatMap { prefix -> list.asSequence().map { prefix + it } } }

/** Every subset (2^n of them). */
fun <T> List<T>.powerSet(): Sequence<List<T>> =
    (0L until (1L shl size)).asSequence().map { mask -> filterIndexed { i, _ -> mask shr i and 1L == 1L } }

/** Splits a list into chunks wherever [predicate] matches (the matching element is dropped). */
fun <T> List<T>.splitWhen(predicate: (T) -> Boolean): List<List<T>> =
    fold(mutableListOf(mutableListOf<T>())) { acc, x -> if (predicate(x)) acc.add(mutableListOf()) else acc.last().add(x); acc }

/** Occurrence counts as Long. */
fun <T> Iterable<T>.counts(): Map<T, Long> = groupingBy { it }.eachCount().mapValues { it.value.toLong() }

/** Rotates left by [n]: [1,2,3].rotate(1) == [2,3,1]. */
fun <T> List<T>.rotate(n: Int): List<T> = if (isEmpty()) this else (n pmod size).let { drop(it) + take(it) }

/** Index of every element equal to [value]. */
fun <T> List<T>.indicesOf(value: T): List<Int> = indices.filter { this[it] == value }

/** Removes the element at [index] without mutating. */
fun <T> List<T>.without(index: Int): List<T> = take(index) + drop(index + 1)

/** Adds [delta] to a counter map entry. */
fun <K> MutableMap<K, Long>.add(key: K, delta: Long) { merge(key, delta, Long::plus) }

/** minOf / maxOf in one pass, as an IntRange. */
fun Iterable<Int>.range(): IntRange = minOf { it }..maxOf { it }
