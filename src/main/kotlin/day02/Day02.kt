package day02

import aoc.*
import aoc.lib.*

// https://adventofcode.com/2026/day/2
object Day02 : Day(2) {

    override fun part1(input: Input): Any? {
        val prog = input.text.trim()
        val path = "roygbv"

        val n = path.length
        val dist = Array(n) { from -> IntArray(n) { to -> (to - from + n - 1) % n + 1 } }
        fun distance(a: Char, b: Char): Int = dist[path.indexOf(a)][path.indexOf(b)]


        val total = ("r$prog").zipWithNext().sumOf { (a, b) ->
            val d = distance(a, b)
            println("$a -> $b = $d")
            d
        }
        return total
    }

    override fun part2(input: Input): Any? {
        val prog = input.text.trim()
        val path = "roygbv"
        val order = "rvbgyo"

        val sorted = prog.toList().sortedBy { order.indexOf(it) }.joinToString("")

        val n = path.length
        val dist = Array(n) { from -> IntArray(n) { to -> (to - from + n - 1) % n + 1 } }
        fun distance(a: Char, b: Char): Int = dist[path.indexOf(a)][path.indexOf(b)]

        println(sorted)
        val total = ("r$sorted").zipWithNext().sumOf { (a, b) ->
            val d = distance(a, b)
//            println("$a -> $b = $d")
            d
        }
        return total
    }
}


fun main() = Day02.run(example = false, part = 2)
