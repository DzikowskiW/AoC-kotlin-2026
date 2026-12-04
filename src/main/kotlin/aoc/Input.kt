package aoc

import aoc.lib.Grid
import aoc.lib.blocks
import aoc.lib.ints
import aoc.lib.longs
import aoc.lib.toCharGrid
import java.io.File

/**
 * A puzzle input. Raw [text] plus the views you reach for most often.
 * Everything is lazy, so unused views cost nothing.
 */
class Input(rawText: String) {
    /** The text with the trailing newline removed (leading whitespace is kept, it can matter). */
    val text: String = rawText.trimEnd('\n', '\r')

    val lines: List<String> by lazy { if (text.isEmpty()) emptyList() else text.lines() }

    /** Groups of lines separated by blank lines. */
    val blocks: List<List<String>> by lazy { text.blocks() }

    /** Every integer in the whole input (handles negatives). */
    val ints: List<Int> by lazy { text.ints() }
    val longs: List<Long> by lazy { text.longs() }

    /** Integers per line, e.g. "1 2 3\n4 5" -> [[1,2,3],[4,5]]. */
    val intLines: List<List<Int>> by lazy { lines.map { it.ints() } }
    val longLines: List<List<Long>> by lazy { lines.map { it.longs() } }

    /** The input as a character grid. */
    val grid: Grid<Char> by lazy { lines.toCharGrid() }

    override fun toString(): String = text

    companion object {
        val inputDir: File = File(System.getProperty("aoc.inputs", "inputs"))

        fun file(day: Int, suffix: String = ""): File =
            File(inputDir, "day%02d%s.txt".format(day, suffix))

        /** Your personal input, `inputs/dayNN.txt`. */
        fun real(day: Int): Input = read(file(day))

        /**
         * An example input. `example(5)` reads `inputs/day05_example.txt`,
         * `example(5, 2)` reads `inputs/day05_example2.txt` for puzzles with a second example.
         */
        fun example(day: Int, n: Int = 1): Input =
            read(file(day, if (n == 1) "_example" else "_example$n"))

        private fun read(f: File): Input {
            check(f.isFile) { "Missing input file ${f.path}. Run ./gradlew newDay -Pday=N and paste your input into it" }
            return Input(f.readText())
        }
    }
}

/** Shorthand for inline examples in tests: `input("""...""")`. Trims the common indent. */
fun input(text: String): Input = Input(text.trimIndent())
