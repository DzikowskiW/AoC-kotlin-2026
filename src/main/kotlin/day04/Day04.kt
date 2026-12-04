package day04

import aoc.*

object Day04 : Day(4) {

    private fun isSeqValid(line: String, size: Int): Boolean {
        val slots = CharArray(size) { '?' }
        for ((i, c) in line.withIndex()) {
            if (c == '?') continue
            when (slots[i % size]) {
                '?' -> slots[i % size] = c
                c -> continue
                else -> return false
            }
        }
        return true
    }

    private fun minPrintCost(line: String) = (1..line.length).firstOrNull { isSeqValid(line, it) } ?: 0


    override fun part1(input: Input): Any? {
        return input.lines.sumOf { minPrintCost(it) }
    }

    override fun part2(input: Input): Any? {
        return minPrintCost(input.lines.joinToString(""))
    }
}

fun main() = Day04.run(example = true, part = 1)
