package aoc.lib

import kotlin.math.abs
import kotlin.math.max

/**
 * 2D integer point. x grows to the right, y grows DOWN (like rows in the input),
 * so [Direction.UP] is (0, -1).
 */
data class Point(val x: Int, val y: Int) : Comparable<Point> {
    operator fun plus(o: Point) = Point(x + o.x, y + o.y)
    operator fun minus(o: Point) = Point(x - o.x, y - o.y)
    operator fun times(k: Int) = Point(x * k, y * k)
    operator fun unaryMinus() = Point(-x, -y)
    operator fun plus(d: Direction) = this + d.delta
    operator fun minus(d: Direction) = this - d.delta
    operator fun plus(d: Direction8) = this + d.delta

    fun move(d: Direction, steps: Int = 1) = this + d.delta * steps

    fun manhattan(o: Point = ORIGIN) = abs(x - o.x) + abs(y - o.y)
    fun chebyshev(o: Point = ORIGIN) = max(abs(x - o.x), abs(y - o.y))

    /** Up, right, down, left. */
    fun neighbors4(): List<Point> = Direction.entries.map { this + it.delta }
    /** All 8 surrounding points. */
    fun neighbors8(): List<Point> = Direction8.entries.map { this + it.delta }

    /** Rotations around the origin, with y pointing down (so "right" is clockwise on screen). */
    fun rotateRight() = Point(-y, x)
    fun rotateLeft() = Point(y, -x)

    /** Row-major order: top to bottom, then left to right. */
    override fun compareTo(other: Point): Int = compareValuesBy(this, other, { it.y }, { it.x })

    override fun toString() = "($x,$y)"

    companion object {
        val ORIGIN = Point(0, 0)
        fun parse(s: String): Point = s.ints().let { (a, b) -> Point(a, b) }
    }
}

infix fun Int.by(y: Int) = Point(this, y)

/** Long version for puzzles where coordinates overflow Int. */
data class LongPoint(val x: Long, val y: Long) {
    operator fun plus(o: LongPoint) = LongPoint(x + o.x, y + o.y)
    operator fun minus(o: LongPoint) = LongPoint(x - o.x, y - o.y)
    operator fun times(k: Long) = LongPoint(x * k, y * k)
    fun manhattan(o: LongPoint = LongPoint(0, 0)) = abs(x - o.x) + abs(y - o.y)
}

data class Point3(val x: Int, val y: Int, val z: Int) {
    operator fun plus(o: Point3) = Point3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Point3) = Point3(x - o.x, y - o.y, z - o.z)
    operator fun times(k: Int) = Point3(x * k, y * k, z * k)
    fun manhattan(o: Point3 = Point3(0, 0, 0)) = abs(x - o.x) + abs(y - o.y) + abs(z - o.z)

    /** The 6 face neighbors. */
    fun neighbors6(): List<Point3> = listOf(
        Point3(x + 1, y, z), Point3(x - 1, y, z), Point3(x, y + 1, z),
        Point3(x, y - 1, z), Point3(x, y, z + 1), Point3(x, y, z - 1),
    )

    /** All 26 surrounding points. */
    fun neighbors26(): List<Point3> = buildList {
        for (dx in -1..1) for (dy in -1..1) for (dz in -1..1)
            if (dx != 0 || dy != 0 || dz != 0) add(Point3(x + dx, y + dy, z + dz))
    }

    /** Squared euclidean distance, avoids floating point. */
    fun distSq(o: Point3): Long {
        val dx = (x - o.x).toLong(); val dy = (y - o.y).toLong(); val dz = (z - o.z).toLong()
        return dx * dx + dy * dy + dz * dz
    }

    companion object {
        fun parse(s: String): Point3 = s.ints().let { (a, b, c) -> Point3(a, b, c) }
    }
}

/** Bounding box of a set of points: (min corner, max corner), inclusive. */
fun Iterable<Point>.bounds(): Pair<Point, Point> =
    Point(minOf { it.x }, minOf { it.y }) to Point(maxOf { it.x }, maxOf { it.y })

/** Renders a set of points as a picture, handy for "read the letters" puzzles. */
fun Collection<Point>.render(on: Char = '#', off: Char = '.'): String {
    if (isEmpty()) return ""
    val set = toSet()
    val (min, max) = bounds()
    return (min.y..max.y).joinToString("\n") { y ->
        (min.x..max.x).joinToString("") { x -> if (Point(x, y) in set) "$on" else "$off" }
    }
}
