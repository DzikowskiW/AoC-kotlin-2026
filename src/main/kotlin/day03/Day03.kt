package day03

import aoc.*
import aoc.lib.*

object Day03 : Day(3) {

    override fun part1(input: Input):Int {
        val gr = input.grid

        val ps = gr.findAll('#')
            .groupBy({ it.y }, { it.x })
            .mapValues { (_, xs) -> xs.pairs().toList() }

        val squares = ps.entries.sumOf { (line, pairs) ->
            pairs.count { (a, b) ->
                val d = b - a
                gr.getOrNull(Point(a, line + d)) == '#' &&
                        gr.getOrNull(Point(b, line + d)) == '#'
            }
        }

        return squares
    }

    override fun part2(input: Input): Int {
        val gr = input.grid
        val points = gr.findAll('#')
        val size = maxOf(gr.width, gr.height)

        var squares = 0
        for (p in points)
            for (dx in 1..size)
                for (dy in 0..size - dx) {
                    val v = Point(dx, dy)
                    val r = Point(-dy, dx)
                    if (gr.getOrNull(p + v) == '#' &&
                        gr.getOrNull(p + r) == '#' &&
                        gr.getOrNull(p + v + r) == '#'
                        )
                    {
                        squares++
                    }
                }

        return squares
    }
}

fun main() = Day03.run(example = false, part = 2)
