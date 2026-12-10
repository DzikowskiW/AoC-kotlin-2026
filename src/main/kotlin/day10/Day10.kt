package day10

import aoc.*
import aoc.lib.*
import aoc.lib.Direction.*


object Day10 : Day(10) {

    fun findPath(grid: Grid<Char>):Long {
        //pos of @, S
        val (starts, ends) = grid.findAll('@') to grid.findAll('S')
        //distance to S taking # as walls
        val res = starts.map { start ->
            dijkstra(start, isGoal = { it in ends }) { p ->
                grid.neighbors4(p).filter { grid[it] != '#' }.map { it to 1L }
            }.endDistance ?: error("no path")
        }.sum()
        println(res)
        return res
    }

    override fun part1(input: Input): Any? {
        val grids = input.text.split("\n\n").map { line -> Input(line).grid }
        println(grids.size)
        val res = grids.map { g-> findPath(g)}.reduce { acc, n -> acc*n }
        return res
    }

    override fun part2(input: Input): Any? {
        TODO()
    }
}

fun main() = Day10.run(example = false, part = null)
