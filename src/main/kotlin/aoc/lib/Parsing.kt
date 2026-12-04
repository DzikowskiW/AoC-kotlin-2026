package aoc.lib

private val intRegex = Regex("-?\\d+")
private val uintRegex = Regex("\\d+")

/** All integers in the string, including negatives: "x=-3, y=12" -> [-3, 12]. */
fun String.ints(): List<Int> = intRegex.findAll(this).map { it.value.toInt() }.toList()
fun String.longs(): List<Long> = intRegex.findAll(this).map { it.value.toLong() }.toList()

/** Like [ints] but treats '-' as a separator: "1-3" -> [1, 3]. Use for ranges. */
fun String.uints(): List<Int> = uintRegex.findAll(this).map { it.value.toInt() }.toList()
fun String.ulongs(): List<Long> = uintRegex.findAll(this).map { it.value.toLong() }.toList()

/** Each digit character as an Int: "1a23" -> [1, 2, 3]. */
fun String.digits(): List<Int> = filter(Char::isDigit).map(Char::digitToInt)

/** Words split on any whitespace, empty entries dropped. */
fun String.words(): List<String> = trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

/** Groups of lines separated by one or more blank lines. */
fun String.blocks(): List<List<String>> =
    trimEnd().split(Regex("\\r?\\n\\s*\\r?\\n")).filter { it.isNotBlank() }.map { it.lines() }

/** Splits a list of lines on blank lines. */
fun List<String>.splitOnBlank(): List<List<String>> =
    fold(mutableListOf(mutableListOf<String>())) { acc, line ->
        if (line.isBlank()) acc.add(mutableListOf()) else acc.last().add(line)
        acc
    }.filter { it.isNotEmpty() }

/** Destructures a regex match: `val (a, b) = line.match("""(\w+) -> (\d+)""")`. Throws if it doesn't match. */
fun String.match(regex: String): List<String> = match(Regex(regex))
fun String.match(regex: Regex): List<String> =
    regex.matchEntire(this)?.destructured?.toList()
        ?: error("'$this' does not match ${regex.pattern}")

fun String.matchOrNull(regex: Regex): List<String>? = regex.matchEntire(this)?.destructured?.toList()

/** Splits once into a pair: "a: b c".splitPair(": ") -> ("a", "b c"). */
fun String.splitPair(delimiter: String): Pair<String, String> {
    val i = indexOf(delimiter)
    require(i >= 0) { "'$delimiter' not found in '$this'" }
    return substring(0, i) to substring(i + delimiter.length)
}

/** Parses "abc" into a binary number where [one] is the 1 bit, e.g. "#..#".toBinary('#') == 9. */
fun String.toBinary(one: Char = '1'): Long = fold(0L) { acc, c -> acc * 2 + if (c == one) 1 else 0 }

/** Columns of a list of equal-length strings. */
fun List<String>.columns(): List<String> =
    if (isEmpty()) emptyList()
    else (0 until maxOf { it.length }).map { col -> String(CharArray(size) { row -> this[row].getOrElse(col) { ' ' } }) }
