package aoc.lib

import kotlin.math.max
import kotlin.math.min

/** Number of values in the range (0 when empty). */
val LongRange.size: Long get() = if (isEmpty()) 0 else last - first + 1
val IntRange.size: Int get() = if (isEmpty()) 0 else last - first + 1

infix fun LongRange.overlaps(o: LongRange) = first <= o.last && o.first <= last
infix fun IntRange.overlaps(o: IntRange) = first <= o.last && o.first <= last
operator fun LongRange.contains(o: LongRange) = o.first >= first && o.last <= last
operator fun IntRange.contains(o: IntRange) = o.first >= first && o.last <= last

/** Intersection; empty range when they don't overlap. */
infix fun LongRange.intersect(o: LongRange): LongRange = max(first, o.first)..min(last, o.last)
infix fun IntRange.intersect(o: IntRange): IntRange = max(first, o.first)..min(last, o.last)

/** This range minus [o], as 0, 1 or 2 pieces. */
operator fun LongRange.minus(o: LongRange): List<LongRange> {
    if (!(this overlaps o)) return listOf(this)
    return listOfNotNull(
        (first..o.first - 1).takeIf { !it.isEmpty() },
        (o.last + 1..last).takeIf { !it.isEmpty() },
    )
}

/** Merges overlapping or touching ranges into a sorted, disjoint list. */
fun Iterable<LongRange>.merge(): List<LongRange> {
    val sorted = filter { !it.isEmpty() }.sortedBy { it.first }
    val out = mutableListOf<LongRange>()
    for (r in sorted) {
        val last = out.lastOrNull()
        if (last != null && r.first <= last.last + 1) out[out.lastIndex] = last.first..max(last.last, r.last)
        else out += r
    }
    return out
}

@JvmName("mergeInt") fun Iterable<IntRange>.merge(): List<IntRange> =
    map { it.first.toLong()..it.last.toLong() }.merge().map { it.first.toInt()..it.last.toInt() }

/** "3-7" -> 3..7 */
fun String.toLongRange(): LongRange = ulongs().let { (a, b) -> a..b }
fun String.toIntRange(): IntRange = uints().let { (a, b) -> a..b }

/** A range that works in either direction: 5 towards 2 == [5,4,3,2]. */
infix fun Int.towards(to: Int): IntProgression = if (to >= this) this..to else this downTo to
