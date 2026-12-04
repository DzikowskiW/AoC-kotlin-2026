package day01

import aoc.*
import aoc.lib.*

object Day01 : Day(1) {

    override fun part1(input: Input): Any? {
        val lines = input.longs
        val counts = lines.groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }
            .take(3)
            .fold(1L) { acc, entry -> acc * entry.key }

        return counts
    }

    override fun part2(input: Input): Any? {
        val lines = input.longs
        val counts = lines.groupingBy { it }.eachCount().entries
            .sortedBy { it.value }
            .take(3)
            .fold(1L) { acc, entry -> acc * entry.key }

        return counts
    }
}

fun main() = Day01.run(example = false)
