package day09

import aoc.*
import aoc.lib.*
import aoc.lib.Direction.*

object Day09 : Day(9) {

    private val SHAPES = mapOf(
        '|' to setOf(UP, DOWN),
        '-' to setOf(LEFT, RIGHT),
        'F' to setOf(DOWN, RIGHT),
        '7' to setOf(DOWN, LEFT),
        'L' to setOf(UP, RIGHT),
        'J' to setOf(UP, LEFT),
    )

    private val TIMES = mapOf(
        '|' to 2L,
        '-' to 3L,
        'F' to 5L,
        '7' to 7L,
        'L' to 11L,
        'J' to 13L
    )

    fun fillP1(board: Grid<Char>): Grid<Char> {
        val sides = board.map { arrayOfNulls<Boolean>(4) }
        fun isTrace(p: Point) = p in board && board[p] != '#'
        fun setPoint(p: Point, d: Direction, value: Boolean): Boolean {
            val cur = sides[p][d.ordinal]
            if (cur == value) return false
            sides[p][d.ordinal] = value
            val n = p + d
            if (isTrace(n)) {
                sides[n][d.opposite.ordinal] = value
            }
            return true
        }

        val traces = board.findAll { it != '#' }

        for (p in traces) {
            for (d in Direction.entries) {
                if (!isTrace(p + d)){
                    setPoint(p, d, false)
                }
            }
            SHAPES[board[p]]?.let { open ->
                for (d in Direction.entries) {
                    setPoint(p, d, d in open)
                }
            }
        }

        val queue = ArrayDeque(traces)
        while (queue.isNotEmpty()) {
            val p = queue.removeFirst()
            val s = sides[p]
            val yes = s.count { it == true }
            val unknownDirs = Direction.entries.filter { s[it.ordinal] == null }
            if (unknownDirs.isEmpty()) continue
            val value = when {
                yes == 2 -> false
                yes + unknownDirs.size == 2 -> true
                else -> continue
            }
            for (d in unknownDirs){
                if (setPoint(p, d, value)){
                    queue += p + d
                }
            }
        }

        return board.mapIndexed { p, c ->
            if (c != '.'){
                c
            }
            else {
                val open = Direction.entries.filter { sides[p][it.ordinal] == true }.toSet()
                SHAPES.entries.firstOrNull { it.value == open }?.key ?: '.'
            }
        }
    }

    fun fillP2(board: Grid<Char>): Grid<Char> {
        val sides = board.map { arrayOfNulls<Boolean>(4) }
        fun isTrace(p: Point) = p in board && board[p] != '#'
        val traces = board.findAll { it != '#' }

        fun setPoint(p: Point, d: Direction, value: Boolean): Boolean {
            val cur = sides[p][d.ordinal]
            if (cur == value) return false
            sides[p][d.ordinal] = value
            val n = p + d
            if (isTrace(n)) {
                sides[n][d.opposite.ordinal] = value
            }
            return true
        }

        for (p in traces) {
            for (d in Direction.entries){
                if (!isTrace(p + d)) setPoint(p, d, false)
            }
            SHAPES[board[p]]?.let { open ->
                for (d in Direction.entries){
                    setPoint(p, d, d in open)
                }
            }
        }

        do {
            var changed = false

            for (p in traces) {
                val s = sides[p]
                val yes = s.count { it == true }
                val unknownDirs = Direction.entries.filter { s[it.ordinal] == null }
                if (unknownDirs.isEmpty()) continue
                val value = when {
                    yes == 2 -> false
                    yes + unknownDirs.size == 2 -> true
                    else -> continue
                }
                for (d in unknownDirs) {
                    if (setPoint(p, d, value)) changed = true
                }
            }

            val pieces = connectedComponents(traces) { p ->
                Direction.entries
                    .filter { sides[p][it.ordinal] == true }
                    .map { p + it }
            }
            val pieceOf = HashMap<Point, Set<Point>>()
            for (piece in pieces)
                for (p in piece)
                    pieceOf[p] = piece

            for (p in traces) {
                for (d in Direction.entries) {
                    if (sides[p][d.ordinal] != null || !isTrace(p + d)) continue
                    val piece = pieceOf.getValue(p)
                    if (p + d in piece && piece.size < traces.size) {
                        setPoint(p, d, false)
                        changed = true
                    }
                }
            }
        } while (changed)

        return board.mapIndexed { p, c ->
            if (c == '#'){
                c
            }
            else {
                val open = Direction.entries.filter { sides[p][it.ordinal] == true }.toSet()
                SHAPES.entries.first { it.value == open }.key
            }
        }
    }

    override fun part1(input: Input): Any? {
        val board = input.grid
        val solved = fillP1(board)
        return solved.points
            .filter { solved[it] in TIMES }
            .sumOf { p -> TIMES.getValue(solved[p]) * (1L + p.y + 1000L * p.x) }
    }

    override fun part2(input: Input): Any? {
        val board = input.grid
        val solved = fillP2(board)
        return solved.points
            .filter { solved[it] in TIMES }
            .sumOf { p -> TIMES.getValue(solved[p]) * (1L + p.y + 1000L * p.x) }
    }
}

fun main() = Day09.run(example = false, part = 2)
