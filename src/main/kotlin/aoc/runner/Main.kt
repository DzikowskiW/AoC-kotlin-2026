package aoc.runner

import aoc.Day
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Usage (normally through Gradle):
 *   ./gradlew run -Pday=5            run day 5 on the real input
 *   ./gradlew run -Pday=5 -Pexample  run day 5 on the example input
 *   ./gradlew run -Pday=5 -Ppart=1   run only part 1 (combine with -Pexample)
 *   ./gradlew run -Pall              run every day that exists
 *   ./gradlew run                    run today's puzzle in December
 */
fun main(args: Array<String>) {
    val example = "--example" in args
    val part = args.firstOrNull { it.startsWith("--part=") }?.substringAfter("=")?.toInt()
    val rest = args.filter { !it.startsWith("--") }
    when (val arg = rest.firstOrNull()) {
        "all" -> {
            val days = (1..25).mapNotNull { findDay(it) }
            if (days.isEmpty()) println("No days found yet. Create one with ./gradlew newDay -Pday=1")
            days.forEach { it.run(example, part); println() }
        }
        null -> {
            val now = ZonedDateTime.now(ZoneId.of("America/New_York"))
            if (now.monthValue != 12) {
                println("Pass a day: ./gradlew run -Pday=N (or -Pall)")
                return
            }
            runDay(now.dayOfMonth, example, part)
        }
        else -> runDay(arg.toInt(), example, part)
    }
}

private fun runDay(day: Int, example: Boolean, part: Int?) {
    val solution = findDay(day)
        ?: return println("Day $day not found. Create it with ./gradlew newDay -Pday=$day")
    solution.run(example, part)
}

/** Finds the `object dayNN.DayNN` by reflection, so there is no registry to keep in sync. */
fun findDay(day: Int): Day? {
    val name = "day%02d.Day%02d".format(day, day)
    return try {
        Class.forName(name).getField("INSTANCE").get(null) as? Day // Kotlin objects expose INSTANCE; avoids kotlin-reflect
    } catch (_: ReflectiveOperationException) {
        null
    }
}
