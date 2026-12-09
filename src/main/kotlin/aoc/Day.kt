package aoc

import kotlin.time.measureTimedValue

/**
 * Base for every solution. A day is an `object DayNN : Day(NN)` in package `dayNN`.
 * Return anything from the parts: Int, Long, String... it is printed with toString().
 */
abstract class Day(val day: Int, val title: String = "") {
    abstract fun part1(input: Input): Any?
    abstract fun part2(input: Input): Any?

    /**
     * Run on the real input (or the example) and print answers with timings.
     * [part] = 1 or 2 runs only that part; null runs both.
     */
    fun run(example: Boolean = false, part: Int? = null) {
        require(part == null || part in 1..2) { "part must be 1, 2 or null, got $part" }
        val label = if (title.isNotBlank()) "Day $day: $title" else "Day $day"
        println("== $label${if (example) " (example)" else ""} ==")
        val input = try {
            if (example) Input.example(day) else Input.real(day)
        } catch (e: IllegalStateException) {
            println("  ${e.message}")
            return
        }
        if (input.text.isEmpty()) {
            println("  Input file is empty. Paste your input into ${Input.file(day, if (example) "_example" else "").path}")
            return
        }
        if (part == null || part == 1) runPart(1) { part1(input) }
        if (part == null || part == 2) runPart(2) { part2(input) }
    }

    private fun runPart(part: Int, block: () -> Any?) {
        try {
            val (value, time) = measureTimedValue(block)
            println("  Part $part: ${value ?: "(null)"}   [$time]")
        } catch (e: NotImplementedError) {
            println("  Part $part: not implemented yet")
        } catch (e: Throwable) {
            println("  Part $part: FAILED")
            e.printStackTrace(System.out)
        }
    }
}
