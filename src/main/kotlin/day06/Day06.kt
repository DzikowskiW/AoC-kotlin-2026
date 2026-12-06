package day06

import aoc.*
import aoc.lib.*

object Day06 : Day(6) {

    fun Array<IntArray>.find(value: Int): Pair<Int, Int>? {
        forEachIndexed { r, row ->
            val c = row.indexOf(value)
            if (c != -1) return Pair(r,c)
        }
        return null
    }

    fun bfs(graph: Map<Int, Set<Int>>, start: Int): Map<Int, Int> {
        val dist = hashMapOf(Pair(start,0))
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (n in graph[cur].orEmpty()) {
                if (n !in dist) {
                    dist[n] = dist.getValue(cur) + 1
                    queue.addLast(n)
                }
            }
        }
        return dist
    }

    fun graphToGrid(g:Map<Int, Set<Int>>, cornerOrder:List<Int> = listOf(0,1,2,3)): Array<IntArray> {
        var corners = g.keys.filter { g.getValue(it).size == 2 }
        corners = cornerOrder.map { corners[it] }
        val topLeft = corners.first()
        val fromTopLeft = bfs(g, topLeft)

        val topRight = (corners - topLeft).minBy { fromTopLeft.getValue(it) }
        val fromTopRight = bfs(g, topRight)

        val width = fromTopLeft.getValue(topRight) + 1
        val height = g.size / width
        val grid = Array(height) { IntArray(width) }

        for (node in g.keys) {
            val a = fromTopLeft.getValue(node)
            val b = fromTopRight.getValue(node)
            val col = (a - b + width - 1) / 2
            val row = a - col
            grid[row][col] = node
        }
        return grid
    }

    fun parseGraph(input: Input): Map<Int, Set<Int>> {
        val graph = hashMapOf<Int, MutableSet<Int>>()
        input.lines.forEach { line ->
            val (l, r) = line.splitPair("-")
            val from = l.toInt()
            r.split(",").map { it.toInt() }.forEach { to ->
                graph.getOrPut(from) { mutableSetOf() } += to
                graph.getOrPut(to) { mutableSetOf() } += from
            }
        }
        return graph
    }

    override fun part1(input: Input): Any? {
        val graph = parseGraph(input)
        val grid = graphToGrid(graph)
        val mid = Pair(grid.size / 2, grid[0].size / 2)
        return grid[mid.first][mid.second]
    }

    override fun part2(input: Input): Any? {
        val graph = parseGraph(input)
        val targets = mapOf(
            Pair(1, Pair(47, 30)),
            Pair(2,Pair(29,59)),
            Pair(3,Pair(56,35)),
        )

        listOf(0, 1, 2, 3).permutations().forEach { order ->
            val grid = graphToGrid(graph,order)
            val (r1, c1) = grid.find(1)!!
            val (tr, tc) = targets.getValue(1)
            val dr = tr - r1
            val dc = tc - c1

            if (targets.all { (id, target) ->
                    val (r, c) = grid.find(id)!!
                    Pair(r + dr, c + dc) == target
                })
            {
                val (r, c) = grid.find(2026)!!
                return Pair(r + dr, c + dc)
            }
        }
        error("dupa")
    }
}

fun main() = Day06.run(example = false, part = null)
