package aoc.lib

import java.math.BigInteger
import kotlin.math.abs

tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) abs(a) else gcd(b, a % b)
fun gcd(a: Int, b: Int): Int = gcd(a.toLong(), b.toLong()).toInt()
fun lcm(a: Long, b: Long): Long = if (a == 0L || b == 0L) 0 else abs(a / gcd(a, b) * b)

fun Iterable<Long>.gcd(): Long = reduce(::gcd)
fun Iterable<Long>.lcm(): Long = reduce(::lcm)
@JvmName("lcmInt") fun Iterable<Int>.lcm(): Long = map(Int::toLong).lcm()

/** Always-non-negative modulo: (-1).mod(5) == 4. Kotlin's built-in `mod` does this too; `%` does not. */
infix fun Long.pmod(m: Long): Long = ((this % m) + m) % m
infix fun Int.pmod(m: Int): Int = ((this % m) + m) % m

/** base^exp mod m by squaring. */
fun powMod(base: Long, exp: Long, m: Long): Long {
    var result = 1L % m; var b = base pmod m; var e = exp
    while (e > 0) {
        if (e and 1L == 1L) result = mulMod(result, b, m)
        b = mulMod(b, b, m); e = e shr 1
    }
    return result
}

/** a*b mod m without overflow. */
fun mulMod(a: Long, b: Long, m: Long): Long {
    val hi = Math.multiplyHigh(a, b); val lo = a * b
    if ((hi == 0L && lo >= 0) || (hi == -1L && lo < 0)) return Math.floorMod(lo, m)
    return BigInteger.valueOf(a).multiply(BigInteger.valueOf(b)).mod(BigInteger.valueOf(m)).toLong()
}

fun Long.pow(exp: Int): Long { var r = 1L; repeat(exp) { r = Math.multiplyExact(r, this) }; return r }
fun Int.pow(exp: Int): Long = toLong().pow(exp)

/** Extended Euclid: returns (g, x, y) with a*x + b*y = g. */
fun extendedGcd(a: Long, b: Long): Triple<Long, Long, Long> {
    if (b == 0L) return Triple(a, 1, 0)
    val (g, x, y) = extendedGcd(b, a % b)
    return Triple(g, y, x - (a / b) * y)
}

fun modInverse(a: Long, m: Long): Long {
    val (g, x, _) = extendedGcd(a pmod m, m)
    require(g == 1L) { "$a has no inverse mod $m" }
    return x pmod m
}

/**
 * Chinese remainder theorem for pairs (remainder, modulus), moduli not necessarily coprime.
 * Returns (x, lcm) with x ≡ r_i (mod m_i), or null if there's no solution.
 */
fun crt(congruences: List<Pair<Long, Long>>): Pair<Long, Long>? =
    congruences.fold(0L to 1L) { (r1, m1), (r2, m2) ->
        val (g, p, _) = extendedGcd(m1, m2)
        if ((r2 - r1) % g != 0L) return null
        val l = m1 / g * m2
        val k = BigInteger.valueOf((r2 - r1) / g).multiply(BigInteger.valueOf(p))
            .mod(BigInteger.valueOf(m2 / g)).toLong()
        ((r1 + m1 * k) pmod l) to l
    }

/** Area of a simple polygon from its vertices in order (shoelace formula). */
fun shoelaceArea(vertices: List<Point>): Long =
    abs(vertices.indices.sumOf { i ->
        val a = vertices[i]; val b = vertices[(i + 1) % vertices.size]
        a.x.toLong() * b.y - b.x.toLong() * a.y
    }) / 2

/**
 * Number of lattice points enclosed by a lattice polygon including its border,
 * given its vertices (Pick's theorem + shoelace). The "dig a lagoon" formula.
 */
fun latticePointsInside(vertices: List<Point>, includeBoundary: Boolean = true): Long {
    val area = shoelaceArea(vertices)
    val boundary = vertices.indices.sumOf { i -> gcd(vertices[i] - vertices[(i + 1) % vertices.size]).toLong() }
    val interior = area - boundary / 2 + 1
    return if (includeBoundary) interior + boundary else interior
}

private fun gcd(p: Point) = gcd(abs(p.x), abs(p.y))

/** Integer square root, floor(sqrt(n)). */
fun isqrt(n: Long): Long {
    var r = kotlin.math.sqrt(n.toDouble()).toLong()
    while (r * r > n) r--
    while ((r + 1) * (r + 1) <= n) r++
    return r
}

/** Number of decimal digits: 0 -> 1, 1234 -> 4. */
fun Long.digitCount(): Int = if (this == 0L) 1 else abs(this).toString().length

/** Concatenate numbers: 12 concat 345 = 12345. */
infix fun Long.concat(other: Long): Long = "$this$other".toLong()

/**
 * Smallest x in [lo, hi] for which [pred] is true, assuming pred is false...false,true...true.
 * Returns hi + 1 if pred is never true.
 */
fun binarySearchFirst(lo: Long, hi: Long, pred: (Long) -> Boolean): Long {
    var l = lo; var h = hi + 1
    while (l < h) { val mid = l + (h - l) / 2; if (pred(mid)) h = mid else l = mid + 1 }
    return l
}

/** Solves the 2x2 linear system a1*x + b1*y = c1, a2*x + b2*y = c2 in integers; null if no unique integer solution. */
fun solveLinear2(a1: Long, b1: Long, c1: Long, a2: Long, b2: Long, c2: Long): Pair<Long, Long>? {
    val det = a1 * b2 - a2 * b1
    if (det == 0L) return null
    val xn = c1 * b2 - c2 * b1; val yn = a1 * c2 - a2 * c1
    if (xn % det != 0L || yn % det != 0L) return null
    return xn / det to yn / det
}
