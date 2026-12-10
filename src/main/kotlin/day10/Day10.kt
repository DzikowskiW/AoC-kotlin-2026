package day10

import aoc.*
import aoc.lib.*
import aoc.lib.Direction.*


object Day10 : Day(10) {

    fun findPath(grid: Grid<Char>):Long {
        val (starts, ends) = grid.findAll('@') to grid.findAll('S')
        val res = starts.map { start ->
            dijkstra(start, isGoal = { it in ends }) { p ->
                grid.neighbors4(p).filter { grid[it] != '#' }.map { it to 1L }
            }.endDistance ?: error("no path")
        }.sum()
        println(res)
        return res
    }

    fun broadcastPath(grid: Grid<Char>): Long {
        val (starts, ends) = grid.findAll('@') to grid.findAll('S')
        val pathsToEnd = bfs<Point>(ends) { p -> grid.neighbors4(p).filter{ grid[it] != '#'} }
        val (res, _) = aStar(
            starts,
            { ps -> ps.all { it in ends } },
            { ps -> ps.maxOf { pathsToEnd.getValue(it) }.toLong() },
        ) { ps ->
            Direction.entries
                .map { d -> ps.map { p -> if (grid[p + d] != '#') p + d else p } }
                .filter { it != ps }
                .map { it to 1L }
        } ?: error("no path")
        println(res)
        return res
    }

    override fun part1(input: Input): Any? {
        val grids = input.text.split("\n\n").map { line -> Input(line).grid }
        val res = grids.map { g-> findPath(g)}.reduce { acc, n -> acc*n }
        return res
    }

    override fun part2(input: Input): Any? {
        val grids = input.text.split("\n\n").map { line -> Input(line).grid }
        val res = grids.map { g-> broadcastPath(g)}.reduce { acc, n -> acc*n }
        return res
    }
}

fun main() = Day10.run(example = false, part = 2)
